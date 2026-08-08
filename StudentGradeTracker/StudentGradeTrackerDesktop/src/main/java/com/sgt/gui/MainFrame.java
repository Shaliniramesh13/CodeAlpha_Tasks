package com.sgt.gui;

import javax.swing.*;
import java.awt.*;

/**
 * MainFrame.java
 * The main application window. Uses a JTabbedPane so the whole
 * app behaves like the original "pages" (Dashboard, Add Student,
 * View Students, Reports, Graph Analytics, About) but as a single
 * desktop window - no browser, no server.
 *
 * Implements DashboardCallbacks so the dashboard can actually *do*
 * things (jump to a tab, prefill a search, trigger a refresh) instead
 * of just displaying numbers.
 */
public class MainFrame extends JFrame implements DashboardCallbacks {

    private final DashboardPanel dashboardPanel;
    private final AddStudentPanel addStudentPanel;
    private final ViewStudentsPanel viewStudentsPanel;
    private final ReportPanel reportPanel;
    private final GraphPanel graphPanel;
    private final JTabbedPane tabs;

    public MainFrame(String loggedInUser) {
        super("Student Grade Tracker" + (loggedInUser != null ? "  -  Logged in as " + loggedInUser : ""));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        tabs = new JTabbedPane();
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD, 13f));

        dashboardPanel = new DashboardPanel();
        addStudentPanel = new AddStudentPanel(this::refreshAll);
        viewStudentsPanel = new ViewStudentsPanel(this::refreshAll);
        reportPanel = new ReportPanel();
        graphPanel = new GraphPanel();
        AboutPanel aboutPanel = new AboutPanel();

        // Now that every tab exists, give the dashboard a way to reach them.
        dashboardPanel.setCallbacks(this);

        tabs.addTab("  Dashboard  ", iconOrNull(), dashboardPanel);
        tabs.addTab("  Add Student  ", iconOrNull(), addStudentPanel);
        tabs.addTab("  View Students  ", iconOrNull(), viewStudentsPanel);
        tabs.addTab("  Reports  ", iconOrNull(), reportPanel);
        tabs.addTab("  Graph Analytics  ", iconOrNull(), graphPanel);
        tabs.addTab("  About  ", iconOrNull(), aboutPanel);

        // Refresh whichever panel becomes visible so it always shows current data.
        tabs.addChangeListener(e -> refreshCurrentTab());

        setContentPane(tabs);
        refreshAll();
    }

    private Icon iconOrNull() {
        return null;
    }

    /** Called after any Add/Update/Delete so every data-driven panel reloads. */
    public void refreshAll() {
        dashboardPanel.refresh();
        viewStudentsPanel.refresh();
        reportPanel.refresh();
        graphPanel.refresh();
    }

    private void refreshCurrentTab() {
        Component selected = tabs.getSelectedComponent();
        if (selected == dashboardPanel) dashboardPanel.refresh();
        else if (selected == viewStudentsPanel) viewStudentsPanel.refresh();
        else if (selected == reportPanel) reportPanel.refresh();
        else if (selected == graphPanel) graphPanel.refresh();
    }

    // ------------------------------------------------------------------
    // DashboardCallbacks - lets the dashboard's buttons/links actually
    // navigate the app instead of just showing numbers.
    // ------------------------------------------------------------------
    @Override
    public void openAddStudent() {
        tabs.setSelectedComponent(addStudentPanel);
    }

    @Override
    public void openViewStudents(String searchQuery) {
        tabs.setSelectedComponent(viewStudentsPanel);
        viewStudentsPanel.focusSearch(searchQuery);
    }

    @Override
    public void openReports() {
        tabs.setSelectedComponent(reportPanel);
    }

    @Override
    public void openGraphs() {
        tabs.setSelectedComponent(graphPanel);
    }

    @Override
    public void onDataChanged() {
        refreshAll();
    }
}
