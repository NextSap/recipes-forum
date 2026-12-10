package be.lesdalton.dao;

import be.lesdalton.exception.BackendException;
import be.lesdalton.models.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 *
 * @param <S> id
 * @param <T> entity
 */
public interface Dao<S, T> {
    default Optional<T> findById(S id) {
        return Optional.empty();
    };
    default List<T> findAll() {
        return new ArrayList<>();
    };
    default boolean save(T entity) {
        return false;
    };
    default boolean delete(T entity) {
        return false;
    };
    default Optional<T> authenticate(User user, String password) throws BackendException {return Optional.empty();}
}