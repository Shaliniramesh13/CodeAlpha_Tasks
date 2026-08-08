package com.sgt.gui;

import com.sgt.dao.StudentDAO;
import com.sgt.model.Student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * ReportPanel.java
 * Full summary report + Top 10 students + Failed students, with
 * "Export to CSV" (openable directly in Excel) and native "Print"
 * (uses JTable's built-in print() which opens the OS print dialog -
 * from there the user can choose "Save as PDF" as the printer,
 * covering the original "Export to PDF" requirement with zero
 * extra dependencies).
 */
public class ReportPanel extends JPanel {

    private final StudentDAO studentDAO = new StudentDAO();

    private DefaultTableModel fullModel;
    private DefaultTableModel top10Model;
    private DefaultTableModel failedModel;
    private JTable fullTable;
    private JLabel statusLabel;
    private JLabel statsLabel;

    public ReportPanel() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Summary Report");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        add(title, BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
    }

    private JPanel buildCenter() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setBorder(new EmptyBorder(16, 0, 0, 0));

        statsLabel = new JLabel(" ");
        statsLabel.setFont(statsLabel.getFont().deriveFont(Font.BOLD, 13f));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.add(statsLabel, BorderLayout.WEST);

        JButton exportBtn = new JButton("Export to CSV / Excel");
        exportBtn.addActionListener(e -> exportCsv());
        JButton printBtn = new JButton("Print Report");
        printBtn.addActionListener(e -> printReport());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.add(exportBtn);
        actions.add(printBtn);
        toolbar.add(actions, BorderLayout.EAST);

        String[] fullCols = {"ID", "Name", "Register No", "Department", "Total", "Average", "Highest", "Lowest", "Grade"};
        fullModel = new DefaultTableModel(fullCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        fullTable = new JTable(fullModel);
        fullTable.setRowHeight(24);
        fullTable.setAutoCreateRowSorter(true);

        String[] top10Cols = {"#", "Name", "Average", "Grade"};
        top10Model = new DefaultTableModel(top10Cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable top10Table = new JTable(top10Model);
        top10Table.setRowHeight(22);

        String[] failedCols = {"Name", "Register No", "Average"};
        failedModel = new DefaultTableModel(failedCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable failedTable = new JTable(failedModel);
        failedTable.setRowHeight(22);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 16, 0));
        bottom.setPreferredSize(new Dimension(0, 220));
        bottom.add(titledScroll("Top 10 Students", top10Table));
        bottom.add(titledScroll("Failed Students", failedTable));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(fullTable), bottom);
        split.setResizeWeight(0.65);
        split.setDividerLocation(360);

        statusLabel = new JLabel(" ");
        statusLabel.setBorder(new EmptyBorder(6, 0, 0, 0));

        wrapper.add(toolbar, BorderLayout.NORTH);
        wrapper.add(split, BorderLayout.CENTER);
        wrapper.add(statusLabel, BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel titledScroll(String title, JTable table) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    public void refresh() {
        fullModel.setRowCount(0);
        top10Model.setRowCount(0);
        failedModel.setRowCount(0);
        statusLabel.setText(" ");

        try {
            List<Student> all = studentDAO.getAllStudents();
            for (Student s : all) {
                fullModel.addRow(new Object[]{
                        s.getId(), s.getName(), s.getRegisterNo(), s.getDepartment(),
                        s.getTotal(), s.getAverage(), s.getHighest(), s.getLowest(), s.getGrade()
                });
            }

            List<Student> top10 = studentDAO.getTop10Students();
            int rank = 1;
            for (Student s : top10) {
                top10Model.addRow(new Object[]{rank++, s.getName(), s.getAverage(), s.getGrade()});
            }

            List<Student> failed = studentDAO.getFailedStudents();
            for (Student s : failed) {
                failedModel.addRow(new Object[]{s.getName(), s.getRegisterNo(), s.getAverage()});
            }

            Map<String, Object> stats = studentDAO.getDashboardStats();
            statsLabel.setText("Total: " + stats.get("totalStudents") +
                    "   |   Pass %: " + stats.get("overallPassPercent") +
                    "   |   Top Performer: " + stats.get("topPerformer"));
        } catch (SQLException e) {
            statusLabel.setForeground(new Color(180, 40, 40));
            statusLabel.setText("Could not load report: " + e.getMessage());
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("student_report.csv"));
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        try (PrintWriter out = new PrintWriter(new FileWriter(chooser.getSelectedFile()))) {
            out.println("ID,Name,Register No,Department,Total,Average,Highest,Lowest,Grade");
            for (int i = 0; i < fullModel.getRowCount(); i++) {
                StringBuilder line = new StringBuilder();
                for (int c = 0; c < fullModel.getColumnCount(); c++) {
                    if (c > 0) line.append(",");
                    line.append(csvEscape(String.valueOf(fullModel.getValueAt(i, c))));
                }
                out.println(line);
            }
            statusLabel.setForeground(new Color(20, 130, 60));
            statusLabel.setText("Exported to " + chooser.getSelectedFile().getAbsolutePath());
        } catch (IOException e) {
            statusLabel.setForeground(new Color(180, 40, 40));
            statusLabel.setText("Export failed: " + e.getMessage());
        }
    }

    private String csvEscape(String value) {
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private void printReport() {
        try {
            fullTable.print(JTable.PrintMode.FIT_WIDTH);
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, "Printing failed: " + e.getMessage(),
                    "Print Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
