package com.spcmute.todoapp.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.spcmute.todoapp.model.Task;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Persiste as tarefas em um arquivo JSON local. Cada instancia aponta para um
 * unico arquivo, o que permite usar caminhos temporarios isolados nos testes.
 */
public class JsonTaskRepository implements TaskRepository {

    private static final Type TASK_LIST_TYPE = new TypeToken<ArrayList<Task>>() {}.getType();

    private final Path storageFile;
    private final Gson gson;

    public JsonTaskRepository(Path storageFile) {
        this.storageFile = storageFile;
        this.gson = new GsonBuilder()
                .registerTypeAdapter(java.time.LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(java.time.LocalDateTime.class, new LocalDateTimeAdapter())
                .setPrettyPrinting()
                .create();
    }

    public static Path defaultStorageFile() {
        String home = System.getProperty("user.home");
        return Path.of(home, ".todo-desktop", "tasks.json");
    }

    @Override
    public List<Task> findAll() {
        if (!Files.exists(storageFile)) {
            return new ArrayList<>();
        }
        try (Reader reader = Files.newBufferedReader(storageFile, StandardCharsets.UTF_8)) {
            List<Task> tasks = gson.fromJson(reader, TASK_LIST_TYPE);
            return tasks != null ? tasks : new ArrayList<>();
        } catch (IOException e) {
            throw new RepositoryException("Falha ao ler o arquivo de tarefas: " + storageFile, e);
        }
    }

    @Override
    public void saveAll(List<Task> tasks) {
        try {
            Path parent = storageFile.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(storageFile, StandardCharsets.UTF_8)) {
                gson.toJson(tasks, TASK_LIST_TYPE, writer);
            }
        } catch (IOException e) {
            throw new RepositoryException("Falha ao salvar o arquivo de tarefas: " + storageFile, e);
        }
    }
}
