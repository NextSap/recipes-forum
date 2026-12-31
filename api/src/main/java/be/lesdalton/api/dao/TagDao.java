package be.lesdalton.api.dao;

import be.lesdalton.api.config.Database;
import be.lesdalton.dao.Dao;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import be.lesdalton.models.Tag;
import jakarta.enterprise.context.ApplicationScoped;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class TagDao implements Dao<Integer, Tag> {
    @Override
    public List<Tag> findAll() throws BackendException {
        String sql = "{ call pkg_catalog.get_all_tags(?) }";
        List<Tag> tags = new ArrayList<>();

        try (Connection conn = Database.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.execute();

            try (ResultSet rs = cs.getObject(1, ResultSet.class)) {
                if (rs != null) {
                    while (rs.next()) {
                        Tag tag = new Tag();
                        tag.setId(rs.getInt("id_tag"));
                        tag.setName(rs.getString("name"));
                        tags.add(tag);
                    }
                }
            }
            return tags;
        } catch (SQLException e) {
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Erreur lors de la récupération des familles.", e);
        }
    }
}
