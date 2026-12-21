package be.lesdalton.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserLoginDto {
    private String email;
    private String password;

    public UserLoginDto(String email, String password) {
        setEmail(email);
        setPassword(password);
    }
    public UserLoginDto(){}

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
