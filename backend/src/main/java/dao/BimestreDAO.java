package dao;

import model.Bimestre;
import java.util.List;
import java.sql.SQLException;



public interface BimestreDAO extends DAO<Bimestre> {

    @Override
    List<Bimestre> all() throws SQLException;


}