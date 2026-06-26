package dao;

import model.Aluno;
import model.Disciplina;
import model.Professor;
import model.Turma;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PgInscricaoAlunoTurmaDAO implements InscricaoAlunoTurmaDAO {

    private final Connection connection;

    private static final String INSCREVER_QUERY = "INSERT INTO inscricao_aluno_turma(id_aluno, id_turma, data_inscricao) VALUES (?, ?, CURRENT_DATE);";
    private static final String DESINSCREVER_QUERY = "DELETE FROM inscricao_aluno_turma WHERE id_aluno = ? AND id_turma = ?;";
    private static final String GET_ALUNOS_BY_TURMA_QUERY = "SELECT u.id_usuario, u.nome, u.email, a.matricula FROM usuario u " +
            "JOIN aluno a ON u.id_usuario = a.id_usuario " +
            "JOIN inscricao_aluno_turma iat ON a.id_usuario = iat.id_aluno " +
            "WHERE iat.id_turma = ? ORDER BY u.nome;";
    private static final String GET_ALUNOS_NAO_INSCRITOS_QUERY = "SELECT u.id_usuario, u.nome, u.email, a.matricula FROM usuario u " +
            "JOIN aluno a ON u.id_usuario = a.id_usuario " +
            "WHERE a.id_usuario NOT IN (SELECT id_aluno FROM inscricao_aluno_turma WHERE id_turma = ?) ORDER BY u.nome;";

    public PgInscricaoAlunoTurmaDAO(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void inscrever(long idAluno, long idTurma) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(INSCREVER_QUERY)) {
            ps.setLong(1, idAluno);
            ps.setLong(2, idTurma);
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(PgInscricaoAlunoTurmaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            if ("23505".equals(ex.getSQLState())) { // Primary key violation
                throw new SQLException("Erro ao inscrever aluno: o aluno já está inscrito nesta turma.", ex);
            }
            throw new SQLException("Erro ao inscrever aluno.", ex);
        }
    }

    @Override
    public void desinscrever(long idAluno, long idTurma) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(DESINSCREVER_QUERY)) {
            ps.setLong(1, idAluno);
            ps.setLong(2, idTurma);
            if (ps.executeUpdate() < 1) {
                throw new SQLException("Erro ao desinscrever: inscrição não encontrada.");
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgInscricaoAlunoTurmaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao desinscrever aluno.", ex);
        }
    }

    private Aluno mapRowToAluno(ResultSet rs) throws SQLException {
        Aluno aluno = new Aluno();
        aluno.setIdUsuario(rs.getLong("id_usuario"));
        aluno.setNome(rs.getString("nome"));
        aluno.setEmail(rs.getString("email"));
        aluno.setMatricula(rs.getString("matricula"));
        return aluno;
    }

    @Override
    public List<Aluno> getAlunosByTurma(long idTurma) throws SQLException {
        List<Aluno> alunos = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(GET_ALUNOS_BY_TURMA_QUERY)) {
            ps.setLong(1, idTurma);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    alunos.add(mapRowToAluno(rs));
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgInscricaoAlunoTurmaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar alunos da turma.", ex);
        }
        return alunos;
    }

    @Override
    public List<Aluno> getAlunosNaoInscritos(long idTurma) throws SQLException {
        List<Aluno> alunos = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(GET_ALUNOS_NAO_INSCRITOS_QUERY)) {
            ps.setLong(1, idTurma);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    alunos.add(mapRowToAluno(rs));
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgInscricaoAlunoTurmaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar alunos não inscritos.", ex);
        }
        return alunos;
    }

    // ===== MÉTODO NOVO ADICIONADO =====
    @Override
    public List<Turma> findTurmasByAluno(long idAluno) throws SQLException {
        List<Turma> turmas = new ArrayList<>();
        // Query ajustada para buscar também a descrição da disciplina
        String sql = "SELECT t.*, d.nome_disciplina, d.descricao AS descricao_disciplina, u.nome AS nome_professor FROM turma t " +
                "JOIN disciplina d ON t.id_disciplina = d.id_disciplina " +
                "JOIN professor p ON t.id_professor_responsavel = p.id_usuario " +
                "JOIN usuario u ON p.id_usuario = u.id_usuario " +
                "JOIN inscricao_aluno_turma iat ON t.id_turma = iat.id_turma " +
                "WHERE iat.id_aluno = ? ORDER BY t.ano_semestre DESC, t.nome_turma ASC;";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idAluno);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Turma turma = new Turma();
                    turma.setIdTurma(rs.getLong("id_turma"));
                    turma.setNomeTurma(rs.getString("nome_turma"));
                    turma.setAnoSemestre(rs.getString("ano_semestre"));

                    Disciplina disciplina = new Disciplina();
                    disciplina.setIdDisciplina(rs.getLong("id_disciplina"));
                    disciplina.setNomeDisciplina(rs.getString("nome_disciplina"));
                    disciplina.setDescricao(rs.getString("descricao_disciplina")); // Pega a descrição
                    turma.setDisciplina(disciplina);

                    Professor professor = new Professor();
                    professor.setIdUsuario(rs.getLong("id_professor_responsavel"));
                    professor.setNome(rs.getString("nome_professor"));
                    turma.setProfessorResponsavel(professor);

                    turmas.add(turma);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgInscricaoAlunoTurmaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar turmas do aluno.", ex);
        }
        return turmas;
    }
}