package com.spcmute.todoapp.repository;

import com.spcmute.todoapp.model.Priority;
import com.spcmute.todoapp.model.Task;
import com.spcmute.todoapp.model.TaskStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonTaskRepositoryTest {

    @Test
    void returnsEmptyListWhenFileDoesNotExist(@TempDir Path tempDir) {
        JsonTaskRepository repository = new JsonTaskRepository(tempDir.resolve("nao-existe.json"));

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void savesAndReloadsTasksPreservingFields(@TempDir Path tempDir) {
        Path file = tempDir.resolve("tasks.json");
        JsonTaskRepository repository = new JsonTaskRepository(file);

        Task task = new Task("Comprar presente", "Aniversario da Ana", "Pessoal", Priority.HIGH,
                LocalDate.of(2026, 8, 15));
        task.setStatus(TaskStatus.IN_PROGRESS);

        repository.saveAll(List.of(task));

        assertTrue(file.toFile().exists());

        JsonTaskRepository reloaded = new JsonTaskRepository(file);
        List<Task> tasks = reloaded.findAll();

        assertEquals(1, tasks.size());
        Task loaded = tasks.get(0);
        assertEquals(task.getId(), loaded.getId());
        assertEquals("Comprar presente", loaded.getTitle());
        assertEquals("Aniversario da Ana", loaded.getDescription());
        assertEquals("Pessoal", loaded.getCategory());
        assertEquals(Priority.HIGH, loaded.getPriority());
        assertEquals(TaskStatus.IN_PROGRESS, loaded.getStatus());
        assertEquals(LocalDate.of(2026, 8, 15), loaded.getDueDate());
        assertEquals(task.getCreatedAt(), loaded.getCreatedAt());
    }

    @Test
    void createsParentDirectoriesWhenSaving(@TempDir Path tempDir) {
        Path nestedFile = tempDir.resolve("nested/dir/tasks.json");
        JsonTaskRepository repository = new JsonTaskRepository(nestedFile);

        repository.saveAll(List.of(new Task("Tarefa", null, null, Priority.LOW, null)));

        assertTrue(nestedFile.toFile().exists());
    }
}
