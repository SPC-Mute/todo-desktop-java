package com.spcmute.todoapp.ui;

import com.spcmute.todoapp.model.Task;
import com.spcmute.todoapp.util.DateUtil;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class TaskTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {"Titulo", "Categoria", "Prioridade", "Status", "Vencimento", "Atrasada"};

    private List<Task> tasks = new ArrayList<>();

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
        fireTableDataChanged();
    }

    public Task getTaskAt(int rowIndex) {
        return tasks.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return tasks.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Task task = tasks.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> task.getTitle();
            case 1 -> task.getCategory() == null || task.getCategory().isBlank() ? "-" : task.getCategory();
            case 2 -> task.getPriority().getLabel();
            case 3 -> task.getStatus().getLabel();
            case 4 -> task.getDueDate() == null ? "-" : DateUtil.format(task.getDueDate());
            case 5 -> task.isOverdue() ? "Sim" : "Nao";
            default -> "";
        };
    }
}
