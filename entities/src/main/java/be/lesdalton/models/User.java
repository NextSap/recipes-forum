package be.lesdalton.models;

public class User {
    private String email;
    private String firstname;
    private String lastname;
    private String password_hash;

    public User() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}