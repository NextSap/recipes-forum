package be.lesdalton.api.dao;

import be.lesdalton.api.config.Database;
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
    public void authenticate(User user, String password) throws BackendException {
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

            if (isValid != 1) {
                throw new BackendException(ErrorCode.INVALID_CREDENTIAL, "Invalid email or password");
            }
            String firstname = statement.getString(4);
            String lastname = statement.getString(5);

            user.setFirstname(firstname);
            user.setLastname(lastname);
            user.setPassword_hash(statement.getString(2));

        }catch(SQLException e){
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "error during the authentication", e);
        }
    }

    public boolean createAccount(User user) throws BackendException {
        if (user == null) {
            throw new BackendException(ErrorCode.INVALID_INPUT, "user cannot be null");
        }

        String sql = "{call PKG_USER.CREATE_ACCOUNT(?,?,?,?,?)}";

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, user.getEmail());
            statement.setString(2, user.getFirstname());
            statement.setString(3, user.getLastname());
            statement.setString(4, user.getPassword_hash());

            statement.registerOutParameter(4, Types.VARCHAR);
            statement.registerOutParameter(5, Types.INTEGER);

            statement.execute();

            int isCreated = statement.getInt(5);

            if (isCreated == 1) {
                return true;
            }
            throw new BackendException(ErrorCode.USER_ALREADY_EXISTS, "L'utilisateur existe déjà ou les données sont invalides.");
        } catch (SQLException e) {
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Erreur lors de la création du compte", e);
        }
    }
}
