package be.lesdalton.models;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Step {
    private int id_step;
    private int order_number;
    private String instruction;

    public Step() {
    }

    public int getId() {
        return id_step;
    }

    public void setId_step(int id_step) {
        this.id_step = id_step;
    }

    public int getOrder_number() {
        return order_number;
    }

    public void setOrder_number(int order_number) {
        this.order_number = order_number;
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