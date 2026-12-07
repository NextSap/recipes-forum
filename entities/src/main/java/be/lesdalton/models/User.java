package be.lesdalton.models;

public class User {
    private String email;
    private String firstname;
    private String lastname;
    private String password_hash;

    public User(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
