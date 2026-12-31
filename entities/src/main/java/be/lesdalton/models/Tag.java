package be.lesdalton.models;

import be.lesdalton.dao.Dao;
import be.lesdalton.exception.BackendException;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Tag {
    private Integer id_tag;
    private String name;

    public Tag() {
    }

    public Tag(String name) {
        this.name = name;
    }

    public Tag(int id_tag, String name) {
        this.id_tag = id_tag;
        this.name = name;
    }

    public Integer getId() {
        return id_tag;
    }

    public void setId(Integer id_tag) {
        this.id_tag = id_tag;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // DAO methods
    public static List<Tag> findAll(Dao<Integer, Tag> dao) throws BackendException {

        return dao.findAll() != null ? dao.findAll() : List.of();
    }
}