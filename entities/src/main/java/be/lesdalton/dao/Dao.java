package be.lesdalton.dao;

import be.lesdalton.exception.BackendException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 *
 * @param <S> id
 * @param <T> entity
 */
public interface Dao<S, T> {
    default Optional<T> findById(S id) throws BackendException {
        return Optional.empty();
    };
    default List<T> findAll() throws BackendException {
        return new ArrayList<>();
    };
    default boolean save(T entity) throws BackendException {
        return false;
    };
    default boolean delete(T entity) throws BackendException {
        return false;
    };
}