package com.sgt.gui;

/**
 * DashboardCallbacks.java
 * Lets DashboardPanel trigger real navigation/actions in MainFrame
 * (jump to a tab, prefill a search, etc.) instead of just displaying
 * numbers. MainFrame implements this and wires it in after all tabs
 * exist.
 */
public interface DashboardCallbacks {

    /** Switch to the "Add Student" tab. */
    void openAddStudent();

    /** Switch to "View Students" and, if non-null/non-empty, prefill the search box. */
    void openViewStudents(String searchQuery);

    /** Switch to the "Reports" tab. */
    void openReports();

    /** Switch to the "Graph Analytics" tab. */
    void openGraphs();

    /** Called after the dashboard edits/deletes a student inline, so every other tab refreshes. */
    void onDataChanged();
}
