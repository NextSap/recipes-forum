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
    public Optional<User> authenticate(User user, String password) throws BackendException {
        String sql = "{call PKG_USER.AUTH_USER(?,?,?,?,?,?,?)}";
        if(user == null) return Optional.empty();

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            // IN parameters
            statement.setString(1, user.getEmail());
            statement.setString(2, password);

            // OUT parameters
            statement.registerOutParameter(3, Types.NUMERIC);
            statement.registerOutParameter(4, Types.VARCHAR);
            statement.registerOutParameter(5, Types.VARCHAR);
            statement.registerOutParameter(6, Types.VARCHAR);
            statement.registerOutParameter(7, Types.VARCHAR);

            statement.execute();

            int isValid = statement.getInt(3);

            if (isValid != 1) {
                throw new BackendException(ErrorCode.INVALID_CREDENTIAL, "Invalid email or password");
            }
            String firstname = statement.getString(4);
            String lastname = statement.getString(5);
            String role = statement.getString(6);
            String authToken = statement.getString(7);


            User authenticated = User.createForRole(role, user.getEmail(), firstname, lastname, authToken);
            return Optional.of(authenticated);
        }catch(SQLException e){
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "error during the authentication", e);
        }
    }

    public boolean createAccount(User user) throws BackendException {
        if (user == null) {
            throw new BackendException(ErrorCode.INVALID_INPUT, "user cannot be null");
        }

        String sql = "{call PKG_USER.CREATE_ACCOUNT(?,?,?,?,?,?)}";

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, user.getEmail());
            statement.setString(2, user.getFirstname());
            statement.setString(3, user.getLastname());
            statement.setString(4, user.getPassword());

            statement.registerOutParameter(5, Types.INTEGER);
            statement.registerOutParameter(6, Types.VARCHAR);

            statement.execute();

            int isCreated = statement.getInt(5);
            String auth_token = statement.getString(6);

            if (isCreated == 1) {
                if(auth_token != null && !auth_token.isBlank())
                {
                    user.setAuthToken(auth_token);
                    return true;
                }
                throw new BackendException(ErrorCode.TECHNICAL_ERROR, "erreur lors de la creation du token");
            }
            throw new BackendException(ErrorCode.USER_ALREADY_EXISTS, "L'utilisateur existe déjà ou les données sont invalides.");
        } catch (SQLException e) {
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Erreur lors de la création du compte", e);
        }
    }

    public Optional<String> findEmailByToken(String authToken) throws BackendException {
        if (authToken == null || authToken.isBlank()) {
            return Optional.empty();
        }

        String sql = "{call PKG_USER.FIND_EMAIL_BY_TOKEN(?, ?)}";

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, authToken.trim());
            statement.registerOutParameter(2, Types.VARCHAR);

            statement.execute();

            String email = statement.getString(2);
            return Optional.ofNullable(email);
        } catch (SQLException e) {
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Erreur lors de la résolution du token", e);
        }
    }

    // auth_token
    public String issueAuthToken(String email) throws BackendException {
        if (email == null || email.isBlank()) {
            throw new BackendException(ErrorCode.INVALID_INPUT, "Email requis pour générer un token");
        }

        String sql = "{call PKG_USER.ISSUE_AUTH_TOKEN(?, ?)}";

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, email.trim().toLowerCase());
            statement.registerOutParameter(2, Types.VARCHAR);

            statement.execute();

            String token = statement.getString(2);
            if (token == null || token.isBlank()) {
                throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Impossible de générer un token");
            }
            return token;
        } catch (SQLException e) {
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Erreur lors de la génération du token", e);
        }
    }

    public void revokeAuthToken(String authToken) throws BackendException {
        if (authToken == null || authToken.isBlank()) {
            return;
        }

        String sql = "{call PKG_USER.REVOKE_AUTH_TOKEN(?)}";

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, authToken.trim());
            statement.execute();
        } catch (SQLException e) {
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Erreur lors de la révocation du token", e);
        }
    }
}
