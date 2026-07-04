package com.spcmute.todoapp.ui;

import com.spcmute.todoapp.model.Priority;
import com.spcmute.todoapp.model.Task;
import com.spcmute.todoapp.model.TaskStatus;
import com.spcmute.todoapp.util.DateUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Dialogo modal para criar ou editar uma tarefa. Usado tanto para "Nova
 * tarefa" (existing == null) quanto para "Editar tarefa".
 */
public class TaskDialog extends JDialog {

    private final JTextField titleField = new JTextField(25);
    private final JTextArea descriptionArea = new JTextArea(4, 25);
    private final JComboBox<String> categoryCombo;
    private final JComboBox<Priority> priorityCombo = new JComboBox<>(Priority.values());
    private final JComboBox<TaskStatus> statusCombo = new JComboBox<>(TaskStatus.values());
    private final JTextField dueDateField = new JTextField(10);

    private boolean confirmed = false;

    public TaskDialog(Frame owner, String title, Task existing, List<String> categorySuggestions) {
        super(owner, title, true);
        this.categoryCombo = new JComboBox<>(categorySuggestions.toArray(new String[0]));
        this.categoryCombo.setEditable(true);

        buildLayout();
        if (existing != null) {
            populateFrom(existing);
        }

        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void buildLayout() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        int row = 0;
        addRow(form, c, row++, "Titulo*:", titleField);

        c.gridx = 0;
        c.gridy = row;
        form.add(new JLabel("Descricao:"), c);
        c.gridx = 1;
        c.gridy = row++;
        form.add(new JScrollPane(descriptionArea), c);

        addRow(form, c, row++, "Categoria:", categoryCombo);
        addRow(form, c, row++, "Prioridade:", priorityCombo);
        addRow(form, c, row++, "Status:", statusCombo);

        dueDateField.setToolTipText("Formato: dd/MM/yyyy (opcional)");
        addRow(form, c, row++, "Vencimento (dd/MM/yyyy):", dueDateField);

        JButton saveButton = new JButton("Salvar");
        JButton cancelButton = new JButton("Cancelar");
        saveButton.addActionListener(e -> onSave());
        cancelButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancelButton);
        buttons.add(saveButton);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveButton);
    }

    private void addRow(JPanel form, GridBagConstraints c, int row, String label, Component field) {
        c.gridx = 0;
        c.gridy = row;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        c.gridy = row;
        form.add(field, c);
    }

    private void populateFrom(Task task) {
        titleField.setText(task.getTitle());
        descriptionArea.setText(task.getDescription());
        categoryCombo.setSelectedItem(task.getCategory());
        priorityCombo.setSelectedItem(task.getPriority());
        statusCombo.setSelectedItem(task.getStatus());
        dueDateField.setText(DateUtil.format(task.getDueDate()));
    }

    private void onSave() {
        if (titleField.getText() == null || titleField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "O titulo e obrigatorio.", "Campo invalido",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            DateUtil.parse(dueDateField.getText());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Data invalida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String getTitleValue() {
        return titleField.getText().trim();
    }

    public String getDescriptionValue() {
        return descriptionArea.getText();
    }

    public String getCategoryValue() {
        Object selected = categoryCombo.getEditor().getItem();
        return selected == null ? "" : selected.toString().trim();
    }

    public Priority getPriorityValue() {
        return (Priority) priorityCombo.getSelectedItem();
    }

    public TaskStatus getStatusValue() {
        return (TaskStatus) statusCombo.getSelectedItem();
    }

    public LocalDate getDueDateValue() {
        return DateUtil.parse(dueDateField.getText());
    }
}
