package be.lesdalton.models;


import be.lesdalton.dao.IUserDao;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;

import java.util.regex.Pattern;

public class User {
    // properties
    private String email;
    private String firstname;
    private String lastname;
    private String password_hash;

    // ctor
    public User() {

    }

    public User(String email, String password_hash) throws BackendException
    {
        setEmail(email);
        setPassword_hash(password_hash);
    }

    public User(String email, String firstname, String lastname, String password_hash) throws BackendException {
        setEmail(email);
        setFirstname(firstname);
        setLastname(lastname);
        setPassword_hash(password_hash);
    }

    // getter and setter


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws BackendException {
        final String emailRegex = "^(?=.{1,64}@)[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)*@[^-][A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,})$";
        if (!Pattern.compile(emailRegex).matcher(email).matches())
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

    public String getPassword_hash() {
        return password_hash;
    }

    public void setPassword_hash(String password_hash) throws BackendException {
        if (password_hash == null || password_hash.isBlank())
            throw new BackendException(ErrorCode.INVALID_INPUT, "password cannot be null or empty");
        this.password_hash = password_hash;
    }

    // function
    public void auth(IUserDao<String, User> userDao, String password) throws BackendException {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new BackendException(ErrorCode.INVALID_INPUT, "email or password cannot be null");
        }

        userDao.authenticate(this, password);
    }

    public boolean createAccount(IUserDao<String, User> userDao) throws BackendException
    {
        return userDao.createAccount(this);
    }


// function override
}