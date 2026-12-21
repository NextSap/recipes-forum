package be.lesdalton.models;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Status {
    private int id_status;
    private String name;

    public Status() {
    }

    public Status(int id_status, String name) {
        this.id_status = id_status;
        this.name = name;
    }

    public Status(String name) {
        this.name = name;
    }

    public void setId(int id_status) {
        this.id_status = id_status;
    }

    public int getId() {
        return id_status;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}