package dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional; // Usar Optional é uma boa prática para métodos de busca

public interface DAO<T> {

    public T create(T t) throws SQLException;


    public Optional<T> read(Long id) throws SQLException;

    public void update(T t) throws SQLException;


    public void delete(Long id) throws SQLException;

    public List<T> all() throws SQLException;
}