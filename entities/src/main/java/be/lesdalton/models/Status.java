package be.lesdalton.models;

public class Status {
    private int id_status;
    private String name;

    public Status(int id_status, String name) {
        this.id_status = id_status;
        this.name = name;
    }

    public int getId() {
        return id_status;
    }
}
