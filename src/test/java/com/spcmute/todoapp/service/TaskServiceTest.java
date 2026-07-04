package com.spcmute.todoapp.service;

import com.spcmute.todoapp.model.Priority;
import com.spcmute.todoapp.model.Task;
import com.spcmute.todoapp.model.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

    private InMemoryTaskRepository repository;
    private TaskService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTaskRepository();
        service = new TaskService(repository);
    }

    @Test
    void addsTaskWithDefaultPendingStatus() {
        Task task = service.addTask("Estudar Java", "Revisar streams", "Estudos", Priority.HIGH,
                LocalDate.now().plusDays(3));

        assertEquals(TaskStatus.PENDING, task.getStatus());
        assertEquals(1, service.getAll().size());
        assertEquals(1, repository.getSaveCount());
    }

    @Test
    void rejectsBlankTitle() {
        assertThrows(TaskValidationException.class,
                () -> service.addTask("   ", "desc", "cat", Priority.LOW, null));
    }

    @Test
    void rejectsTitleLongerThan150Characters() {
        String longTitle = "a".repeat(151);
        assertThrows(TaskValidationException.class,
                () -> service.addTask(longTitle, "desc", "cat", Priority.LOW, null));
    }

    @Test
    void updatesExistingTask() {
        Task task = service.addTask("Titulo original", "desc", "cat", Priority.LOW, null);

        Task updated = service.updateTask(task.getId(), "Titulo novo", "nova desc", "nova cat",
                Priority.HIGH, LocalDate.now());

        assertEquals("Titulo novo", updated.getTitle());
        assertEquals(Priority.HIGH, updated.getPriority());
    }

    @Test
    void throwsWhenUpdatingUnknownTask() {
        assertThrows(TaskValidationException.class,
                () -> service.updateTask("id-inexistente", "titulo", "desc", "cat", Priority.LOW, null));
    }

    @Test
    void deletesTask() {
        Task task = service.addTask("Tarefa a remover", null, null, Priority.MEDIUM, null);

        service.deleteTask(task.getId());

        assertTrue(service.getAll().isEmpty());
    }

    @Test
    void throwsWhenDeletingUnknownTask() {
        assertThrows(TaskValidationException.class, () -> service.deleteTask("nao-existe"));
    }

    @Test
    void marksTaskAsOverdueWhenDueDateHasPassedAndNotDone() {
        Task task = service.addTask("Tarefa vencida", null, null, Priority.LOW, LocalDate.now().minusDays(1));

        assertTrue(task.isOverdue());

        service.setStatus(task.getId(), TaskStatus.DONE);
        List<Task> all = service.getAll();
        assertFalse(all.get(0).isOverdue());
    }

    @Test
    void filtersByStatusPriorityAndSearchText() {
        service.addTask("Comprar leite", "no mercado", "Casa", Priority.LOW, null);
        Task work = service.addTask("Revisar relatorio", "trabalho urgente", "Trabalho", Priority.HIGH, null);
        service.setStatus(work.getId(), TaskStatus.IN_PROGRESS);

        TaskFilter filter = new TaskFilter().setStatus(TaskStatus.IN_PROGRESS);
        List<Task> result = service.filter(filter);

        assertEquals(1, result.size());
        assertEquals("Revisar relatorio", result.get(0).getTitle());

        TaskFilter searchFilter = new TaskFilter().setSearchText("leite");
        assertEquals(1, service.filter(searchFilter).size());
    }

    @Test
    void computesStatsCorrectly() {
        Task t1 = service.addTask("A", null, null, Priority.LOW, LocalDate.now().minusDays(2));
        Task t2 = service.addTask("B", null, null, Priority.MEDIUM, null);
        service.setStatus(t2.getId(), TaskStatus.DONE);
        service.addTask("C", null, null, Priority.HIGH, null);

        TaskStats stats = service.getStats();

        assertEquals(3, stats.getTotal());
        assertEquals(1, stats.getDone());
        assertEquals(2, stats.getPending());
        assertEquals(1, stats.getOverdue());
    }

    @Test
    void returnsDistinctSortedCategories() {
        service.addTask("A", null, "trabalho", Priority.LOW, null);
        service.addTask("B", null, "Casa", Priority.LOW, null);
        service.addTask("C", null, "TRABALHO", Priority.LOW, null);

        List<String> categories = service.getCategories();

        assertEquals(2, categories.size());
    }
}
