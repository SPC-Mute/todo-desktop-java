package com.spcmute.todoapp.service;

import com.spcmute.todoapp.model.Priority;
import com.spcmute.todoapp.model.Task;
import com.spcmute.todoapp.model.TaskStatus;
import com.spcmute.todoapp.repository.TaskRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;

/**
 * Camada de regras de negocio do gerenciador de tarefas. Mantem a lista de
 * tarefas em memoria e delega a persistencia ao {@link TaskRepository} a
 * cada mutacao.
 */
public class TaskService {

    private final TaskRepository repository;
    private final List<Task> tasks;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
        this.tasks = new ArrayList<>(repository.findAll());
    }

    public List<Task> getAll() {
        List<Task> copy = new ArrayList<>(tasks);
        copy.sort(Comparator.comparing(Task::getCreatedAt).reversed());
        return copy;
    }

    public Task addTask(String title, String description, String category, Priority priority, LocalDate dueDate) {
        validateTitle(title);
        Task task = new Task(title.trim(), description, category, priority, dueDate);
        tasks.add(task);
        persist();
        return task;
    }

    public Task updateTask(String id, String title, String description, String category,
                            Priority priority, LocalDate dueDate) {
        validateTitle(title);
        Task task = findByIdOrThrow(id);
        task.setTitle(title.trim());
        task.setDescription(description);
        task.setCategory(category);
        task.setPriority(priority);
        task.setDueDate(dueDate);
        persist();
        return task;
    }

    public Task setStatus(String id, TaskStatus status) {
        Task task = findByIdOrThrow(id);
        task.setStatus(status);
        persist();
        return task;
    }

    public void deleteTask(String id) {
        boolean removed = tasks.removeIf(t -> t.getId().equals(id));
        if (!removed) {
            throw new TaskValidationException("Tarefa nao encontrada: " + id);
        }
        persist();
    }

    public List<Task> filter(TaskFilter filter) {
        List<Task> result = new ArrayList<>();
        String search = filter.getSearchText() == null ? null : filter.getSearchText().trim().toLowerCase();

        for (Task task : tasks) {
            if (filter.getStatus() != null && task.getStatus() != filter.getStatus()) {
                continue;
            }
            if (filter.getPriority() != null && task.getPriority() != filter.getPriority()) {
                continue;
            }
            if (filter.getCategory() != null && !filter.getCategory().isBlank()
                    && !filter.getCategory().equalsIgnoreCase(task.getCategory())) {
                continue;
            }
            if (filter.isOnlyOverdue() && !task.isOverdue()) {
                continue;
            }
            if (search != null && !search.isEmpty()) {
                boolean matchesTitle = task.getTitle() != null && task.getTitle().toLowerCase().contains(search);
                boolean matchesDescription = task.getDescription() != null
                        && task.getDescription().toLowerCase().contains(search);
                if (!matchesTitle && !matchesDescription) {
                    continue;
                }
            }
            result.add(task);
        }

        result.sort(Comparator.comparing(Task::getCreatedAt).reversed());
        return result;
    }

    public TaskStats getStats() {
        int total = tasks.size();
        int pending = 0;
        int inProgress = 0;
        int done = 0;
        int overdue = 0;

        for (Task task : tasks) {
            switch (task.getStatus()) {
                case PENDING -> pending++;
                case IN_PROGRESS -> inProgress++;
                case DONE -> done++;
            }
            if (task.isOverdue()) {
                overdue++;
            }
        }

        return new TaskStats(total, pending, inProgress, done, overdue);
    }

    public List<String> getCategories() {
        TreeSet<String> categories = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Task task : tasks) {
            if (task.getCategory() != null && !task.getCategory().isBlank()) {
                categories.add(task.getCategory().trim());
            }
        }
        return new ArrayList<>(categories);
    }

    private Task findByIdOrThrow(String id) {
        Optional<Task> found = tasks.stream().filter(t -> t.getId().equals(id)).findFirst();
        return found.orElseThrow(() -> new TaskValidationException("Tarefa nao encontrada: " + id));
    }

    private void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new TaskValidationException("O titulo da tarefa e obrigatorio.");
        }
        if (title.trim().length() > 150) {
            throw new TaskValidationException("O titulo da tarefa deve ter no maximo 150 caracteres.");
        }
    }

    private void persist() {
        repository.saveAll(tasks);
    }
}
