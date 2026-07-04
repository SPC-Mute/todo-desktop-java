package com.spcmute.todoapp.ui;

import com.spcmute.todoapp.model.Priority;
import com.spcmute.todoapp.model.Task;
import com.spcmute.todoapp.model.TaskStatus;
import com.spcmute.todoapp.repository.JsonTaskRepository;
import com.spcmute.todoapp.service.TaskFilter;
import com.spcmute.todoapp.service.TaskService;
import com.spcmute.todoapp.service.TaskValidationException;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    private static final String ALL_OPTION = "Todos";

    private final TaskService taskService;

    private final JTextField searchField = new JTextField(20);
    private final JComboBox<String> statusFilter = new JComboBox<>();
    private final JComboBox<String> priorityFilter = new JComboBox<>();
    private final JComboBox<String> categoryFilter = new JComboBox<>();
    private final JCheckBox onlyOverdueCheck = new JCheckBox("Somente atrasadas");

    private final TaskTableModel tableModel = new TaskTableModel();
    private final JTable table = new JTable(tableModel);
    private final StatsPanel statsPanel = new StatsPanel();

    public MainFrame() {
        this(new TaskService(new JsonTaskRepository(JsonTaskRepository.defaultStorageFile())));
    }

    public MainFrame(TaskService taskService) {
        super("Gerenciador de Tarefas");
        this.taskService = taskService;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 560);
        setMinimumSize(new Dimension(700, 420));

        buildLayout();
        refreshAll();

        setLocationRelativeTo(null);
    }

    private void buildLayout() {
        setLayout(new BorderLayout());
        add(buildFilterPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        south.add(statsPanel, BorderLayout.NORTH);
        south.add(buildActionPanel(), BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editSelectedTask();
                }
            }
        });
    }

    private JPanel buildFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));

        panel.add(new JLabel("Buscar:"));
        panel.add(searchField);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshTable();
            }
        });

        statusFilter.addItem(ALL_OPTION);
        for (TaskStatus status : TaskStatus.values()) {
            statusFilter.addItem(status.getLabel());
        }
        statusFilter.addActionListener(e -> refreshTable());
        panel.add(new JLabel("Status:"));
        panel.add(statusFilter);

        priorityFilter.addItem(ALL_OPTION);
        for (Priority priority : Priority.values()) {
            priorityFilter.addItem(priority.getLabel());
        }
        priorityFilter.addActionListener(e -> refreshTable());
        panel.add(new JLabel("Prioridade:"));
        panel.add(priorityFilter);

        categoryFilter.addActionListener(e -> refreshTable());
        panel.add(new JLabel("Categoria:"));
        panel.add(categoryFilter);

        onlyOverdueCheck.addActionListener(e -> refreshTable());
        panel.add(onlyOverdueCheck);

        return panel;
    }

    private JPanel buildActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));

        JButton newButton = new JButton("Nova tarefa");
        JButton editButton = new JButton("Editar");
        JButton deleteButton = new JButton("Excluir");
        JButton completeButton = new JButton("Marcar concluida");

        newButton.addActionListener(e -> createTask());
        editButton.addActionListener(e -> editSelectedTask());
        deleteButton.addActionListener(e -> deleteSelectedTask());
        completeButton.addActionListener(e -> completeSelectedTask());

        panel.add(newButton);
        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(completeButton);
        return panel;
    }

    private void createTask() {
        TaskDialog dialog = new TaskDialog(this, "Nova tarefa", null, taskService.getCategories());
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }
        try {
            taskService.addTask(dialog.getTitleValue(), dialog.getDescriptionValue(), dialog.getCategoryValue(),
                    dialog.getPriorityValue(), dialog.getDueDateValue());
            refreshAll();
        } catch (TaskValidationException e) {
            showError(e.getMessage());
        }
    }

    private void editSelectedTask() {
        Task selected = getSelectedTask();
        if (selected == null) {
            return;
        }
        TaskDialog dialog = new TaskDialog(this, "Editar tarefa", selected, taskService.getCategories());
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }
        try {
            taskService.updateTask(selected.getId(), dialog.getTitleValue(), dialog.getDescriptionValue(),
                    dialog.getCategoryValue(), dialog.getPriorityValue(), dialog.getDueDateValue());
            taskService.setStatus(selected.getId(), dialog.getStatusValue());
            refreshAll();
        } catch (TaskValidationException e) {
            showError(e.getMessage());
        }
    }

    private void deleteSelectedTask() {
        Task selected = getSelectedTask();
        if (selected == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Excluir a tarefa \"" + selected.getTitle() + "\"?",
                "Confirmar exclusao", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            taskService.deleteTask(selected.getId());
            refreshAll();
        }
    }

    private void completeSelectedTask() {
        Task selected = getSelectedTask();
        if (selected == null) {
            return;
        }
        taskService.setStatus(selected.getId(), TaskStatus.DONE);
        refreshAll();
    }

    private Task getSelectedTask() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            showError("Selecione uma tarefa na tabela.");
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        return tableModel.getTaskAt(modelRow);
    }

    private void refreshAll() {
        refreshCategoryFilterItems();
        refreshTable();
    }

    private void refreshCategoryFilterItems() {
        String previouslySelected = (String) categoryFilter.getSelectedItem();
        categoryFilter.removeAllItems();
        categoryFilter.addItem(ALL_OPTION);
        for (String category : taskService.getCategories()) {
            categoryFilter.addItem(category);
        }
        if (previouslySelected != null) {
            categoryFilter.setSelectedItem(previouslySelected);
        }
    }

    private void refreshTable() {
        TaskFilter filter = new TaskFilter();
        filter.setSearchText(searchField.getText());
        filter.setOnlyOverdue(onlyOverdueCheck.isSelected());

        String statusSelected = (String) statusFilter.getSelectedItem();
        if (statusSelected != null && !statusSelected.equals(ALL_OPTION)) {
            for (TaskStatus status : TaskStatus.values()) {
                if (status.getLabel().equals(statusSelected)) {
                    filter.setStatus(status);
                }
            }
        }

        String prioritySelected = (String) priorityFilter.getSelectedItem();
        if (prioritySelected != null && !prioritySelected.equals(ALL_OPTION)) {
            for (Priority priority : Priority.values()) {
                if (priority.getLabel().equals(prioritySelected)) {
                    filter.setPriority(priority);
                }
            }
        }

        String categorySelected = (String) categoryFilter.getSelectedItem();
        if (categorySelected != null && !categorySelected.equals(ALL_OPTION)) {
            filter.setCategory(categorySelected);
        }

        List<Task> filtered = new ArrayList<>(taskService.filter(filter));
        tableModel.setTasks(filtered);
        statsPanel.update(taskService.getStats());
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Erro", JOptionPane.WARNING_MESSAGE);
    }
}
