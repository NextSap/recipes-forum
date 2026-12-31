package be.lesdalton.models;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class StockUnit {
    private int id_unit;
    private String unit_reference;

    public StockUnit() {
    }

    public StockUnit(int id_unit, String unit_reference) {
        this.id_unit = id_unit;
        this.unit_reference = unit_reference;
    }

    public int getId_unit() {
        return id_unit;
    }

    public void setId_unit(int id_unit) {
        this.id_unit = id_unit;
    }

    public String getUnitReference() {
        return unit_reference;
    }

    public void setUnitReference(String unit_reference) {
        this.unit_reference = unit_reference;
    }
}