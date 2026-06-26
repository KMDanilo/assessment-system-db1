package dao;

import java.sql.Connection;

public class PgDAOFactory extends DAOFactory {

    public PgDAOFactory(Connection connection) {
        this.connection = connection;
    }

    @Override
    public UsuarioDAO getUsuarioDAO() {
        return new PgUsuarioDAO(this.connection);
    }

    @Override
    public DisciplinaDAO getDisciplinaDAO() {
        return new PgDisciplinaDAO(this.connection);
    }

    @Override
    public ProfessorDAO getProfessorDAO() {
        return new PgProfessorDAO(this.connection);
    }

    @Override
    public AlunoDAO getAlunoDAO() {
        return new PgAlunoDAO(this.connection);
    }

    @Override
    public TurmaDAO getTurmaDAO() {
        return new PgTurmaDAO(this.connection);
    }

    @Override
    public QuestaoDAO getQuestaoDAO() {
        return new PgQuestaoDAO(this.connection);
    }

    @Override
    public BimestreDAO getBimestreDAO() {
        return new PgBimestreDAO(this.connection);
    }

    @Override
    public AvaliacaoDAO getAvaliacaoDAO() {
        return new PgAvaliacaoDAO(this.connection);
    }

    @Override
    public InscricaoAlunoTurmaDAO getInscricaoAlunoTurmaDAO() {
        return new PgInscricaoAlunoTurmaDAO(this.connection);
    }

    @Override
    public RealizacaoAvaliacaoDAO getRealizacaoAvaliacaoDAO() {
        return new PgRealizacaoAvaliacaoDAO(this.connection);
    }

    @Override
    public RespostaAlunoDAO getRespostaAlunoDAO() {
        return new PgRespostaAlunoDAO(this.connection);
    }

    @Override
    public AdministradorDAO getAdministradorDAO() {
        return new PgAdministradorDAO(this.connection);
    }
}
