package be.lesdalton.models;

import be.lesdalton.exception.BackendException;
import com.fasterxml.jackson.annotation.JsonTypeName;

@JsonTypeName("MODO")
public class Modo extends User{
    public Modo() {
        super();
    }

    public Modo(String email, String firstname, String lastname, String passwordHash, String authToken)
            throws BackendException {
        super(email, firstname, lastname, passwordHash,authToken );
    }

}
