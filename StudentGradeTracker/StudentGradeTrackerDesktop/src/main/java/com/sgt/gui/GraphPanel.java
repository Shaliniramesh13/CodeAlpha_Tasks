package com.sgt.gui;

import com.sgt.dao.StudentDAO;
import com.sgt.model.Student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * GraphPanel.java
 * Renders the "Graph Analytics" charts (average/highest/lowest per
 * student, grade distribution, department-wise average) using plain
 * Java2D drawing - no Chart.js / browser / extra library required.
 */
public class GraphPanel extends JPanel {

    private final StudentDAO studentDAO = new StudentDAO();

    private final BarChartPanel marksBarChart = new BarChartPanel("Average / Highest / Lowest per Student");
    private final PieChartPanel gradePieChart = new PieChartPanel("Grade Distribution");
    private final BarChartPanel deptBarChart = new BarChartPanel("Department Wise Average");
    private final JLabel statusLabel = new JLabel(" ");

    public GraphPanel() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Graph Analytics");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 16));
        grid.setBorder(new EmptyBorder(16, 0, 0, 0));
        grid.add(wrapTitled("Marks Overview", marksBarChart));
        grid.add(wrapTitled("Grade Distribution", gradePieChart));
        grid.add(wrapTitled("Department Wise Average", deptBarChart));
        grid.add(statusPanel());

        add(grid, BorderLayout.CENTER);
    }

    private JPanel statusPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder("Notes"));
        JTextArea notes = new JTextArea(
                "These charts are drawn live from the students table using plain " +
                "Java2D graphics - refresh automatically whenever you add, edit, " +
                "or delete a student.\n\nSwitch tabs and come back to this one to " +
                "force a refresh at any time."
        );
        notes.setLineWrap(true);
        notes.setWrapStyleWord(true);
        notes.setEditable(false);
        notes.setOpaque(false);
        notes.setBorder(new EmptyBorder(8, 8, 8, 8));
        p.add(notes, BorderLayout.NORTH);
        p.add(statusLabel, BorderLayout.SOUTH);
        return p;
    }

    private JPanel wrapTitled(String title, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    public void refresh() {
        statusLabel.setText(" ");
        try {
            List<Student> students = studentDAO.getAllStudents();

            String[] names = students.stream().map(Student::getName).toArray(String[]::new);
            double[] averages = students.stream().mapToDouble(Student::getAverage).toArray();
            double[] highest = students.stream().mapToDouble(Student::getHighest).toArray();
            double[] lowest = students.stream().mapToDouble(Student::getLowest).toArray();

            marksBarChart.setSeries(names, new String[]{"Average", "Highest", "Lowest"},
                    new double[][]{averages, highest, lowest},
                    new Color[]{new Color(99, 102, 241), new Color(34, 197, 94), new Color(239, 68, 68)});

            Map<String, Integer> gradeDist = studentDAO.getGradeDistribution();
            gradePieChart.setData(gradeDist);

            Map<String, Double> deptAvg = studentDAO.getDepartmentWiseAverage();
            String[] depts = deptAvg.keySet().toArray(new String[0]);
            double[] deptValues = deptAvg.values().stream().mapToDouble(Double::doubleValue).toArray();
            deptBarChart.setSeries(depts, new String[]{"Average"}, new double[][]{deptValues},
                    new Color[]{new Color(6, 182, 212)});

        } catch (SQLException e) {
            statusLabel.setForeground(new Color(180, 40, 40));
            statusLabel.setText("Could not load graph data: " + e.getMessage());
        }
        repaint();
    }

    // ==================================================================
    // Simple reusable grouped bar chart drawn with Java2D
    // ==================================================================
    private static class BarChartPanel extends JPanel {
        private String[] labels = new String[0];
        private String[] seriesNames = new String[0];
        private double[][] seriesValues = new double[0][];
        private Color[] colors = new Color[0];

        BarChartPanel(String title) {
            setBackground(Color.WHITE);
        }

        void setSeries(String[] labels, String[] seriesNames, double[][] seriesValues, Color[] colors) {
            this.labels = labels;
            this.seriesNames = seriesNames;
            this.seriesValues = seriesValues;
            this.colors = colors;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth(), height = getHeight();
            int marginLeft = 45, marginBottom = 60, marginTop = 20, marginRight = 20;
            int chartW = width - marginLeft - marginRight;
            int chartH = height - marginTop - marginBottom;

            if (labels.length == 0 || seriesValues.length == 0) {
                g2.setColor(Color.GRAY);
                g2.drawString("No data yet - add a student to see this chart.", 20, height / 2);
                return;
            }

            double max = 100;
            for (double[] series : seriesValues) {
                for (double v : series) max = Math.max(max, v);
            }
            max = Math.ceil(max / 10.0) * 10.0;

            // axes
            g2.setColor(new Color(220, 220, 220));
            for (int i = 0; i <= 5; i++) {
                int y = marginTop + chartH - (int) (chartH * (i / 5.0));
                g2.drawLine(marginLeft, y, width - marginRight, y);
                g2.setColor(Color.GRAY);
                g2.drawString(String.valueOf(Math.round(max * i / 5.0)), 8, y + 4);
                g2.setColor(new Color(230, 230, 230));
            }
            g2.setColor(Color.DARK_GRAY);
            g2.drawLine(marginLeft, marginTop, marginLeft, marginTop + chartH);
            g2.drawLine(marginLeft, marginTop + chartH, width - marginRight, marginTop + chartH);

            int groupCount = labels.length;
            int seriesCount = seriesValues.length;
            double groupWidth = (double) chartW / groupCount;
            double barWidth = groupWidth / (seriesCount + 1);

            for (int gi = 0; gi < groupCount; gi++) {
                int groupX = marginLeft + (int) (gi * groupWidth);
                for (int si = 0; si < seriesCount; si++) {
                    double value = si < seriesValues[si].length && gi < seriesValues[si].length ? seriesValues[si][gi] : 0;
                    int barH = (int) (chartH * (value / max));
                    int barX = (int) (groupX + (si + 0.5) * barWidth);
                    int barY = marginTop + chartH - barH;
                    g2.setColor(colors[si % colors.length]);
                    g2.fillRoundRect(barX, barY, (int) barWidth - 2, barH, 4, 4);
                }
                // rotated label
                String label = labels[gi].length() > 8 ? labels[gi].substring(0, 8) + "." : labels[gi];
                Graphics2D gRot = (Graphics2D) g2.create();
                gRot.translate(groupX + groupWidth / 2.0, marginTop + chartH + 12);
                gRot.rotate(Math.toRadians(35));
                gRot.setColor(Color.DARK_GRAY);
                gRot.drawString(label, 0, 0);
                gRot.dispose();
            }

            // legend
            int lx = marginLeft;
            int ly = 4;
            for (int si = 0; si < seriesNames.length; si++) {
                g2.setColor(colors[si % colors.length]);
                g2.fillRect(lx, ly, 10, 10);
                g2.setColor(Color.DARK_GRAY);
                g2.drawString(seriesNames[si], lx + 14, ly + 10);
                lx += 14 + g2.getFontMetrics().stringWidth(seriesNames[si]) + 16;
            }
        }
    }

    // ==================================================================
    // Simple pie chart drawn with Java2D
    // ==================================================================
    private static class PieChartPanel extends JPanel {
        private Map<String, Integer> data = Map.of();
        private static final Color[] PALETTE = {
                new Color(99, 102, 241), new Color(6, 182, 212), new Color(245, 158, 11),
                new Color(34, 197, 94), new Color(236, 72, 153), new Color(139, 92, 246)
        };

        PieChartPanel(String title) {
            setBackground(Color.WHITE);
        }

        void setData(Map<String, Integer> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int total = data.values().stream().mapToInt(Integer::intValue).sum();
            int size = Math.min(getWidth() - 140, getHeight() - 20);
            if (size < 20) size = 20;
            int x = 20, y = (getHeight() - size) / 2;

            if (total == 0) {
                g2.setColor(Color.GRAY);
                g2.drawString("No data yet - add a student to see this chart.", 20, getHeight() / 2);
                return;
            }

            double startAngle = 90;
            int colorIdx = 0;
            int legendY = 20;
            for (Map.Entry<String, Integer> entry : data.entrySet()) {
                if (entry.getValue() == 0) { colorIdx++; continue; }
                double angle = 360.0 * entry.getValue() / total;
                g2.setColor(PALETTE[colorIdx % PALETTE.length]);
                g2.fillArc(x, y, size, size, (int) Math.round(startAngle), -(int) Math.round(angle));
                startAngle -= angle;

                int legendX = x + size + 20;
                g2.fillRect(legendX, legendY, 12, 12);
                g2.setColor(Color.DARK_GRAY);
                g2.drawString(entry.getKey() + " (" + entry.getValue() + ")", legendX + 18, legendY + 11);
                legendY += 22;
                colorIdx++;
            }
        }
    }
}
