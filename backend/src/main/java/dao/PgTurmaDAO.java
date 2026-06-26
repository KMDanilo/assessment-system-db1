package dao;

import model.Disciplina;
import model.Professor;
import model.RelatorioEvolucaoBimestral;
import model.Turma;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PgTurmaDAO implements TurmaDAO {

    private final Connection connection;

    private static final String CREATE_QUERY = "insert into turma(nome_turma, ano_semestre, id_disciplina, id_professor_responsavel) values (?, ?, ?, ?);";
    private static final String READ_QUERY = "select t.*, d.nome_disciplina, u.nome as nome_professor from turma t " +
            "join disciplina d on t.id_disciplina = d.id_disciplina " +
            "join professor p on t.id_professor_responsavel = p.id_usuario " +
            "join usuario u on p.id_usuario = u.id_usuario " +
            "where t.id_turma = ?;";
    private static final String UPDATE_QUERY = "update turma set nome_turma = ?, ano_semestre = ?, id_disciplina = ?, id_professor_responsavel = ? where id_turma = ?;";
    private static final String DELETE_QUERY = "delete from turma where id_turma = ?;";
    private static final String ALL_QUERY = "select t.*, d.nome_disciplina, u.nome as nome_professor from turma t " +
            "join disciplina d on t.id_disciplina = d.id_disciplina " +
            "join professor p on t.id_professor_responsavel = p.id_usuario " +
            "join usuario u on p.id_usuario = u.id_usuario " +
            "order by t.ano_semestre desc, t.nome_turma asc;";
    private static final String GET_EVOLUCAO_NOTAS_BIMESTRE_QUERY =
            "select b.numero_bimestre, avg(ra.nota_obtida_total) as media_geral " +
                    "from turma t " +
                    "join bimestre b on t.id_turma = b.id_turma " +
                    "join avaliacao a on b.id_bimestre = a.id_bimestre " +
                    "join realizacao_avaliacao ra on a.id_avaliacao = ra.id_avaliacao " +
                    "where t.id_turma = ? and ra.nota_obtida_total is not null " +
                    "group by b.numero_bimestre " +
                    "order by b.numero_bimestre;";

    private static final String GET_MEDIA_POR_BIMESTRE_ALUNO_QUERY =
            "select b.numero_bimestre, avg(ra.nota_obtida_total) as media_geral " +
                    "from realizacao_avaliacao ra " +
                    "join avaliaco a on ra.id_avaliacao = a.id_avaliacao " +
                    "join bimestre b on a.id_bimestre = b.id_bimestre " +
                    "where ra.id_aluno = ? and ra.nota_obtida_total is not null " +
                    "group by b.numero_bimestre " +
                    "order by b.numero_bimestre;";

    public PgTurmaDAO(Connection connection) {
        this.connection = connection;
    }

    private Turma mapRowToTurma(ResultSet rs) throws SQLException {
        Turma turma = new Turma();
        turma.setIdTurma(rs.getLong("id_turma"));
        turma.setNomeTurma(rs.getString("nome_turma"));
        turma.setAnoSemestre(rs.getString("ano_semestre"));

        Disciplina disciplina = new Disciplina();
        disciplina.setIdDisciplina(rs.getLong("id_disciplina"));
        disciplina.setNomeDisciplina(rs.getString("nome_disciplina"));
        turma.setDisciplina(disciplina);

        Professor professor = new Professor();
        professor.setIdUsuario(rs.getLong("id_professor_responsavel"));
        professor.setNome(rs.getString("nome_professor"));
        turma.setProfessorResponsavel(professor);

        return turma;
    }

    @Override
    public Turma create(Turma turma) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(CREATE_QUERY, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, turma.getNomeTurma());
            statement.setString(2, turma.getAnoSemestre());
            statement.setLong(3, turma.getDisciplina().getIdDisciplina());
            statement.setLong(4, turma.getProfessorResponsavel().getIdUsuario());
            statement.executeUpdate();
            try (ResultSet rs = statement.getGeneratedKeys()) {
                if (rs.next()) {
                    turma.setIdTurma(rs.getLong(1));
                }
            }
            return turma;
        } catch (SQLException ex) {
            Logger.getLogger(PgTurmaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            if ("23505".equals(ex.getSQLState())) {
                throw new SQLException("Erro ao criar turma: nome da turma já existe.", ex);
            }
            throw new SQLException("Erro ao criar turma.", ex);
        }
    }

    @Override
    public Optional<Turma> read(Long id) throws SQLException {
        Turma turma = null;
        try (PreparedStatement statement = connection.prepareStatement(READ_QUERY)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    turma = mapRowToTurma(result);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgTurmaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao ler turma.", ex);
        }
        return Optional.ofNullable(turma);
    }

    @Override
    public void update(Turma turma) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_QUERY)) {
            statement.setString(1, turma.getNomeTurma());
            statement.setString(2, turma.getAnoSemestre());
            statement.setLong(3, turma.getDisciplina().getIdDisciplina());
            statement.setLong(4, turma.getProfessorResponsavel().getIdUsuario());
            statement.setLong(5, turma.getIdTurma());
            if (statement.executeUpdate() < 1) {
                throw new SQLException("Erro ao atualizar: turma não encontrada.");
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgTurmaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            if ("23505".equals(ex.getSQLState())) {
                throw new SQLException("Erro ao atualizar turma: nome da turma já existe.", ex);
            }
            throw new SQLException("Erro ao atualizar turma.", ex);
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_QUERY)) {
            statement.setLong(1, id);
            if (statement.executeUpdate() < 1) {
                throw new SQLException("Erro ao excluir: turma não encontrada.");
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgTurmaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao excluir turma.", ex);
        }
    }

    @Override
    public List<Turma> all() throws SQLException {
        List<Turma> turmas = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(ALL_QUERY)) {
            while (result.next()) {
                turmas.add(mapRowToTurma(result));
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgTurmaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar turmas.", ex);
        }
        return turmas;
    }

    @Override
    public List<Turma> findByProfessor(long idProfessor) throws SQLException {
        List<Turma> turmas = new ArrayList<>();
        String sql = "select t.*, d.nome_disciplina, u.nome as nome_professor from turma t " +
                "join disciplina d on t.id_disciplina = d.id_disciplina " +
                "join professor p on t.id_professor_responsavel = p.id_usuario " +
                "join usuario u on p.id_usuario = u.id_usuario " +
                "where t.id_professor_responsavel = ? " +
                "order by t.ano_semestre desc, t.nome_turma asc;";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idProfessor);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    turmas.add(mapRowToTurma(rs));
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgTurmaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar turmas por professor.", ex);
        }
        return turmas;
    }

    @Override
    public List<RelatorioEvolucaoBimestral> getEvolucaoNotasBimestre(long idTurma) throws SQLException {
        List<RelatorioEvolucaoBimestral> relatorio = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(GET_EVOLUCAO_NOTAS_BIMESTRE_QUERY)) {
            ps.setLong(1, idTurma);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RelatorioEvolucaoBimestral item = new RelatorioEvolucaoBimestral();
                    item.setNumeroBimestre(rs.getInt("numero_bimestre"));
                    item.setMediaGeral(rs.getBigDecimal("media_geral"));
                    relatorio.add(item);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgTurmaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao buscar dados para o relatório de evolução bimestral.", ex);
        }
        return relatorio;
    }

    @Override
    public List<RelatorioEvolucaoBimestral> getMediaPorBimestreAluno(long idAluno) throws SQLException {
        List<RelatorioEvolucaoBimestral> relatorio = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(GET_MEDIA_POR_BIMESTRE_ALUNO_QUERY)) {
            ps.setLong(1, idAluno);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RelatorioEvolucaoBimestral item = new RelatorioEvolucaoBimestral();
                    item.setNumeroBimestre(rs.getInt("numero_bimestre"));
                    item.setMediaGeral(rs.getBigDecimal("media_geral"));
                    relatorio.add(item);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgTurmaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao buscar a média do aluno por bimestre.", ex);
        }
        return relatorio;
    }
}