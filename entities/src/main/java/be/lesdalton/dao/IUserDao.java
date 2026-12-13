package be.lesdalton.dao;

import be.lesdalton.exception.BackendException;
import be.lesdalton.models.User;

import java.util.Optional;

public interface IUserDao<S, T> extends Dao<S, T> {
    Optional<User> authenticate(T entity, String password) throws BackendException;
}