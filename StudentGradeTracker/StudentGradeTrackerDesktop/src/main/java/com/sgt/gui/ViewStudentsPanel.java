package com.sgt.gui;

import com.sgt.dao.StudentDAO;
import com.sgt.model.Student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * ViewStudentsPanel.java
 * Lists every student in a JTable. Provides:
 *  - live search (name / register no / department)
 *  - department filter dropdown
 *  - Edit Selected / Delete Selected buttons
 * Sorting/pagination-style browsing is handled by JTable's own
 * built-in column sorting (click a header) and scroll pane.
 */
public class ViewStudentsPanel extends JPanel {

    private static final String[] COLUMNS = {
            "ID", "Name", "Register No", "Department", "Total", "Average", "Highest", "Lowest", "Percentage", "Grade"
    };

    private final StudentDAO studentDAO = new StudentDAO();
    private final Runnable onChanged;

    private DefaultTableModel tableModel;
    private JTable table;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private JComboBox<String> deptFilter;
    private JLabel statusLabel;

    public ViewStudentsPanel(Runnable onChanged) {
        this.onChanged = onChanged;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("View Students");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        add(title, BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
    }

    private JPanel buildCenter() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setBorder(new EmptyBorder(16, 0, 0, 0));

        wrapper.add(buildToolbar(), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setAutoCreateRowSorter(false);
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        wrapper.add(new JScrollPane(table), BorderLayout.CENTER);
        wrapper.add(buildActionBar(), BorderLayout.SOUTH);

        return wrapper;
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));

        searchField = new JTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Search by name, register no, or department...");
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
        });

        deptFilter = new JComboBox<>(new String[]{
                "All Departments", "Computer Science", "Electronics", "Mechanical", "Civil", "Electrical", "Information Technology"
        });
        deptFilter.addActionListener(e -> applyFilter());

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.add(deptFilter);
        right.add(refreshBtn);

        toolbar.add(searchField, BorderLayout.CENTER);
        toolbar.add(right, BorderLayout.EAST);
        return toolbar;
    }

    private JPanel buildActionBar() {
        JPanel bar = new JPanel(new BorderLayout());

        JButton editBtn = new JButton("Edit Selected");
        editBtn.addActionListener(e -> editSelected());

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.addActionListener(e -> deleteSelected());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        left.add(editBtn);
        left.add(deleteBtn);

        statusLabel = new JLabel(" ");
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        right.add(statusLabel);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private void applyFilter() {
        String text = searchField.getText().trim();
        String dept = (String) deptFilter.getSelectedItem();

        RowFilter<DefaultTableModel, Integer> textFilter = text.isEmpty()
                ? null
                : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text));

        RowFilter<DefaultTableModel, Integer> deptRowFilter = (dept == null || dept.equals("All Departments"))
                ? null
                : RowFilter.regexFilter("(?i)^" + java.util.regex.Pattern.quote(dept) + "$", 3);

        if (textFilter == null && deptRowFilter == null) {
            sorter.setRowFilter(null);
        } else if (textFilter == null) {
            sorter.setRowFilter(deptRowFilter);
        } else if (deptRowFilter == null) {
            sorter.setRowFilter(textFilter);
        } else {
            sorter.setRowFilter(RowFilter.andFilter(List.of(textFilter, deptRowFilter)));
        }
    }

    /** Called by DashboardPanel when the user jumps here from a search box or a clickable stat. */
    public void focusSearch(String query) {
        deptFilter.setSelectedItem("All Departments");
        searchField.setText(query == null ? "" : query);
        searchField.requestFocusInWindow();
        applyFilter();
    }

    public void refresh() {
        tableModel.setRowCount(0);
        try {
            List<Student> students = studentDAO.getAllStudents();
            for (Student s : students) {
                tableModel.addRow(new Object[]{
                        s.getId(), s.getName(), s.getRegisterNo(), s.getDepartment(),
                        s.getTotal(), s.getAverage(), s.getHighest(), s.getLowest(),
                        s.getPercentage(), s.getGrade()
                });
            }
            statusLabel.setText(students.size() + " student(s)");
        } catch (SQLException e) {
            statusLabel.setForeground(new Color(180, 40, 40));
            statusLabel.setText("Could not load students: " + e.getMessage());
        }
        applyFilter();
    }

    private int selectedStudentId() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return -1;
        int modelRow = table.convertRowIndexToModel(viewRow);
        return (int) tableModel.getValueAt(modelRow, 0);
    }

    private void editSelected() {
        int id = selectedStudentId();
        if (id < 0) {
            JOptionPane.showMessageDialog(this, "Select a student row first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Student s = studentDAO.getStudentById(id);
            if (s == null) {
                JOptionPane.showMessageDialog(this, "That student no longer exists.", "Not Found", JOptionPane.WARNING_MESSAGE);
                refresh();
                return;
            }
            EditStudentDialog dialog = new EditStudentDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), s);
            dialog.setVisible(true);
            if (dialog.wasSaved()) {
                refresh();
                if (onChanged != null) onChanged.run();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading student: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        int id = selectedStudentId();
        if (id < 0) {
            JOptionPane.showMessageDialog(this, "Select a student row first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this student? This cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            studentDAO.deleteStudent(id);
            refresh();
            if (onChanged != null) onChanged.run();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting student: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
