package be.lesdalton.api.dao;

import be.lesdalton.api.config.Database;
import be.lesdalton.dao.Dao;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import be.lesdalton.models.StockUnit;
import jakarta.enterprise.context.ApplicationScoped;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class StockUnitDao implements Dao<Integer, StockUnit> {
    @Override
    public List<StockUnit> findAll() throws BackendException {
        String sql = "{ call pkg_catalog.get_all_units(?) }";
        List<StockUnit> stockUnits = new ArrayList<>();

        try (Connection conn = Database.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.execute();

            try (ResultSet rs = cs.getObject(1, ResultSet.class)) {
                if (rs != null) {
                    while (rs.next()) {
                        StockUnit stockUnit = new StockUnit();
                        stockUnit.setId(rs.getInt("id_unit"));
                        stockUnit.setUnitReference(rs.getString("unit_reference"));
                        stockUnits.add(stockUnit);
                    }
                }
            }
            return stockUnits;
        } catch (SQLException e) {
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Erreur lors de la récupération des unités de mesure.", e);
        }
    }
}
