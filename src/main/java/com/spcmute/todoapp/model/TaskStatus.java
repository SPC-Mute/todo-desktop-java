package com.spcmute.todoapp.model;

public enum TaskStatus {
    PENDING("Pendente"),
    IN_PROGRESS("Em andamento"),
    DONE("Concluida");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
