package be.lesdalton.models;


import be.lesdalton.dao.IUserDao;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.regex.Pattern;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type",
        defaultImpl = User.class
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = User.class, name = "USER"),
        @JsonSubTypes.Type(value = Modo.class, name = "MODO"),
        @JsonSubTypes.Type(value = Admin.class, name = "ADMIN")
})
public class User {
    // properties
    private String email;
    private String firstname;
    private String lastname;
    private String authToken;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    // ctor
    public User() {

    }

    public User(String email, String firstname, String lastname, String password, String authToken) throws BackendException {
        setEmail(email);
        setFirstname(firstname);
        setLastname(lastname);
        setPassword(password);
        setAuthToken(authToken);
    }
    public User(String email, String firstname, String lastname, String password) throws BackendException {
        setEmail(email);
        setFirstname(firstname);
        setLastname(lastname);
        setPassword(password);
    }
    public User(String email, String password) throws BackendException
    {
        setEmail(email);
        setPassword(password);
    }

    public static User createForRole(String role, String email, String firstname, String lastname, String authToken)
            throws BackendException {
        User user = switch (role == null ? "USER" : role.trim().toUpperCase()) {
            case "ADMIN" -> new Admin();
            case "MODO"  -> new Modo();
            default      -> new User();
        };
        user.setEmail(email);
        user.setFirstname(firstname);
        user.setLastname(lastname);
        user.setAuthToken(authToken);
        return user;
    }

    // getter and setter


    public String getAuthToken() {
        return authToken;
    }

    public void setAuthToken(String authToken) throws BackendException {
        if (authToken == null || authToken.isBlank()) {
            throw new BackendException(ErrorCode.INVALID_INPUT, "auth_token cannot be null");
        }
        this.authToken = authToken;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws BackendException {
        final String emailRegex = "^(?=.{1,64}@)[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)*@[^-][A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,})$";
        if (email == null || !Pattern.compile(emailRegex).matcher(email).matches())
            throw new BackendException(ErrorCode.INVALID_INPUT, "Email is not valid");
        this.email = email;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) throws BackendException {
        if (firstname == null || firstname.isBlank())
            throw new BackendException(ErrorCode.INVALID_INPUT, "firstname cannot be null or empty");
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) throws BackendException {
        if (lastname == null || lastname.isBlank())
            throw new BackendException(ErrorCode.INVALID_INPUT, "lastname cannot be null or empty");
        this.lastname = lastname;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) throws BackendException {
        if (password == null || password.isBlank() || password.length() < 8)
            throw new BackendException(ErrorCode.INVALID_INPUT, "password cannot be null or empty");
        this.password = password;
    }

    public boolean canSee(Recipe recipe) {
        return this instanceof Modo || this instanceof Admin ||
                this.getEmail().equals(recipe.getUser().getEmail()) ||
                recipe.getStatus().getName().equals("PUBLISHED");
    }

    // function
    public User auth(IUserDao<String, User> userDao, String password) throws BackendException {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new BackendException(ErrorCode.INVALID_INPUT, "email or password cannot be null");
        }
         return userDao.authenticate(this, password).orElseThrow(()-> new BackendException(ErrorCode.INVALID_CREDENTIAL, "Invalid email or password"));
    }

    public boolean isAuthorized(String role) {
        return switch (role) {
            case "ADMIN" -> this instanceof Admin;
            case "MODO"  -> this instanceof Modo || this instanceof Admin;
            case "USER"  -> true;
            default      -> false;
        };
    }

    public void clearAuthToken()
    {
        authToken = null;
    }

    public boolean createAccount(IUserDao<String, User> userDao) throws BackendException
    {
        return userDao.createAccount(this);
    }

    public void deletePassword()
    {
        password = null;
    }


// function override
}