package com.sgt.dao;

import com.sgt.model.Student;
import com.sgt.util.DBConnection;
import com.sgt.util.GradeUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * StudentDAO.java
 * Data Access Object - every SQL statement in the application
 * lives here. Servlets call these methods instead of touching
 * JDBC directly.
 */
public class StudentDAO {

    // ------------------------------------------------------------------
    // CREATE
    // ------------------------------------------------------------------
    public boolean addStudent(Student s) throws SQLException {
        GradeUtil.computeAll(s);

        String sql = "INSERT INTO students " +
                "(name, register_no, department, subject1, subject2, subject3, subject4, subject5, " +
                " total, average, highest, lowest, percentage, grade) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            bindStudent(ps, s);
            return ps.executeUpdate() > 0;
        }
    }

    // ------------------------------------------------------------------
    // READ
    // ------------------------------------------------------------------
    public Student getStudentById(int id) throws SQLException {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Student> getAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Search by name / register number / department (used by Search + View Students page). */
    public List<Student> searchStudents(String keyword) throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students " +
                "WHERE name LIKE ? OR register_no LIKE ? OR department LIKE ? " +
                "ORDER BY id DESC";
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ------------------------------------------------------------------
    // UPDATE
    // ------------------------------------------------------------------
    public boolean updateStudent(Student s) throws SQLException {
        GradeUtil.computeAll(s);

        String sql = "UPDATE students SET name=?, register_no=?, department=?, " +
                "subject1=?, subject2=?, subject3=?, subject4=?, subject5=?, " +
                "total=?, average=?, highest=?, lowest=?, percentage=?, grade=? " +
                "WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            bindStudent(ps, s);
            ps.setInt(15, s.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // ------------------------------------------------------------------
    // DELETE
    // ------------------------------------------------------------------
    public boolean deleteStudent(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ------------------------------------------------------------------
    // DASHBOARD / REPORT AGGREGATES
    // ------------------------------------------------------------------
    public Map<String, Object> getDashboardStats() throws SQLException {
        Map<String, Object> stats = new LinkedHashMap<>();
        List<Student> all = getAllStudents();

        int totalStudents = all.size();
        double highestAvg = 0, lowestAvg = 0;
        String topPerformer = "-";
        double passCount = 0;

        if (!all.isEmpty()) {
            highestAvg = all.stream().mapToDouble(Student::getAverage).max().orElse(0);
            lowestAvg = all.stream().mapToDouble(Student::getAverage).min().orElse(0);
            topPerformer = all.stream()
                    .max((a, b) -> Double.compare(a.getAverage(), b.getAverage()))
                    .map(Student::getName)
                    .orElse("-");
            passCount = all.stream().filter(Student::isPass).count();
        }

        double passPercent = totalStudents == 0 ? 0 : (passCount / totalStudents) * 100.0;

        stats.put("totalStudents", totalStudents);
        stats.put("highestAverage", round2(highestAvg));
        stats.put("lowestAverage", round2(lowestAvg));
        stats.put("overallPassPercent", round2(passPercent));
        stats.put("topPerformer", topPerformer);
        return stats;
    }

    /** Department -> average marks (for the "Department Wise Average" bar chart). */
    public Map<String, Double> getDepartmentWiseAverage() throws SQLException {
        Map<String, List<Double>> grouped = new LinkedHashMap<>();
        for (Student s : getAllStudents()) {
            grouped.computeIfAbsent(s.getDepartment(), k -> new ArrayList<>()).add(s.getAverage());
        }
        Map<String, Double> result = new LinkedHashMap<>();
        for (Map.Entry<String, List<Double>> e : grouped.entrySet()) {
            double avg = e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0);
            result.put(e.getKey(), round2(avg));
        }
        return result;
    }

    /** Grade -> count (for the "Grade Distribution" pie chart). */
    public Map<String, Integer> getGradeDistribution() throws SQLException {
        Map<String, Integer> dist = new LinkedHashMap<>();
        dist.put("A+", 0);
        dist.put("A", 0);
        dist.put("B", 0);
        dist.put("C", 0);
        dist.put("D", 0);
        dist.put("Fail", 0);
        for (Student s : getAllStudents()) {
            dist.merge(s.getGrade(), 1, Integer::sum);
        }
        return dist;
    }

    public List<Student> getTop10Students() throws SQLException {
        List<Student> all = getAllStudents();
        all.sort((a, b) -> Double.compare(b.getAverage(), a.getAverage()));
        return all.subList(0, Math.min(10, all.size()));
    }

    public List<Student> getFailedStudents() throws SQLException {
        List<Student> failed = new ArrayList<>();
        for (Student s : getAllStudents()) {
            if (!s.isPass()) failed.add(s);
        }
        return failed;
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------
    private void bindStudent(PreparedStatement ps, Student s) throws SQLException {
        ps.setString(1, s.getName());
        ps.setString(2, s.getRegisterNo());
        ps.setString(3, s.getDepartment());
        ps.setDouble(4, s.getSubject1());
        ps.setDouble(5, s.getSubject2());
        ps.setDouble(6, s.getSubject3());
        ps.setDouble(7, s.getSubject4());
        ps.setDouble(8, s.getSubject5());
        ps.setDouble(9, s.getTotal());
        ps.setDouble(10, s.getAverage());
        ps.setDouble(11, s.getHighest());
        ps.setDouble(12, s.getLowest());
        ps.setDouble(13, s.getPercentage());
        ps.setString(14, s.getGrade());
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setName(rs.getString("name"));
        s.setRegisterNo(rs.getString("register_no"));
        s.setDepartment(rs.getString("department"));
        s.setSubject1(rs.getDouble("subject1"));
        s.setSubject2(rs.getDouble("subject2"));
        s.setSubject3(rs.getDouble("subject3"));
        s.setSubject4(rs.getDouble("subject4"));
        s.setSubject5(rs.getDouble("subject5"));
        s.setTotal(rs.getDouble("total"));
        s.setAverage(rs.getDouble("average"));
        s.setHighest(rs.getDouble("highest"));
        s.setLowest(rs.getDouble("lowest"));
        s.setPercentage(rs.getDouble("percentage"));
        s.setGrade(rs.getString("grade"));
        s.setCreatedDate(rs.getTimestamp("created_date"));
        return s;
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
