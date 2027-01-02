package be.lesdalton.api.dao;

import be.lesdalton.api.config.Database;
import be.lesdalton.dto.StatsDto;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import be.lesdalton.models.Recipe;
import jakarta.enterprise.context.ApplicationScoped;

import java.sql.*;

@ApplicationScoped
public class StatsDao {
    public StatsDto getStats(String requesterEmail) throws BackendException {
        String sql = "{ call pkg_stats.get_stats(?, ?, ?, ?, ?, ?, ?) }";
        try (Connection conn = Database.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setString(1, requesterEmail);
            cs.registerOutParameter(2, Types.NUMERIC); // to_validate
            cs.registerOutParameter(3, Types.NUMERIC); // published
            cs.registerOutParameter(4, Types.NUMERIC); // inactive
            cs.registerOutParameter(5, Types.NUMERIC); // total views
            cs.registerOutParameter(6, Types.TIMESTAMP); // computed_at
            cs.registerOutParameter(7, Types.REF_CURSOR); // top 3
            cs.execute();

            StatsDto dto = new StatsDto();
            dto.setToValidateCount(cs.getObject(2, Integer.class));
            dto.setPublishedCount(cs.getObject(3, Integer.class));
            dto.setInactiveCount(cs.getObject(4, Integer.class));
            dto.setTotalViews(cs.getObject(5, Long.class));
            Timestamp computedAt = cs.getTimestamp(6);
            dto.setComputedAt(computedAt != null ? computedAt.toLocalDateTime().toString() : null);

            try (ResultSet rs = cs.getObject(7, ResultSet.class)) {
                while (rs != null && rs.next()) {
                    dto.getTopRecipes().add(new Recipe(rs.getInt("id_recipe"),
                                                       rs.getString("name"),
                                                       rs.getInt("views_count")));
                }
            }
            return dto;
        } catch (SQLException e) {
            System.err.println(
                    "StatsDao.getStats - Erreur SQL [code=" + e.getErrorCode()
                            + ", state=" + e.getSQLState()
                            + "]" + e.getMessage()
            );
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Échec de la récupération des statistiques en base de données", e);
        }
    }

    public void recompute(String requesterEmail) throws BackendException {
        try (Connection conn = Database.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall("{ call pkg_stats.recompute_all_manually(?) }")) {
            cs.setString(1, requesterEmail);
            cs.execute();
        } catch (SQLException e) {
            System.err.println(
                    "StatsDao.getStats - Erreur SQL [code=" + e.getErrorCode()
                            + ", state=" + e.getSQLState()
                            + "]" + e.getMessage()
            );
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Échec du recalcul manuel des statistiques en base de données", e);
        }
    }
}
