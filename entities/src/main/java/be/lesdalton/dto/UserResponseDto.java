package be.lesdalton.dto;

public class UserResponseDto {
    private String email;
    private String firstname;
    private String lastname;

    public UserResponseDto(String email, String firstname, String lastname) {
        setEmail(email);
        setFirstname(firstname);
        setLastname(lastname);
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


}
