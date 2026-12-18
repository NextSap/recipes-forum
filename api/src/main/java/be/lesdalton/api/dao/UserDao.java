package be.lesdalton.api.dao;

import be.lesdalton.api.config.Database;
import be.lesdalton.dao.Dao;
import be.lesdalton.dao.IUserDao;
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
public class UserDao implements IUserDao<String, User> {
    @Override
    public Optional<User> findById(String email)
    {

        return Optional.empty();
    }
    @Override
    public Optional<User> authenticate(User user, String password) throws BackendException {
        String sql = "{call PKG_USER.AUTH_USER(?,?,?,?,?,?)}";
        if(user == null) return Optional.empty();

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            // IN parameters
            statement.setString(1, user.getEmail());
            statement.setString(2, password);

            // OUT parameters
            statement.registerOutParameter(2, Types.VARCHAR);
            statement.registerOutParameter(3, Types.INTEGER);
            statement.registerOutParameter(4, Types.VARCHAR);
            statement.registerOutParameter(5, Types.VARCHAR);
            statement.registerOutParameter(6, Types.VARCHAR);

            statement.execute();


            int isValid = statement.getInt(3);
            if (isValid != 1) {
                throw new BackendException(ErrorCode.INVALID_CREDENTIAL, "Invalid email or password");
            }
            String firstname = statement.getString(4);
            String lastname = statement.getString(5);
            String password_hash = statement.getString(2);
            String role = statement.getString(6);

            User authenticated = User.createForRole(role, user.getEmail(), firstname, lastname, password_hash);
            return Optional.of(authenticated);
        }catch(SQLException e){
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "error during the authentication", e);
        }
    }
}
