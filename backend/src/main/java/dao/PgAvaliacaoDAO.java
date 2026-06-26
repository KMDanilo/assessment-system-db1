package dao;

import model.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PgAvaliacaoDAO implements AvaliacaoDAO {

    private final Connection connection;

    private static final String CREATE_AVALIACAO_QUERY = "insert into avaliacao(id_bimestre, id_professor_aplicador, titulo, data_hora_disponibilizacao, tempo_disponivel_minutos) values (?, ?, ?, ?, ?);";
    private static final String CREATE_AVALIACAO_QUESTAO_QUERY = "insert into avaliacao_questao(id_avaliacao, id_questao, valor_questao) values (?, ?, ?);";
    private static final String READ_QUERY = "select a.*, p_user.nome as nome_professor from avaliacao a join usuario p_user on a.id_professor_aplicador = p_user.id_usuario where a.id_avaliacao = ?;";
    private static final String READ_QUESTOES_DA_AVALIACAO_QUERY = "select * from avaliacao_questao where id_avaliacao = ?;";
    private static final String UPDATE_QUERY = "update avaliacao set id_bimestre=?, id_professor_aplicador=?, titulo=?, data_hora_disponibilizacao=?, tempo_disponivel_minutos=? where id_avaliacao=?;";
    private static final String DELETE_QUESTOES_DA_AVALIACAO_QUERY = "delete from avaliacao_questao where id_avaliacao = ?;";
    private static final String DELETE_QUERY = "delete from avaliacao where id_avaliacao = ?;";
    private static final String ALL_QUERY = "select a.*, t.nome_turma, b.numero_bimestre, u.nome as nome_professor from avaliacao a " +
            "join bimestre b on a.id_bimestre = b.id_bimestre " +
            "join turma t on b.id_turma = t.id_turma " +
            "join usuario u on a.id_professor_aplicador = u.id_usuario " +
            "order by a.data_hora_disponibilizacao desc;";
    private static final String GET_MEDIAS_POR_AVALIACAO_QUERY =
            "select a.titulo as titulo_avaliacao, avg(ra.nota_obtida_total) as media_notas " +
                    "from avaliacao a " +
                    "join bimestre b on a.id_bimestre = b.id_bimestre " +
                    "join realizacao_avaliacao ra on a.id_avaliacao = ra.id_avaliacao " +
                    "where b.id_turma = ? and ra.nota_obtida_total is not null " +
                    "group by a.id_avaliacao, a.titulo " +
                    "order by a.titulo;";
    private static final String GET_DISTRIBUICAO_NOTAS_QUERY =
            "SELECT a.titulo AS titulo_avaliacao, " +
                    "       CASE " +
                    "           WHEN ra.nota_obtida_total >= 8 THEN '8 a 10' " +
                    "           WHEN ra.nota_obtida_total >= 6 THEN '6 a 7.9' " +
                    "           WHEN ra.nota_obtida_total >= 4 THEN '4 a 5.9' " +
                    "           ELSE '0 a 3.9' " +
                    "       END AS faixa_de_nota, " +
                    "       COUNT(ra.id_aluno) AS quantidade_alunos " +
                    "FROM avaliacao a " +
                    "JOIN bimestre b ON a.id_bimestre = b.id_bimestre " +
                    "JOIN realizacao_avaliacao ra ON a.id_avaliacao = ra.id_avaliacao " +
                    "WHERE b.id_turma = ? AND ra.nota_obtida_total IS NOT NULL " +
                    "GROUP BY a.titulo, faixa_de_nota " +
                    "ORDER BY a.titulo, faixa_de_nota;";

    private static final String DELETE_REALIZACOES_QUERY = "DELETE FROM realizacao_avaliacao WHERE id_avaliacao = ?;";

    private static final String GET_NOTAS_POR_AVALIACAO_ALUNO_QUERY =
            "select a.titulo as titulo_avaliacao, ra.nota_obtida_total as media_notas " +
                    "from realizacao_avaliacao ra " +
                    "join avaliacao a on ra.id_avaliacao = a.id_avaliacao " +
                    "where ra.id_aluno = ? and ra.nota_obtida_total is not null " +
                    "order by a.data_hora_disponibilizacao;";

    public PgAvaliacaoDAO(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Avaliacao create(Avaliacao avaliacao) throws SQLException {
        String sqlAlunosDaTurma = "select id_aluno from inscricao_aluno_turma iat " +
                "join bimestre b on iat.id_turma = b.id_turma " +
                "where b.id_bimestre = ?;";
        String sqlCreateRealizacao = "insert into realizacao_avaliacao(id_avaliacao, id_aluno, status_realizacao) values (?, ?, 'Não Iniciada');";
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(CREATE_AVALIACAO_QUERY, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, avaliacao.getBimestre().getIdBimestre());
                ps.setLong(2, avaliacao.getProfessorAplicador().getIdUsuario());
                ps.setString(3, avaliacao.getTitulo());
                ps.setTimestamp(4, Timestamp.valueOf(avaliacao.getDataHoraDisponibilizacao()));
                ps.setInt(5, avaliacao.getTempoDisponivelMinutos());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        avaliacao.setIdAvaliacao(rs.getLong(1));
                    }
                }
            }
            try (PreparedStatement ps = connection.prepareStatement(CREATE_AVALIACAO_QUESTAO_QUERY)) {
                for (AvaliacaoQuestao aq : avaliacao.getQuestoesDaAvaliacao()) {
                    ps.setLong(1, avaliacao.getIdAvaliacao());
                    ps.setLong(2, aq.getQuestao().getIdQuestao());
                    ps.setBigDecimal(3, aq.getValorQuestao());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            List<Long> idsAlunos = new ArrayList<>();
            try (PreparedStatement psAlunos = connection.prepareStatement(sqlAlunosDaTurma)) {
                psAlunos.setLong(1, avaliacao.getBimestre().getIdBimestre());
                try (ResultSet rsAlunos = psAlunos.executeQuery()) {
                    while(rsAlunos.next()) {
                        idsAlunos.add(rsAlunos.getLong("id_aluno"));
                    }
                }
            }
            try (PreparedStatement psRealizacao = connection.prepareStatement(sqlCreateRealizacao)) {
                for(Long idAluno : idsAlunos) {
                    psRealizacao.setLong(1, avaliacao.getIdAvaliacao());
                    psRealizacao.setLong(2, idAluno);
                    psRealizacao.addBatch();
                }
                psRealizacao.executeBatch();
            }
            connection.commit();
            return avaliacao;
        } catch (SQLException e) {
            connection.rollback();
            Logger.getLogger(PgAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", e);
            throw new SQLException("Erro ao criar avaliação e realizações.", e);
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public Optional<Avaliacao> read(Long id) throws SQLException {
        Avaliacao avaliacao = null;
        try (PreparedStatement ps = connection.prepareStatement(READ_QUERY)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    avaliacao = new Avaliacao();
                    avaliacao.setIdAvaliacao(rs.getLong("id_avaliacao"));
                    avaliacao.setTitulo(rs.getString("titulo"));
                    avaliacao.setDataHoraDisponibilizacao(rs.getTimestamp("data_hora_disponibilizacao").toLocalDateTime());
                    avaliacao.setTempoDisponivelMinutos(rs.getInt("tempo_disponivel_minutos"));
                    Professor professor = new Professor();
                    professor.setIdUsuario(rs.getLong("id_professor_aplicador"));
                    professor.setNome(rs.getString("nome_professor"));
                    avaliacao.setProfessorAplicador(professor);
                    Bimestre bimestre = new Bimestre();
                    bimestre.setIdBimestre(rs.getLong("id_bimestre"));
                    avaliacao.setBimestre(bimestre);
                    List<AvaliacaoQuestao> questoes = new ArrayList<>();
                    try (PreparedStatement psQuestoes = connection.prepareStatement(READ_QUESTOES_DA_AVALIACAO_QUERY)) {
                        psQuestoes.setLong(1, id);
                        try (ResultSet rsQuestoes = psQuestoes.executeQuery()) {
                            while(rsQuestoes.next()) {
                                AvaliacaoQuestao aq = new AvaliacaoQuestao();
                                Questao q = new Questao();
                                q.setIdQuestao(rsQuestoes.getLong("id_questao"));
                                aq.setQuestao(q);
                                aq.setValorQuestao(rsQuestoes.getBigDecimal("valor_questao"));
                                questoes.add(aq);
                            }
                        }
                    }
                    avaliacao.setQuestoesDaAvaliacao(questoes);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao ler avaliação.", ex);
        }
        return Optional.ofNullable(avaliacao);
    }

    @Override
    public void update(Avaliacao avaliacao) throws SQLException {
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(UPDATE_QUERY)) {
                ps.setLong(1, avaliacao.getBimestre().getIdBimestre());
                ps.setLong(2, avaliacao.getProfessorAplicador().getIdUsuario());
                ps.setString(3, avaliacao.getTitulo());
                ps.setTimestamp(4, Timestamp.valueOf(avaliacao.getDataHoraDisponibilizacao()));
                ps.setInt(5, avaliacao.getTempoDisponivelMinutos());
                ps.setLong(6, avaliacao.getIdAvaliacao());
                ps.executeUpdate();
            }
            try(PreparedStatement psDelete = connection.prepareStatement(DELETE_QUESTOES_DA_AVALIACAO_QUERY)){
                psDelete.setLong(1, avaliacao.getIdAvaliacao());
                psDelete.executeUpdate();
            }
            try (PreparedStatement psInsert = connection.prepareStatement(CREATE_AVALIACAO_QUESTAO_QUERY)) {
                for (AvaliacaoQuestao aq : avaliacao.getQuestoesDaAvaliacao()) {
                    psInsert.setLong(1, avaliacao.getIdAvaliacao());
                    psInsert.setLong(2, aq.getQuestao().getIdQuestao());
                    psInsert.setBigDecimal(3, aq.getValorQuestao());
                    psInsert.addBatch();
                }
                psInsert.executeBatch();
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            Logger.getLogger(PgAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", e);
            throw new SQLException("Erro ao atualizar avaliação.", e);
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try {
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(DELETE_REALIZACOES_QUERY)) {
                ps.setLong(1, id);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = connection.prepareStatement(DELETE_QUESTOES_DA_AVALIACAO_QUERY)) {
                ps.setLong(1, id);
                ps.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(DELETE_QUERY)) {
                statement.setLong(1, id);
                if (statement.executeUpdate() < 1) {
                    throw new SQLException("Erro ao excluir: avaliação não encontrada.");
                }
            }

            connection.commit();
        } catch (SQLException ex) {
            connection.rollback();
            Logger.getLogger(PgAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao excluir avaliação.", ex);
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public List<Avaliacao> all() throws SQLException {
        List<Avaliacao> avaliacoes = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(ALL_QUERY)) {
            while (rs.next()) {
                Avaliacao avaliacao = new Avaliacao();
                avaliacao.setIdAvaliacao(rs.getLong("id_avaliacao"));
                avaliacao.setTitulo(rs.getString("titulo"));
                avaliacao.setDataHoraDisponibilizacao(rs.getTimestamp("data_hora_disponibilizacao").toLocalDateTime());
                avaliacao.setTempoDisponivelMinutos(rs.getInt("tempo_disponivel_minutos"));
                Bimestre bimestre = new Bimestre();
                bimestre.setIdBimestre(rs.getLong("id_bimestre"));
                bimestre.setNumeroBimestre(rs.getInt("numero_bimestre"));
                Turma turma = new Turma();
                turma.setNomeTurma(rs.getString("nome_turma"));
                bimestre.setTurma(turma);
                avaliacao.setBimestre(bimestre);
                Professor professor = new Professor();
                professor.setIdUsuario(rs.getLong("id_professor_aplicador"));
                professor.setNome(rs.getString("nome_professor"));
                avaliacao.setProfessorAplicador(professor);
                avaliacoes.add(avaliacao);
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar avaliações.", ex);
        }
        return avaliacoes;
    }

    @Override
    public List<Avaliacao> findAvaliacoesDisponiveis(long idAluno) throws SQLException {
        List<Avaliacao> avaliacoes = new ArrayList<>();
        String sql = "select a.*, t.nome_turma, b.numero_bimestre, u.nome as nome_professor " +
                "from avaliacao a " +
                "join bimestre b on a.id_bimestre = b.id_bimestre " +
                "join turma t on b.id_turma = t.id_turma " +
                "join usuario u on a.id_professor_aplicador = u.id_usuario " +
                "where b.id_turma in (select iat.id_turma from inscricao_aluno_turma iat where iat.id_aluno = ?) " +
                "and a.id_avaliacao not in (select ra.id_avaliacao from realizacao_avaliacao ra where ra.id_aluno = ?) " +
                "order by a.data_hora_disponibilizacao desc;";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idAluno);
            ps.setLong(2, idAluno);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Avaliacao avaliacao = new Avaliacao();
                    avaliacao.setIdAvaliacao(rs.getLong("id_avaliacao"));
                    avaliacao.setTitulo(rs.getString("titulo"));
                    avaliacao.setDataHoraDisponibilizacao(rs.getTimestamp("data_hora_disponibilizacao").toLocalDateTime());
                    avaliacao.setTempoDisponivelMinutos(rs.getInt("tempo_disponivel_minutos"));
                    Bimestre bimestre = new Bimestre();
                    bimestre.setIdBimestre(rs.getLong("id_bimestre"));
                    bimestre.setNumeroBimestre(rs.getInt("numero_bimestre"));
                    Turma turma = new Turma();
                    turma.setNomeTurma(rs.getString("nome_turma"));
                    bimestre.setTurma(turma);
                    avaliacao.setBimestre(bimestre);
                    Professor professor = new Professor();
                    professor.setIdUsuario(rs.getLong("id_professor_aplicador"));
                    professor.setNome(rs.getString("nome_professor"));
                    avaliacao.setProfessorAplicador(professor);
                    avaliacoes.add(avaliacao);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar avaliações disponíveis.", ex);
        }
        return avaliacoes;
    }

    @Override
    public List<Avaliacao> findByProfessor(long idProfessor) throws SQLException {
        List<Avaliacao> avaliacoes = new ArrayList<>();
        String sql = "select a.*, t.nome_turma, b.numero_bimestre, u.nome as nome_professor from avaliacao a " +
                "join bimestre b on a.id_bimestre = b.id_bimestre " +
                "join turma t on b.id_turma = t.id_turma " +
                "join usuario u on a.id_professor_aplicador = u.id_usuario " +
                "where a.id_professor_aplicador = ? order by a.data_hora_disponibilizacao desc;";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idProfessor);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Avaliacao avaliacao = new Avaliacao();
                    avaliacao.setIdAvaliacao(rs.getLong("id_avaliacao"));
                    avaliacao.setTitulo(rs.getString("titulo"));
                    avaliacao.setDataHoraDisponibilizacao(rs.getTimestamp("data_hora_disponibilizacao").toLocalDateTime());
                    avaliacao.setTempoDisponivelMinutos(rs.getInt("tempo_disponivel_minutos"));
                    Bimestre bimestre = new Bimestre();
                    bimestre.setIdBimestre(rs.getLong("id_bimestre"));
                    bimestre.setNumeroBimestre(rs.getInt("numero_bimestre"));
                    Turma turma = new Turma();
                    turma.setNomeTurma(rs.getString("nome_turma"));
                    bimestre.setTurma(turma);
                    avaliacao.setBimestre(bimestre);
                    Professor professor = new Professor();
                    professor.setIdUsuario(rs.getLong("id_professor_aplicador"));
                    professor.setNome(rs.getString("nome_professor"));
                    avaliacao.setProfessorAplicador(professor);
                    avaliacoes.add(avaliacao);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar avaliações por professor.", ex);
        }
        return avaliacoes;
    }

    @Override
    public List<RelatorioMediaAvaliacao> getMediasPorAvaliacao(long idTurma) throws SQLException {
        List<RelatorioMediaAvaliacao> relatorio = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(GET_MEDIAS_POR_AVALIACAO_QUERY)) {
            ps.setLong(1, idTurma);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RelatorioMediaAvaliacao item = new RelatorioMediaAvaliacao();
                    item.setTituloAvaliacao(rs.getString("titulo_avaliacao"));
                    item.setMediaNotas(rs.getBigDecimal("media_notas"));
                    relatorio.add(item);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao buscar dados para o relatório de médias.", ex);
        }
        return relatorio;
    }

    @Override
    public List<RelatorioDistribuicaoNotas> getDistribuicaoNotas(long idTurma) throws SQLException {
        List<RelatorioDistribuicaoNotas> relatorio = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(GET_DISTRIBUICAO_NOTAS_QUERY)) {
            ps.setLong(1, idTurma);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RelatorioDistribuicaoNotas item = new RelatorioDistribuicaoNotas();
                    item.setTituloAvaliacao(rs.getString("titulo_avaliacao"));
                    item.setFaixaDeNota(rs.getString("faixa_de_nota"));
                    item.setQuantidadeAlunos(rs.getInt("quantidade_alunos"));
                    relatorio.add(item);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao buscar dados para o relatório de distribuição de notas.", ex);
        }
        return relatorio;
    }

    @Override
    public List<RelatorioMediaAvaliacao> getNotasPorAvaliacaoAluno(long idAluno) throws SQLException {
        List<RelatorioMediaAvaliacao> relatorio = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(GET_NOTAS_POR_AVALIACAO_ALUNO_QUERY)) {
            ps.setLong(1, idAluno);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RelatorioMediaAvaliacao item = new RelatorioMediaAvaliacao();
                    item.setTituloAvaliacao(rs.getString("titulo_avaliacao"));
                    item.setMediaNotas(rs.getBigDecimal("media_notas"));
                    relatorio.add(item);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao buscar notas do aluno por avaliação.", ex);
        }
        return relatorio;
    }
}