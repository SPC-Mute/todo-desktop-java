package com.spcmute.todoapp.service;

import com.spcmute.todoapp.model.Task;
import com.spcmute.todoapp.repository.TaskRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio em memoria usado apenas nos testes do TaskService, para
 * isolar a logica de negocio de qualquer acesso a disco.
 */
class InMemoryTaskRepository implements TaskRepository {

    private List<Task> tasks = new ArrayList<>();
    private int saveCount = 0;

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(tasks);
    }

    @Override
    public void saveAll(List<Task> tasks) {
        this.tasks = new ArrayList<>(tasks);
        this.saveCount++;
    }

    int getSaveCount() {
        return saveCount;
    }
}
