package com.spcmute.todoapp.ui;

import com.spcmute.todoapp.service.TaskStats;

import javax.swing.*;
import java.awt.*;

public class StatsPanel extends JPanel {

    private final JLabel totalLabel = new JLabel();
    private final JLabel pendingLabel = new JLabel();
    private final JLabel inProgressLabel = new JLabel();
    private final JLabel doneLabel = new JLabel();
    private final JLabel overdueLabel = new JLabel();

    public StatsPanel() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 20, 5));
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        add(totalLabel);
        add(pendingLabel);
        add(inProgressLabel);
        add(doneLabel);
        add(overdueLabel);

        update(new TaskStats(0, 0, 0, 0, 0));
    }

    public void update(TaskStats stats) {
        totalLabel.setText("Total: " + stats.getTotal());
        pendingLabel.setText("Pendentes: " + stats.getPending());
        inProgressLabel.setText("Em andamento: " + stats.getInProgress());
        doneLabel.setText("Concluidas: " + stats.getDone());
        overdueLabel.setText("Atrasadas: " + stats.getOverdue());
        overdueLabel.setForeground(stats.getOverdue() > 0 ? Color.RED.darker() : Color.BLACK);
    }
}
