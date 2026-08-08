package com.sgt.model;

import java.sql.Timestamp;

/**
 * Student.java
 * Plain Old Java Object (POJO) representing one row of the
 * `students` table. Holds the 5 subject marks along with the
 * derived statistics (total, average, highest, lowest, percentage,
 * grade) that StudentDAO calculates before saving.
 */
public class Student {

    private int id;
    private String name;
    private String registerNo;
    private String department;

    private double subject1;
    private double subject2;
    private double subject3;
    private double subject4;
    private double subject5;

    private double total;
    private double average;
    private double highest;
    private double lowest;
    private double percentage;
    private String grade;

    private Timestamp createdDate;

    public Student() {
    }

    public Student(String name, String registerNo, String department,
                   double subject1, double subject2, double subject3,
                   double subject4, double subject5) {
        this.name = name;
        this.registerNo = registerNo;
        this.department = department;
        this.subject1 = subject1;
        this.subject2 = subject2;
        this.subject3 = subject3;
        this.subject4 = subject4;
        this.subject5 = subject5;
    }

    /** Convenience helper used by JSP/report/graph pages. */
    public double[] getSubjectsArray() {
        return new double[]{subject1, subject2, subject3, subject4, subject5};
    }

    public boolean isPass() {
        return !"Fail".equalsIgnoreCase(grade);
    }

    // ---------------- Getters & Setters ----------------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRegisterNo() { return registerNo; }
    public void setRegisterNo(String registerNo) { this.registerNo = registerNo; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public double getSubject1() { return subject1; }
    public void setSubject1(double subject1) { this.subject1 = subject1; }

    public double getSubject2() { return subject2; }
    public void setSubject2(double subject2) { this.subject2 = subject2; }

    public double getSubject3() { return subject3; }
    public void setSubject3(double subject3) { this.subject3 = subject3; }

    public double getSubject4() { return subject4; }
    public void setSubject4(double subject4) { this.subject4 = subject4; }

    public double getSubject5() { return subject5; }
    public void setSubject5(double subject5) { this.subject5 = subject5; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public double getAverage() { return average; }
    public void setAverage(double average) { this.average = average; }

    public double getHighest() { return highest; }
    public void setHighest(double highest) { this.highest = highest; }

    public double getLowest() { return lowest; }
    public void setLowest(double lowest) { this.lowest = lowest; }

    public double getPercentage() { return percentage; }
    public void setPercentage(double percentage) { this.percentage = percentage; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public Timestamp getCreatedDate() { return createdDate; }
    public void setCreatedDate(Timestamp createdDate) { this.createdDate = createdDate; }
}
