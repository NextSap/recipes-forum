package be.lesdalton.dto.requests;

public class StepDto {
    private int orderNumber;
    private String instruction;

    public StepDto() {
    }

    public StepDto(int orderNumber, String instruction) {
        setOrderNumber(orderNumber);
        setInstruction(instruction);
    }

    public int getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(int orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getInstruction() {
        return instruction;
    }

    public void setInstruction(String instruction) {
        this.instruction = instruction;
    }
}
