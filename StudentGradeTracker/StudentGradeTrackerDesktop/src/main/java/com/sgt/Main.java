package com.sgt;

import com.formdev.flatlaf.FlatLightLaf;
import com.sgt.gui.LoginDialog;
import com.sgt.gui.MainFrame;

import javax.swing.*;

/**
 * Main.java
 * Entry point for the Student Grade Tracker desktop application.
 * This is a plain Java Swing program - no application server,
 * servlet container, or browser required. Just run this class
 * (or the built jar) directly.
 */
public class Main {

    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 8);

        SwingUtilities.invokeLater(() -> {
            LoginDialog login = new LoginDialog(null);
            login.setVisible(true);

            if (login.isLoginSuccessful()) {
                MainFrame frame = new MainFrame(login.getLoggedInUser());
                frame.setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}
