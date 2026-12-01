package kz.platonus.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Adds a small, realistic demo dataset to a newly initialized Platonus database.
 * The operation is idempotent: running it repeatedly does not duplicate records.
 */
public final class SeedData {
    private static final String[] GROUPS = {"CS-21", "CS-22", "IT-23", "SE-24"};
    private static final String[] FIRST_NAMES = {
            "Айым", "Сабина", "Тоғжан", "Аяжан", "Әли", "Данияр", "Мадина", "Ержан",
            "Айдана", "Нұрсұлтан", "Жанель", "Арман", "Алина", "Мирас", "Диана"
    };
    private static final String[] LAST_NAMES = {
            "Қасымова", "Бейсенбай", "Айнабек", "Қанат", "Омаров", "Серік", "Төлегенова",
            "Әбдірахман", "Ермекова", "Сағындық", "Жұмабек", "Нұрланова", "Ахметов", "Исабаев", "Мұратова"
    };

    private SeedData() { }

    public static void initialize() {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                seedGroups(connection);
                seedTeachers(connection);
                seedCourses(connection);
                seedStudents(connection);
                seedLessons(connection);
                seedSampleAttendance(connection);
                seedSampleGrades(connection);
                connection.commit();
                System.out.println("Demo data ready: 4 groups, 60 students (15 per group), "
                        + "5 teachers, 7 courses, 7 scheduled lessons, attendance and grades.");
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Could not create demo data: " + exception.getMessage(), exception);
        }
    }

    private static void seedGroups(Connection c) throws SQLException {
        String sql = "INSERT OR IGNORE INTO student_groups(group_name, specialty) VALUES (?, ? )";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (String group : GROUPS) {
                ps.setString(1, group);
                ps.setString(2, "Ақпараттық технологиялар");
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedTeachers(Connection c) throws SQLException {
        String[][] teachers = {
                {"Айгүл Сәрсенова", "a.sarsenova@platonus.demo", "Ақпараттық жүйелер", "PhD"},
                {"Мұрат Әлиев", "m.aliev@platonus.demo", "Бағдарламалау", "Магистр"},
                {"Гүлнар Оразбаева", "g.orazbaeva@platonus.demo", "Математика", "PhD"},
                {"Ерлан Нұрбеков", "e.nurbekov@platonus.demo", "Киберқауіпсіздік", "Магистр"},
                {"Дана Қуатова", "d.kuatova@platonus.demo", "Деректер қоры", "Магистр"}
        };
        for (String[] t : teachers) {
            long userId = ensureUser(c, t[0], t[1], "TEACHER");
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT OR IGNORE INTO teachers(user_id, department, academic_degree) VALUES (?, ?, ?)")) {
                ps.setLong(1, userId); ps.setString(2, t[2]); ps.setString(3, t[3]); ps.executeUpdate();
            }
        }
    }

    private static void seedCourses(Connection c) throws SQLException {
        String[][] courses = {
                {"Java бағдарламалау", "CS101", "5"},
                {"Деректер қоры", "CS102", "5"},
                {"Компьютерлік желілер", "CS103", "4"},
                {"Киберқауіпсіздік негіздері", "CS104", "5"},
                {"Алгоритмдер және деректер құрылымы", "CS105", "5"},
                {"Операциялық жүйелер", "CS106", "4"},
                {"Бағдарламалық инженерия", "CS107", "5"}
        };
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT OR IGNORE INTO courses(course_name, course_code, credits) VALUES (?, ?, ?)")) {
            for (String[] course : courses) {
                ps.setString(1, course[0]); ps.setString(2, course[1]); ps.setInt(3, Integer.parseInt(course[2])); ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedStudents(Connection c) throws SQLException {
        for (int i = 0; i < 60; i++) {
            int groupIndex = i / 15;
            String number = String.format("ST%03d", i + 1);
            String first = FIRST_NAMES[i % FIRST_NAMES.length];
            String last = LAST_NAMES[(i * 7 + i / FIRST_NAMES.length) % LAST_NAMES.length];
            String name = first + " " + last;
            String email = "student" + (i + 1) + "@platonus.demo";
            long userId = ensureUser(c, name, email, "STUDENT");
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT OR IGNORE INTO students(user_id, student_number, group_name) VALUES (?, ?, ?)")) {
                ps.setLong(1, userId); ps.setString(2, number); ps.setString(3, GROUPS[groupIndex]); ps.executeUpdate();
            }
        }
    }

    private static void seedLessons(Connection c) throws SQLException {
        List<Long> courseIds = ids(c, "SELECT id FROM courses WHERE course_code LIKE 'CS10%' ORDER BY course_code");
        List<Long> teacherIds = ids(c, "SELECT id FROM teachers ORDER BY id LIMIT 5");
        List<Long> groupIds = ids(c, "SELECT id FROM student_groups ORDER BY group_name");
        if (courseIds.size() < 7 || teacherIds.size() < 5 || groupIds.size() < 4) {
            throw new SQLException("Required demo reference records are missing");
        }
        LocalDate firstDay = LocalDate.now().plusDays(1);
        try (PreparedStatement ps = c.prepareStatement("""
                INSERT OR IGNORE INTO lessons(course_id, teacher_id, group_id, lesson_date, start_time, end_time, room)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """)) {
            for (int i = 0; i < 7; i++) {
                ps.setLong(1, courseIds.get(i));
                ps.setLong(2, teacherIds.get(i % teacherIds.size()));
                ps.setLong(3, groupIds.get(i % groupIds.size()));
                ps.setString(4, firstDay.plusDays(i).toString());
                ps.setString(5, "09:00"); ps.setString(6, "10:30");
                ps.setString(7, "А" + (201 + i));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /**
     * Creates one attendance record for every student enrolled in the group
     * assigned to each scheduled lesson.
     */
    private static void seedSampleAttendance(Connection c) throws SQLException {
        String sql = """
                INSERT OR IGNORE INTO attendance
                    (student_id, lesson_id, status, recorded_at, comment)
                SELECT s.id, l.id,
                       CASE WHEN (CAST(substr(s.student_number, 3) AS INTEGER) + l.id) % 10 = 0
                            THEN 'ABSENT' ELSE 'PRESENT' END,
                       datetime('now'),
                       'Demo attendance record'
                FROM lessons l
                JOIN student_groups sg ON sg.id = l.group_id
                JOIN students s ON s.group_name = sg.group_name
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }

    /**
     * Creates a grade for each student only in courses scheduled for that
     * student's group. The UNIQUE(student_id, course_id) constraint prevents
     * duplicate course grades.
     */
    private static void seedSampleGrades(Connection c) throws SQLException {
        String sql = """
                INSERT OR IGNORE INTO grades
                    (student_id, course_id, score, letter_grade)
                SELECT s.id, l.course_id,
                       65 + (CAST(substr(s.student_number, 3) AS INTEGER) % 36),
                       CASE WHEN 65 + (CAST(substr(s.student_number, 3) AS INTEGER) % 36) >= 90 THEN 'A-'
                            WHEN 65 + (CAST(substr(s.student_number, 3) AS INTEGER) % 36) >= 80 THEN 'B'
                            WHEN 65 + (CAST(substr(s.student_number, 3) AS INTEGER) % 36) >= 70 THEN 'C+'
                            ELSE 'C' END
                FROM lessons l
                JOIN student_groups sg ON sg.id = l.group_id
                JOIN students s ON s.group_name = sg.group_name
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }

    private static long ensureUser(Connection c, String name, String email, String role) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT OR IGNORE INTO users(full_name, email, role) VALUES (?, ?, ?)")) {
            ps.setString(1, name); ps.setString(2, email); ps.setString(3, role); ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM users WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("Could not resolve user: " + email);
    }

    private static List<Long> ids(Connection c, String sql) throws SQLException {
        List<Long> result = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(rs.getLong(1));
        }
        return result;
    }
}
