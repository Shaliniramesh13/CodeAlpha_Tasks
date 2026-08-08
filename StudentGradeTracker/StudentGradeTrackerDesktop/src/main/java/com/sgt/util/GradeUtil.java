package com.sgt.util;

import com.sgt.model.Student;

/**
 * GradeUtil.java
 * Central place for the "business logic" of the app: computing
 * total, average, highest, lowest, percentage and letter grade
 * from the 5 raw subject marks. Kept separate from the DAO so it
 * can also be unit-tested or reused by servlets without touching
 * the database layer.
 *
 * Grade scale (based on average out of 100):
 *   90-100 -> A+
 *   80-89  -> A
 *   70-79  -> B
 *   60-69  -> C
 *   50-59  -> D
 *   <50    -> Fail
 */
public class GradeUtil {

    private static final int NUM_SUBJECTS = 5;
    private static final double MAX_MARKS_PER_SUBJECT = 100.0;

    private GradeUtil() {
    }

    /** Populates total/average/highest/lowest/percentage/grade on the given student. */
    public static void computeAll(Student s) {
        double[] marks = s.getSubjectsArray();

        double total = 0;
        double highest = marks[0];
        double lowest = marks[0];

        for (double m : marks) {
            total += m;
            if (m > highest) highest = m;
            if (m < lowest) lowest = m;
        }

        double average = total / NUM_SUBJECTS;
        double percentage = (total / (NUM_SUBJECTS * MAX_MARKS_PER_SUBJECT)) * 100.0;

        s.setTotal(round2(total));
        s.setAverage(round2(average));
        s.setHighest(round2(highest));
        s.setLowest(round2(lowest));
        s.setPercentage(round2(percentage));
        s.setGrade(gradeFor(average));
    }

    public static String gradeFor(double average) {
        if (average >= 90) return "A+";
        if (average >= 80) return "A";
        if (average >= 70) return "B";
        if (average >= 60) return "C";
        if (average >= 50) return "D";
        return "Fail";
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
