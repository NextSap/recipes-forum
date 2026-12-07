package be.lesdalton.models;

public class Step {
    private int id_step;
    private int order_number;
    private String instruction;

    public Step() {
    }

    public Step(int order_number, String instruction) {
        this.order_number = order_number;
        this.instruction = instruction;
    }

    public int getOrderNumber() {
        return order_number;
    }

    public String getInstruction() {
        return instruction;
    }

    public void setOrderNumber(int order_number) {
        this.order_number = order_number;
    }

    public void setInstruction(String instruction) {
        this.instruction = instruction;
    }
}
