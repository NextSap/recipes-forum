package entity;


import dao.Dao;

import java.util.regex.Pattern;

public class User {
    // properties
    private String email;
    private String firstname;
    private String lastname;
    private String password_hash;

    // ctor
    public User()
    {

    }

    public User(String firstname, String email, String lastname, String password_hash) throws Exception{
        setEmail(email);
        setFirstname(firstname);
        setLastname(lastname);
        setPassword_hash(password_hash);
    }

    // getter and setter


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws Exception {
        final String emailRegex = "^(?=.{1,64}@)[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)*@[^-][A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,})$";
        if (!Pattern.compile(emailRegex).matcher(email).matches())
            throw new Exception("Email is not valid");
        this.email = email;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) throws Exception{
        if(firstname == null || firstname.isBlank()) throw new Exception("firstname cannot be null or empty");
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) throws Exception {
        if(lastname == null || lastname.isBlank()) throw new Exception("lastname cannot be null or empty");
        this.lastname = lastname;
    }

    public String getPassword_hash() {
        return password_hash;
    }

    public void setPassword_hash(String password_hash) throws Exception {
        if(password_hash == null || password_hash.isBlank()) throw new Exception("password cannot be null or empty");
        this.password_hash = password_hash;
    }

    // function
    public static User get (Dao<String, User> userDao, String email) throws Exception {
        if(email == null || email.isBlank())
        {
            throw new Exception("email cannot be null");
        }
        return userDao.findById(email).orElse(null);
    }

    public boolean verifyPassword(String password)
    {
        return true;
    }

    // function override
}
