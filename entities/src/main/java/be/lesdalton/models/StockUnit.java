package be.lesdalton.models;

public class StockUnit {
    private int id_unit;
    private String unit_reference;

    public StockUnit(int id_unit, String unit_reference) {
        this.id_unit = id_unit;
        this.unit_reference = unit_reference;
    }

    public int getId() {
        return id_unit;
    }
}
