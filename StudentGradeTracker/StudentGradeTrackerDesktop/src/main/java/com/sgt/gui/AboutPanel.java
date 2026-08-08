package com.sgt.gui;

import javax.swing.*;
import java.awt.*;

public class AboutPanel extends JPanel {

    public AboutPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(area.getFont().deriveFont(14f));
        area.setOpaque(false);
        area.setText(
                "Student Grade Tracker (Desktop Edition)\n\n" +
                "A standalone Java desktop application for registering students, " +
                "recording marks across 5 subjects, and automatically computing " +
                "Total, Average, Highest, Lowest, Percentage and Grade for each student. " +
                "All data is stored in MySQL via JDBC.\n\n" +
                "Technology Stack:\n" +
                " - Frontend / UI: Java Swing (FlatLaf modern theme)\n" +
                " - Backend logic: plain Java (DAO pattern)\n" +
                " - Database: MySQL, accessed via JDBC\n" +
                " - No application server, servlets, or browser required\n\n" +
                "Grading Scale (based on average):\n" +
                "  90 - 100  ->  A+\n" +
                "  80 - 89   ->  A\n" +
                "  70 - 79   ->  B\n" +
                "  60 - 69   ->  C\n" +
                "  50 - 59   ->  D\n" +
                "  Below 50  ->  Fail\n"
        );

        JLabel title = new JLabel("About This Application");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.WEST);
        top.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(area), BorderLayout.CENTER);
    }
}
