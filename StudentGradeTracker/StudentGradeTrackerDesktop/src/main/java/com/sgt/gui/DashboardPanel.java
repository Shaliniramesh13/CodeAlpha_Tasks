package com.sgt.gui;

import com.sgt.dao.StudentDAO;
import com.sgt.model.Student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DashboardPanel.java
 * An actionable command-center, not just a wall of numbers:
 *  - KPI chips you can click to jump straight to the relevant tab
 *  - a "Needs Attention" list of at-risk students with an inline
 *    "Open" button that edits them right away
 *  - a live Pass/Fail donut and a Top Performers leaderboard
 *  - a quick "jump to a student" search box and quick-action buttons
 * Everything reacts to the same live StudentDAO data the rest of the
 * app uses, and pushes navigation back up through DashboardCallbacks.
 */
public class DashboardPanel extends JPanel {

    private static final Color INDIGO = new Color(99, 102, 241);
    private static final Color CYAN = new Color(6, 182, 212);
    private static final Color GREEN = new Color(34, 197, 94);
    private static final Color AMBER = new Color(245, 158, 11);
    private static final Color RED = new Color(239, 68, 68);
    private static final Color SLATE = new Color(100, 116, 139);
    private static final Color BORDER = new Color(226, 232, 240);

    private final StudentDAO studentDAO = new StudentDAO();
    private DashboardCallbacks callbacks;

    private final JLabel subtitleLabel = new JLabel(" ");
    private final JLabel statusLabel = new JLabel(" ");
    private final JTextField jumpSearchField = new JTextField();

    private final JPanel kpiStrip = new JPanel(new GridLayout(1, 4, 14, 0));
    private final StatChip totalChip = new StatChip("Total Students", INDIGO);
    private final StatChip avgChip = new StatChip("Class Average", CYAN);
    private final StatChip passChip = new StatChip("Pass Rate", GREEN);
    private final StatChip riskChip = new StatChip("Needs Attention", RED);

    private JPanel attentionCard;
    private final JPanel attentionListPanel = new JPanel();
    private final JPanel leaderboardPanel = new JPanel();
    private final PassFailDonut donut = new PassFailDonut();
    private final JLabel passLegendLabel = new JLabel("Pass: 0");
    private final JLabel failLegendLabel = new JLabel("Fail: 0");

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 16));
        setBorder(new EmptyBorder(24, 24, 24, 24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildQuickActionsBar(), BorderLayout.SOUTH);
    }

    /** Wired in by MainFrame once every tab exists, so clicks here can actually navigate. */
    public void setCallbacks(DashboardCallbacks callbacks) {
        this.callbacks = callbacks;
    }

    // ------------------------------------------------------------------
    // Layout construction
    // ------------------------------------------------------------------
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Dashboard");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitleLabel.setFont(subtitleLabel.getFont().deriveFont(13f));
        subtitleLabel.setForeground(SLATE);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(subtitleLabel);

        jumpSearchField.putClientProperty("JTextField.placeholderText", "Jump to a student by name / register no...");
        jumpSearchField.setPreferredSize(new Dimension(260, 32));
        jumpSearchField.addActionListener(e -> {
            String q = jumpSearchField.getText().trim();
            if (callbacks != null) callbacks.openViewStudents(q);
        });

        JButton addBtn = primaryButton("+ Add Student");
        addBtn.addActionListener(e -> { if (callbacks != null) callbacks.openAddStudent(); });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        right.add(jumpSearchField);
        right.add(addBtn);

        header.add(titleBlock, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JScrollPane buildBody() {
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.add(buildKpiStrip(), BorderLayout.NORTH);
        content.add(buildContentRow(), BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel buildKpiStrip() {
        totalChip.setOnClick(() -> { if (callbacks != null) callbacks.openViewStudents(""); });
        avgChip.setOnClick(() -> { if (callbacks != null) callbacks.openGraphs(); });
        passChip.setOnClick(() -> { if (callbacks != null) callbacks.openReports(); });
        riskChip.setOnClick(this::scrollToAttention);

        kpiStrip.add(totalChip);
        kpiStrip.add(avgChip);
        kpiStrip.add(passChip);
        kpiStrip.add(riskChip);
        return kpiStrip;
    }

    private JPanel buildContentRow() {
        JPanel row = new JPanel(new BorderLayout(16, 0));

        attentionCard = card("Needs Attention");
        JScrollPane attentionScroll = new JScrollPane(attentionListPanel);
        attentionScroll.setBorder(null);
        attentionScroll.getVerticalScrollBar().setUnitIncrement(14);
        attentionScroll.setPreferredSize(new Dimension(420, 320));
        attentionCard.add(attentionScroll, BorderLayout.CENTER);

        JPanel rightCol = new JPanel();
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));
        rightCol.setPreferredSize(new Dimension(300, 10));

        JPanel donutCard = card("Pass vs Fail");
        JPanel donutWrap = new JPanel(new BorderLayout());
        JPanel donutCenterWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        donutCenterWrap.add(donut);
        donutWrap.add(donutCenterWrap, BorderLayout.CENTER);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        legend.add(legendDot(GREEN, passLegendLabel));
        legend.add(legendDot(RED, failLegendLabel));
        donutWrap.add(legend, BorderLayout.SOUTH);
        donutCard.add(donutWrap, BorderLayout.CENTER);

        JPanel leaderboardCard = card("Top Performers");
        leaderboardCard.add(leaderboardPanel, BorderLayout.CENTER);

        rightCol.add(donutCard);
        rightCol.add(Box.createVerticalStrut(16));
        rightCol.add(leaderboardCard);

        row.add(attentionCard, BorderLayout.CENTER);
        row.add(rightCol, BorderLayout.EAST);
        return row;
    }

    private JPanel buildQuickActionsBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setBorder(new EmptyBorder(4, 0, 0, 0));

        JButton addBtn = secondaryButton("+ Add Student");
        addBtn.addActionListener(e -> { if (callbacks != null) callbacks.openAddStudent(); });

        JButton viewBtn = secondaryButton("View All Students");
        viewBtn.addActionListener(e -> { if (callbacks != null) callbacks.openViewStudents(""); });

        JButton reportBtn = secondaryButton("Open Reports");
        reportBtn.addActionListener(e -> { if (callbacks != null) callbacks.openReports(); });

        JButton graphBtn = secondaryButton("Graph Analytics");
        graphBtn.addActionListener(e -> { if (callbacks != null) callbacks.openGraphs(); });

        bar.add(addBtn);
        bar.add(viewBtn);
        bar.add(reportBtn);
        bar.add(graphBtn);
        bar.add(Box.createHorizontalStrut(20));
        bar.add(statusLabel);
        return bar;
    }

    // ------------------------------------------------------------------
    // Data refresh
    // ------------------------------------------------------------------
    public void refresh() {
        statusLabel.setForeground(SLATE);
        statusLabel.setText(" ");
        attentionListPanel.removeAll();
        leaderboardPanel.removeAll();

        try {
            List<Student> all = studentDAO.getAllStudents();
            int total = all.size();

            double classAverage = all.isEmpty() ? 0
                    : all.stream().mapToDouble(Student::getAverage).average().orElse(0);
            long passCount = all.stream().filter(Student::isPass).count();
            long failCount = total - passCount;
            double passPercent = total == 0 ? 0 : (passCount * 100.0 / total);

            subtitleLabel.setText(total == 0
                    ? "No students yet - add your first student to get started."
                    : total + " student" + (total == 1 ? "" : "s") + " tracked  \u00b7  live data, updates automatically");

            totalChip.setValue(String.valueOf(total));
            totalChip.setSubtitle("click to view all");

            avgChip.setValue(total == 0 ? "-" : String.format("%.1f", classAverage));
            avgChip.setSubtitle("click for charts");

            passChip.setValue(total == 0 ? "-" : String.format("%.0f%%", passPercent));
            passChip.setSubtitle(passCount + " of " + total + " passing");

            List<Student> atRisk = all.stream()
                    .filter(s -> !s.isPass() || "D".equalsIgnoreCase(s.getGrade()))
                    .sorted(Comparator.comparingDouble(Student::getAverage))
                    .collect(Collectors.toList());

            riskChip.setValue(String.valueOf(atRisk.size()));
            riskChip.setSubtitle(atRisk.isEmpty() ? "everyone's on track" : "click to review below");

            if (atRisk.isEmpty()) {
                attentionListPanel.setLayout(new BorderLayout());
                JLabel empty = new JLabel(total == 0 ? "Add a student to get started." : "Nobody is below a C average right now.");
                empty.setForeground(SLATE);
                empty.setHorizontalAlignment(SwingConstants.CENTER);
                attentionListPanel.add(empty, BorderLayout.CENTER);
            } else {
                attentionListPanel.setLayout(new BoxLayout(attentionListPanel, BoxLayout.Y_AXIS));
                for (Student s : atRisk) {
                    JPanel row = buildAttentionRow(s);
                    row.setAlignmentX(Component.LEFT_ALIGNMENT);
                    attentionListPanel.add(row);
                }
            }

            List<Student> top = all.stream()
                    .sorted(Comparator.comparingDouble(Student::getAverage).reversed())
                    .limit(5)
                    .collect(Collectors.toList());

            if (top.isEmpty()) {
                leaderboardPanel.setLayout(new BorderLayout());
                JLabel empty = new JLabel("No students yet.");
                empty.setForeground(SLATE);
                empty.setHorizontalAlignment(SwingConstants.CENTER);
                leaderboardPanel.add(empty, BorderLayout.CENTER);
            } else {
                leaderboardPanel.setLayout(new BoxLayout(leaderboardPanel, BoxLayout.Y_AXIS));
                int rank = 1;
                for (Student s : top) {
                    JPanel row = buildLeaderboardRow(s, rank++);
                    row.setAlignmentX(Component.LEFT_ALIGNMENT);
                    leaderboardPanel.add(row);
                }
            }

            donut.setData((int) passCount, (int) failCount);
            passLegendLabel.setText("Pass: " + passCount);
            failLegendLabel.setText("Fail: " + failCount);

        } catch (SQLException e) {
            statusLabel.setForeground(RED);
            statusLabel.setText("Could not load dashboard: " + e.getMessage());
        }

        attentionListPanel.revalidate();
        attentionListPanel.repaint();
        leaderboardPanel.revalidate();
        leaderboardPanel.repaint();
        revalidate();
        repaint();
    }

    // ------------------------------------------------------------------
    // Row builders
    // ------------------------------------------------------------------
    private JPanel buildAttentionRow(Student s) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(241, 245, 249)),
                new EmptyBorder(8, 4, 8, 4)));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        JLabel nameLbl = new JLabel(s.getName());
        nameLbl.setFont(nameLbl.getFont().deriveFont(Font.BOLD, 13f));
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subLbl = new JLabel(s.getDepartment() + "  \u00b7  " + s.getRegisterNo());
        subLbl.setFont(subLbl.getFont().deriveFont(11f));
        subLbl.setForeground(SLATE);
        subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(nameLbl);
        left.add(subLbl);

        boolean failing = "Fail".equalsIgnoreCase(s.getGrade());
        Color severity = failing ? RED : AMBER;

        JLabel avgLbl = new JLabel(String.format("Avg %.1f", s.getAverage()));
        avgLbl.setFont(avgLbl.getFont().deriveFont(Font.BOLD, 13f));
        avgLbl.setForeground(severity.darker());

        JComponent gradePill = pill(s.getGrade(), severity);

        JButton openBtn = new JButton("Open");
        openBtn.setFocusPainted(false);
        openBtn.addActionListener(e -> openStudentEditor(s));

        JPanel mid = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        mid.setOpaque(false);
        mid.add(avgLbl);
        mid.add(gradePill);
        mid.add(openBtn);

        row.add(left, BorderLayout.WEST);
        row.add(mid, BorderLayout.EAST);
        return row;
    }

    private JPanel buildLeaderboardRow(Student s, int rank) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(241, 245, 249)),
                new EmptyBorder(8, 4, 8, 4)));

        Color rankColor = rank == 1 ? new Color(202, 138, 4)
                : rank == 2 ? new Color(100, 116, 139)
                : rank == 3 ? new Color(180, 83, 9)
                : SLATE;

        JPanel left = new JPanel(new BorderLayout(10, 0));
        left.setOpaque(false);
        left.add(pill("#" + rank, rankColor), BorderLayout.WEST);
        JLabel nameLbl = new JLabel(s.getName());
        nameLbl.setFont(nameLbl.getFont().deriveFont(Font.BOLD, 13f));
        left.add(nameLbl, BorderLayout.CENTER);

        JLabel avgLbl = new JLabel(String.format("%.1f avg", s.getAverage()));
        avgLbl.setFont(avgLbl.getFont().deriveFont(Font.BOLD, 12f));
        avgLbl.setForeground(GREEN.darker());

        JButton openBtn = new JButton("Open");
        openBtn.setFocusPainted(false);
        openBtn.addActionListener(e -> openStudentEditor(s));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(avgLbl);
        right.add(openBtn);

        row.add(left, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private void openStudentEditor(Student s) {
        try {
            Student fresh = studentDAO.getStudentById(s.getId());
            if (fresh == null) {
                JOptionPane.showMessageDialog(this, "That student no longer exists.", "Not Found", JOptionPane.WARNING_MESSAGE);
                refresh();
                return;
            }
            EditStudentDialog dialog = new EditStudentDialog((Frame) SwingUtilities.getWindowAncestor(this), fresh);
            dialog.setVisible(true);
            if (dialog.wasSaved()) {
                refresh();
                if (callbacks != null) callbacks.onDataChanged();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading student: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void scrollToAttention() {
        if (attentionCard != null) {
            SwingUtilities.invokeLater(() -> attentionCard.scrollRectToVisible(
                    new Rectangle(0, 0, attentionCard.getWidth(), attentionCard.getHeight())));
        }
    }

    // ------------------------------------------------------------------
    // Small reusable UI pieces
    // ------------------------------------------------------------------
    private JPanel card(String title) {
        JPanel outer = new JPanel(new BorderLayout(0, 10));
        outer.setBackground(Color.WHITE);
        outer.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 1, 1, 1, BORDER),
                new EmptyBorder(16, 16, 16, 16)));
        JLabel lbl = new JLabel(title);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 14f));
        outer.add(lbl, BorderLayout.NORTH);
        return outer;
    }

    private JPanel legendDot(Color color, JLabel label) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(color);
                g.fillOval(0, 0, getWidth(), getHeight());
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(10, 10));
        label.setFont(label.getFont().deriveFont(12f));
        p.add(dot);
        p.add(label);
        return p;
    }

    private static JComponent pill(String text, Color color) {
        JLabel lbl = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setOpaque(false);
        lbl.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 40));
        lbl.setForeground(color.darker());
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 11f));
        lbl.setBorder(new EmptyBorder(3, 10, 3, 10));
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        return lbl;
    }

    private JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(INDIGO);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        return b;
    }

    private JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        return b;
    }

    // ==================================================================
    // Clickable KPI chip
    // ==================================================================
    private static class StatChip extends JPanel {
        private final JLabel valueLabel = new JLabel("-");
        private final JLabel subLabel = new JLabel(" ");
        private Runnable onClick;

        StatChip(String caption, Color accent) {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                    BorderFactory.createCompoundBorder(
                            new MatteBorder(1, 0, 1, 1, BORDER),
                            new EmptyBorder(14, 14, 14, 14))));

            JLabel captionLabel = new JLabel(caption.toUpperCase());
            captionLabel.setFont(captionLabel.getFont().deriveFont(Font.BOLD, 11f));
            captionLabel.setForeground(SLATE);
            captionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 26f));
            valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            subLabel.setFont(subLabel.getFont().deriveFont(11f));
            subLabel.setForeground(new Color(148, 163, 184));
            subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel textStack = new JPanel();
            textStack.setOpaque(false);
            textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
            textStack.add(captionLabel);
            textStack.add(Box.createVerticalStrut(6));
            textStack.add(valueLabel);
            textStack.add(Box.createVerticalStrut(2));
            textStack.add(subLabel);

            add(textStack, BorderLayout.CENTER);
        }

        void setValue(String v) { valueLabel.setText(v); }
        void setSubtitle(String s) { subLabel.setText(s); }

        void setOnClick(Runnable r) {
            this.onClick = r;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { if (onClick != null) onClick.run(); }
                @Override public void mouseEntered(MouseEvent e) { setBackground(new Color(248, 250, 252)); }
                @Override public void mouseExited(MouseEvent e) { setBackground(Color.WHITE); }
            });
        }
    }

    // ==================================================================
    // Small live Pass/Fail donut, drawn with Java2D (same technique the
    // Graph Analytics tab uses, just embedded right on the dashboard).
    // ==================================================================
    private static class PassFailDonut extends JPanel {
        private int passCount = 0;
        private int failCount = 0;

        PassFailDonut() {
            setOpaque(false);
            setPreferredSize(new Dimension(150, 150));
        }

        void setData(int pass, int fail) {
            this.passCount = pass;
            this.failCount = fail;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int total = passCount + failCount;
            int size = Math.min(getWidth(), getHeight()) - 8;
            if (size < 20) size = 20;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            if (total == 0) {
                g2.setColor(new Color(226, 232, 240));
                g2.fillOval(x, y, size, size);
                g2.dispose();
                return;
            }

            double passAngle = 360.0 * passCount / total;
            g2.setColor(GREEN);
            g2.fillArc(x, y, size, size, 90, (int) Math.round(passAngle));
            g2.setColor(RED);
            g2.fillArc(x, y, size, size, (int) (90 + passAngle), (int) Math.round(360 - passAngle));

            int holeSize = (int) (size * 0.55);
            int hx = x + (size - holeSize) / 2;
            int hy = y + (size - holeSize) / 2;
            g2.setColor(Color.WHITE);
            g2.fillOval(hx, hy, holeSize, holeSize);

            int passPercent = (int) Math.round(100.0 * passCount / total);
            String label = passPercent + "%";
            g2.setColor(new Color(30, 41, 59));
            g2.setFont(getFont().deriveFont(Font.BOLD, 18f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, x + size / 2 - fm.stringWidth(label) / 2, y + size / 2 + fm.getAscent() / 3);

            g2.dispose();
        }
    }
}
