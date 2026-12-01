package kz.platonus.database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Prints and validates the linked demonstration dataset.
 */
public final class DemoDataVerifier {
    private DemoDataVerifier() { }

    public static void verifyAndPrint() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {
            assertCount(statement, "student_groups", 4);
            assertCount(statement, "students", 60);
            assertCount(statement, "teachers", 5);
            assertCount(statement, "courses", 7);
            assertCount(statement, "lessons", 7);

            assertNoRows(statement, """
                    SELECT s.id
                    FROM students s
                    LEFT JOIN student_groups g ON g.group_name = s.group_name
                    WHERE g.id IS NULL
                    """, "Students without a valid group");
            assertNoRows(statement, """
                    SELECT l.id
                    FROM lessons l
                    LEFT JOIN courses c ON c.id = l.course_id
                    LEFT JOIN teachers t ON t.id = l.teacher_id
                    LEFT JOIN student_groups g ON g.id = l.group_id
                    WHERE c.id IS NULL OR t.id IS NULL OR g.id IS NULL
                    """, "Lessons with missing course, teacher or group");
            assertNoRows(statement, """
                    SELECT a.id
                    FROM attendance a
                    JOIN students s ON s.id = a.student_id
                    JOIN lessons l ON l.id = a.lesson_id
                    JOIN student_groups g ON g.id = l.group_id
                    WHERE s.group_name <> g.group_name
                    """, "Attendance records assigned to the wrong group");
            assertNoRows(statement, """
                    SELECT gr.id
                    FROM grades gr
                    JOIN students s ON s.id = gr.student_id
                    WHERE NOT EXISTS (
                        SELECT 1 FROM lessons l
                        JOIN student_groups g ON g.id = l.group_id
                        WHERE l.course_id = gr.course_id
                          AND g.group_name = s.group_name
                    )
                    """, "Grades without a scheduled course for the student's group");

            System.out.println("=== DEMO DATA RELATIONSHIPS ===");
            printCount(statement, "student_groups", "Student groups");
            printCount(statement, "students", "Students");
            printCount(statement, "teachers", "Teachers");
            printCount(statement, "courses", "Courses");
            printCount(statement, "lessons", "Scheduled lessons");
            printCount(statement, "attendance", "Attendance records");
            printCount(statement, "grades", "Grade records");
            System.out.println("All demo data relationships are valid.");
        }
    }

    private static void assertCount(Statement statement, String table, int expected)
            throws SQLException {
        try (ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {
            if (!rs.next() || rs.getInt(1) != expected) {
                throw new SQLException("Expected " + expected + " rows in " + table);
            }
        }
    }

    private static void assertNoRows(Statement statement, String sql, String message)
            throws SQLException {
        try (ResultSet rs = statement.executeQuery(sql)) {
            if (rs.next()) {
                throw new SQLException(message);
            }
        }
    }

    private static void printCount(Statement statement, String table, String label)
            throws SQLException {
        try (ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {
            rs.next();
            System.out.println(label + ": " + rs.getInt(1));
        }
    }
}
