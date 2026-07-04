package com.spcmute.todoapp;

import com.spcmute.todoapp.ui.MainFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Mantem o look and feel padrao caso o do sistema nao esteja disponivel.
        }

        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
