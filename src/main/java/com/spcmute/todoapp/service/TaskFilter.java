package com.spcmute.todoapp.service;

import com.spcmute.todoapp.model.Priority;
import com.spcmute.todoapp.model.TaskStatus;

/**
 * Criterios opcionais usados para filtrar a lista de tarefas na UI.
 * Qualquer campo nulo ou em branco e ignorado no filtro.
 */
public class TaskFilter {

    private TaskStatus status;
    private Priority priority;
    private String category;
    private String searchText;
    private boolean onlyOverdue;

    public TaskStatus getStatus() {
        return status;
    }

    public TaskFilter setStatus(TaskStatus status) {
        this.status = status;
        return this;
    }

    public Priority getPriority() {
        return priority;
    }

    public TaskFilter setPriority(Priority priority) {
        this.priority = priority;
        return this;
    }

    public String getCategory() {
        return category;
    }

    public TaskFilter setCategory(String category) {
        this.category = category;
        return this;
    }

    public String getSearchText() {
        return searchText;
    }

    public TaskFilter setSearchText(String searchText) {
        this.searchText = searchText;
        return this;
    }

    public boolean isOnlyOverdue() {
        return onlyOverdue;
    }

    public TaskFilter setOnlyOverdue(boolean onlyOverdue) {
        this.onlyOverdue = onlyOverdue;
        return this;
    }
}
