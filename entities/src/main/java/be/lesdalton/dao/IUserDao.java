package be.lesdalton.dao;

import be.lesdalton.exception.BackendException;
import be.lesdalton.models.User;

import java.util.Optional;

public interface IUserDao<S, T> extends Dao<S, T> {
    Optional<T> authenticate(T entity, String password) throws BackendException;
    boolean createAccount(T entity) throws BackendException;
}