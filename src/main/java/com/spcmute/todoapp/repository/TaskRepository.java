package com.spcmute.todoapp.repository;

import com.spcmute.todoapp.model.Task;

import java.util.List;

public interface TaskRepository {

    List<Task> findAll();

    void saveAll(List<Task> tasks);
}
