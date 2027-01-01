package be.lesdalton.models;

import be.lesdalton.exception.BackendException;
import com.fasterxml.jackson.annotation.JsonTypeName;

@JsonTypeName("ADMIN")
public class Admin extends User{
    public Admin() {
        super();
    }

    public Admin(String email, String firstname, String lastname, String passwordHash, String authToken)
            throws BackendException {
        super(email, firstname, lastname, passwordHash, authToken);
    }
}
