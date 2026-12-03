package adoption.dao;

import adoption.exception.DatabaseException;

import java.util.List;
import java.util.Optional;

public interface DAO<T> {

    void add(T item) throws DatabaseException;

    void update(T item) throws DatabaseException;

    void delete(int id) throws DatabaseException;

    Optional<T> findById(int id) throws DatabaseException;

    List<T> findAll() throws DatabaseException;
}