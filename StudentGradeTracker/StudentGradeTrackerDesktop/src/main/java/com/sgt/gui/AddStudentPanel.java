package com.sgt.gui;

import com.sgt.dao.StudentDAO;
import com.sgt.model.Student;
import com.sgt.util.GradeUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.sql.SQLException;

/**
 * AddStudentPanel.java
 * Student Registration form: name, register number, department,
 * and 5 subject marks. Shows a live preview of Total/Average/
 * Highest/Lowest/Percentage/Grade as the user types, then
 * recalculates and saves through StudentDAO on Save.
 */
public class AddStudentPanel extends JPanel {

    private static final String[] DEPARTMENTS = {
            "Computer Science", "Electronics", "Mechanical", "Civil", "Electrical", "Information Technology"
    };

    private final StudentDAO studentDAO = new StudentDAO();
    private final Runnable onSaved;

    private JTextField nameField, registerNoField;
    private JComboBox<String> departmentBox;
    private JTextField[] subjectFields = new JTextField[5];
    private JLabel totalValue, averageValue, highestValue, lowestValue, percentageValue, gradeValue;
    private JLabel statusLabel;

    public AddStudentPanel(Runnable onSaved) {
        this.onSaved = onSaved;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Add Student");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(24, 0));
        content.setBorder(new EmptyBorder(20, 0, 0, 0));
        content.add(buildForm(), BorderLayout.CENTER);
        content.add(buildPreview(), BorderLayout.EAST);

        add(content, BorderLayout.CENTER);
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        nameField = new JTextField(20);
        registerNoField = new JTextField(20);
        departmentBox = new JComboBox<>(DEPARTMENTS);

        addRow(form, gbc, "Student Name", nameField);
        addRow(form, gbc, "Register Number", registerNoField);
        addRow(form, gbc, "Department", departmentBox);

        JLabel subjHeading = new JLabel("Subject Marks (0 - 100)");
        subjHeading.setFont(subjHeading.getFont().deriveFont(Font.BOLD, 13f));
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        form.add(subjHeading, gbc);
        gbc.gridy++;
        gbc.gridwidth = 1;

        DocumentListener previewListener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updatePreview(); }
            public void removeUpdate(DocumentEvent e) { updatePreview(); }
            public void changedUpdate(DocumentEvent e) { updatePreview(); }
        };

        for (int i = 0; i < 5; i++) {
            subjectFields[i] = new JTextField(20);
            subjectFields[i].getDocument().addDocumentListener(previewListener);
            addRow(form, gbc, "Subject " + (i + 1), subjectFields[i]);
        }

        JButton saveBtn = new JButton("Save Student");
        saveBtn.setFont(saveBtn.getFont().deriveFont(Font.BOLD, 13f));
        saveBtn.addActionListener(e -> saveStudent());

        JButton clearBtn = new JButton("Clear Form");
        clearBtn.addActionListener(e -> clearForm());

        statusLabel = new JLabel(" ");

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonRow.add(saveBtn);
        buttonRow.add(clearBtn);

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        form.add(buttonRow, gbc);
        gbc.gridy++;
        form.add(statusLabel, gbc);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(form, BorderLayout.NORTH);
        return wrapper;
    }

    private void addRow(JPanel form, GridBagConstraints gbc, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.weightx = 0;
        form.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(field, gbc);
        gbc.gridy++;
    }

    private JPanel buildPreview() {
        JPanel preview = new JPanel();
        preview.setLayout(new BoxLayout(preview, BoxLayout.Y_AXIS));
        preview.setBorder(BorderFactory.createTitledBorder("Live Preview"));
        preview.setPreferredSize(new Dimension(240, 0));

        totalValue = previewRow(preview, "Total");
        averageValue = previewRow(preview, "Average");
        highestValue = previewRow(preview, "Highest");
        lowestValue = previewRow(preview, "Lowest");
        percentageValue = previewRow(preview, "Percentage");
        gradeValue = previewRow(preview, "Grade");

        return preview;
    }

    private JLabel previewRow(JPanel container, String label) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBorder(new EmptyBorder(6, 8, 6, 8));
        JLabel captionLabel = new JLabel(label);
        JLabel valueLabel = new JLabel("0.00");
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD));
        row.add(captionLabel, BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);
        container.add(row);
        return valueLabel;
    }

    private void updatePreview() {
        double[] marks = new double[5];
        for (int i = 0; i < 5; i++) {
            marks[i] = parseOrZero(subjectFields[i].getText());
        }
        double total = 0, highest = marks[0], lowest = marks[0];
        for (double m : marks) {
            total += m;
            if (m > highest) highest = m;
            if (m < lowest) lowest = m;
        }
        double average = total / 5.0;
        double percentage = (total / 500.0) * 100.0;

        totalValue.setText(String.format("%.2f", total));
        averageValue.setText(String.format("%.2f", average));
        highestValue.setText(String.format("%.2f", highest));
        lowestValue.setText(String.format("%.2f", lowest));
        percentageValue.setText(String.format("%.2f%%", percentage));
        gradeValue.setText(GradeUtil.gradeFor(average));
    }

    private double parseOrZero(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private void saveStudent() {
        String name = nameField.getText().trim();
        String registerNo = registerNoField.getText().trim();
        String department = (String) departmentBox.getSelectedItem();

        if (name.isEmpty() || registerNo.isEmpty()) {
            showError("Student name and register number are required.");
            return;
        }

        double[] marks = new double[5];
        for (int i = 0; i < 5; i++) {
            try {
                marks[i] = Double.parseDouble(subjectFields[i].getText().trim());
                if (marks[i] < 0 || marks[i] > 100) {
                    showError("Subject " + (i + 1) + " must be between 0 and 100.");
                    return;
                }
            } catch (NumberFormatException e) {
                showError("Subject " + (i + 1) + " must be a valid number.");
                return;
            }
        }

        Student s = new Student(name, registerNo, department, marks[0], marks[1], marks[2], marks[3], marks[4]);

        try {
            studentDAO.addStudent(s);
            statusLabel.setForeground(new Color(20, 130, 60));
            statusLabel.setText("Student saved successfully.");
            clearForm();
            if (onSaved != null) onSaved.run();
        } catch (SQLException e) {
            String msg = e.getMessage() != null && e.getMessage().contains("Duplicate")
                    ? "That register number already exists."
                    : e.getMessage();
            showError("Could not save student: " + msg);
        }
    }

    private void showError(String msg) {
        statusLabel.setForeground(new Color(180, 40, 40));
        statusLabel.setText(msg);
    }

    private void clearForm() {
        nameField.setText("");
        registerNoField.setText("");
        departmentBox.setSelectedIndex(0);
        for (JTextField f : subjectFields) f.setText("");
        updatePreview();
    }
}
