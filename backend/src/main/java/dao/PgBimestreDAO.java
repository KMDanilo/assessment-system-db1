package dao;

import model.Bimestre;
import model.Turma;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PgBimestreDAO implements BimestreDAO {
    private final Connection connection;


    private static final String ALL_QUERY = "select b.id_bimestre, b.numero_bimestre, b.id_turma, t.nome_turma from bimestre b join turma t on b.id_turma = t.id_turma order by t.nome_turma, b.numero_bimestre;";


    private static final String CREATE_QUERY = "insert into bimestre(id_turma, numero_bimestre, data_inicio, data_fim, status) values (?, ?, ?, ?, ?::status_bimestre_enum) returning id_bimestre;";

    public PgBimestreDAO(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Bimestre> all() throws SQLException {
        List<Bimestre> bimestres = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(ALL_QUERY)) {
            while (rs.next()) {
                Bimestre bimestre = new Bimestre();
                bimestre.setIdBimestre(rs.getLong("id_bimestre"));
                bimestre.setNumeroBimestre(rs.getInt("numero_bimestre"));

                Turma turma = new Turma();
                turma.setIdTurma(rs.getLong("id_turma"));
                turma.setNomeTurma(rs.getString("nome_turma"));
                bimestre.setTurma(turma);

                bimestres.add(bimestre);
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgBimestreDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar bimestres.", ex);
        }
        return bimestres;
    }


    @Override
    public Bimestre create(Bimestre bimestre) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(CREATE_QUERY)) {
            statement.setLong(1, bimestre.getTurma().getIdTurma());
            statement.setInt(2, bimestre.getNumeroBimestre());


            if (bimestre.getDataInicio() != null) {
                statement.setDate(3, java.sql.Date.valueOf(bimestre.getDataInicio()));
            } else {
                statement.setNull(3, java.sql.Types.DATE);
            }

            if (bimestre.getDataFim() != null) {
                statement.setDate(4, java.sql.Date.valueOf(bimestre.getDataFim()));
            } else {
                statement.setNull(4, java.sql.Types.DATE);
            }


            statement.setString(5, bimestre.getStatus().getDescricao());


            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    bimestre.setIdBimestre(rs.getLong("id_bimestre"));
                }
            }
            return bimestre;
        } catch (SQLException ex) {
            Logger.getLogger(PgBimestreDAO.class.getName()).log(Level.SEVERE, "DAO", ex);

            if ("23505".equals(ex.getSQLState())) {
                throw new SQLException("Erro ao criar bimestre: já existe um bimestre com este número para esta turma.", ex);
            }
            throw new SQLException("Erro ao criar bimestre.", ex);
        }
    }


    @Override
    public Optional<Bimestre> read(Long id) throws SQLException {

        throw new UnsupportedOperationException("Ainda não implementado.");
    }

    @Override
    public void update(Bimestre bimestre) throws SQLException {

        throw new UnsupportedOperationException("Ainda não implementado.");
    }

    @Override
    public void delete(Long id) throws SQLException {

        throw new UnsupportedOperationException("Ainda não implementado.");
    }
}