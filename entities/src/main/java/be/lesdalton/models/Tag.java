package be.lesdalton.models;

public class Tag {
    private int id_tag;
    private String name;

    public Tag() {
    }

    public Tag(int id_tag, String name) {
        this.id_tag = id_tag;
        this.name = name;
    }

    public int getId() {
        return id_tag;
    }

    public void setId(int id_tag) {
        this.id_tag = id_tag;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}