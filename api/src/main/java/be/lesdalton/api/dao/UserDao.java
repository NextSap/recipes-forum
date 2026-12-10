package be.lesdalton.api.dao;

import be.lesdalton.api.config.Database;
import be.lesdalton.dao.Dao;
import be.lesdalton.models.User;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import jakarta.enterprise.context.ApplicationScoped;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Optional;

@ApplicationScoped
public class UserDao implements Dao<String, User> {
    @Override
    public Optional<User> findById(String email)
    {

        return Optional.empty();
    }

    public Optional<User> authenticate(User user, String password) throws BackendException {
        String sql = "{call PKG_USER.AUTH_USER(?,?,?,?,?)}";

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            // IN parameters
            statement.setString(1, user.getEmail());
            statement.setString(2, password);

            // OUT parameters
            statement.registerOutParameter(3, Types.NUMERIC);
            statement.registerOutParameter(4, Types.VARCHAR);
            statement.registerOutParameter(5, Types.VARCHAR);

            statement.execute();


            int isValid = statement.getInt(3);

            if (isValid == 0) {
                throw new BackendException(ErrorCode.INVALID_CREDENTIAL, "User or password not found ");
            }else if (isValid == 2)
            {
                throw new BackendException(ErrorCode.INVALID_CREDENTIAL, "Invalid email or password ");
            }
            String firstname = statement.getString(4);
            String lastname = statement.getString(5);

            user.setFirstname(firstname);
            user.setLastname(lastname);
            // TODO get password from sql

            return Optional.of(user);
        }catch(SQLException e){
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "error during the authentication", e);
        }
    }
}
