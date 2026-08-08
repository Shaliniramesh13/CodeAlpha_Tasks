package com.sgt.gui;

import com.sgt.dao.StudentDAO;
import com.sgt.model.Student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

/**
 * EditStudentDialog.java
 * Modal dialog for updating an existing student's details/marks.
 */
public class EditStudentDialog extends JDialog {

    private static final String[] DEPARTMENTS = {
            "Computer Science", "Electronics", "Mechanical", "Civil", "Electrical", "Information Technology"
    };

    private final StudentDAO studentDAO = new StudentDAO();
    private final Student student;
    private boolean saved = false;

    private JTextField nameField, registerNoField;
    private JComboBox<String> departmentBox;
    private JTextField[] subjectFields = new JTextField[5];
    private JLabel statusLabel;

    public EditStudentDialog(Frame owner, Student student) {
        super(owner, "Update Student", true);
        this.student = student;
        buildUI();
    }

    private void buildUI() {
        setSize(420, 500);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(new EmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        nameField = new JTextField(student.getName());
        registerNoField = new JTextField(student.getRegisterNo());
        departmentBox = new JComboBox<>(DEPARTMENTS);
        departmentBox.setSelectedItem(student.getDepartment());

        addRow(content, gbc, "Student Name", nameField);
        addRow(content, gbc, "Register Number", registerNoField);
        addRow(content, gbc, "Department", departmentBox);

        double[] marks = student.getSubjectsArray();
        for (int i = 0; i < 5; i++) {
            subjectFields[i] = new JTextField(String.valueOf(marks[i]));
            addRow(content, gbc, "Subject " + (i + 1), subjectFields[i]);
        }

        statusLabel = new JLabel(" ");
        statusLabel.setForeground(new Color(180, 40, 40));

        JButton saveBtn = new JButton("Update");
        saveBtn.addActionListener(e -> save());
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancelBtn);
        buttons.add(saveBtn);

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        content.add(statusLabel, gbc);
        gbc.gridy++;
        content.add(buttons, gbc);

        setContentPane(content);
    }

    private void addRow(JPanel form, GridBagConstraints gbc, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.gridwidth = 1;
        form.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(field, gbc);
        gbc.gridy++;
    }

    private void save() {
        String name = nameField.getText().trim();
        String registerNo = registerNoField.getText().trim();
        String department = (String) departmentBox.getSelectedItem();

        if (name.isEmpty() || registerNo.isEmpty()) {
            statusLabel.setText("Name and register number are required.");
            return;
        }

        double[] marks = new double[5];
        for (int i = 0; i < 5; i++) {
            try {
                marks[i] = Double.parseDouble(subjectFields[i].getText().trim());
                if (marks[i] < 0 || marks[i] > 100) {
                    statusLabel.setText("Subject " + (i + 1) + " must be between 0 and 100.");
                    return;
                }
            } catch (NumberFormatException e) {
                statusLabel.setText("Subject " + (i + 1) + " must be a valid number.");
                return;
            }
        }

        student.setName(name);
        student.setRegisterNo(registerNo);
        student.setDepartment(department);
        student.setSubject1(marks[0]);
        student.setSubject2(marks[1]);
        student.setSubject3(marks[2]);
        student.setSubject4(marks[3]);
        student.setSubject5(marks[4]);

        try {
            studentDAO.updateStudent(student);
            saved = true;
            dispose();
        } catch (SQLException e) {
            statusLabel.setText("Could not update: " + e.getMessage());
        }
    }

    public boolean wasSaved() {
        return saved;
    }
}
