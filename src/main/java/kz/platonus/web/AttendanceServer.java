package kz.platonus.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import kz.platonus.database.DatabaseConnection;
import kz.platonus.database.DatabaseInitializer;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class AttendanceServer {

    private static final int PORT = 8080;

    public static void main(String[] args) throws Exception {
        DatabaseInitializer.initialize();

        HttpServer server = HttpServer.create(
                new InetSocketAddress(PORT), 0);

        server.createContext("/", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                send(exchange, 405, "Method not allowed",
                        "text/plain; charset=UTF-8");
                return;
            }

            File file = new File("offline-attendance/index.html");

            if (!file.exists()) {
                send(exchange, 404, "HTML файлы табылмады",
                        "text/plain; charset=UTF-8");
                return;
            }

            byte[] content = Files.readAllBytes(file.toPath());

            exchange.getResponseHeaders().set(
                    "Content-Type", "text/html; charset=UTF-8");

            exchange.sendResponseHeaders(200, content.length);
            exchange.getResponseBody().write(content);
            exchange.close();
        });

        server.createContext(
                "/api/attendance",
                AttendanceServer::saveAttendance);

        server.setExecutor(null);
        server.start();

        System.out.println("Platonus web server started!");
        System.out.println("Open: http://localhost:" + PORT);
    }

    private static void saveAttendance(HttpExchange exchange)
            throws IOException {

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405,
                    "{\"success\":false,\"message\":\"Method not allowed\"}");
            return;
        }

        try {
            String body = new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8);

            Map<String, String> data = parseForm(body);

            String studentNumber = data.get("studentId");
            String lessonValue = data.get("lessonId");
            String status = data.get("status");
            String comment = data.getOrDefault("comment", "");

            if (studentNumber == null || studentNumber.isBlank()
                    || lessonValue == null || lessonValue.isBlank()) {
                throw new IllegalArgumentException(
                        "Student ID және Lesson ID міндетті");
            }

            int lessonId = Integer.parseInt(lessonValue);

            if (!"PRESENT".equals(status)
                    && !"ABSENT".equals(status)
                    && !"LATE".equals(status)
                    && !"EXCUSED".equals(status)) {
                throw new IllegalArgumentException(
                        "Қатысу статусы дұрыс емес");
            }

            try (Connection connection =
                         DatabaseConnection.getConnection()) {

                int studentId;

                String studentSql = """
                        SELECT id
                        FROM students
                        WHERE TRIM(student_number) = TRIM(?)
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(studentSql)) {

                    statement.setString(1, studentNumber);

                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            sendJson(exchange, 404,
                                    "{\"success\":false,\"message\":\"Student not found\"}");
                            return;
                        }

                        studentId = result.getInt("id");
                    }
                }

                String lessonSql =
                        "SELECT id FROM lessons WHERE id = ?";

                try (PreparedStatement statement =
                             connection.prepareStatement(lessonSql)) {

                    statement.setInt(1, lessonId);

                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            sendJson(exchange, 404,
                                    "{\"success\":false,\"message\":\"Lesson not found\"}");
                            return;
                        }
                    }
                }

                String sql = """
                        INSERT INTO attendance
                        (student_id, lesson_id, status, recorded_at, comment)
                        VALUES (?, ?, ?, ?, ?)
                        ON CONFLICT(student_id, lesson_id)
                        DO UPDATE SET
                            status = excluded.status,
                            recorded_at = excluded.recorded_at,
                            comment = excluded.comment
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {

                    statement.setInt(1, studentId);
                    statement.setInt(2, lessonId);
                    statement.setString(3, status);
                    statement.setString(
                            4, LocalDateTime.now().toString());
                    statement.setString(5, comment);

                    statement.executeUpdate();
                }
            }

            sendJson(exchange, 200,
                    "{\"success\":true,\"message\":\"Attendance saved\"}");

        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400,
                    "{\"success\":false,\"message\":\"Invalid input\"}");

        } catch (SQLException e) {
            e.printStackTrace();

            sendJson(exchange, 400,
                    "{\"success\":false,\"message\":\"Database error\"}");
        }
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> result = new HashMap<>();

        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                    parts[0], StandardCharsets.UTF_8);

            String value = parts.length > 1
                    ? URLDecoder.decode(
                            parts[1], StandardCharsets.UTF_8)
                    : "";

            result.put(key, value);
        }

        return result;
    }

    private static void sendJson(
            HttpExchange exchange,
            int code,
            String message) throws IOException {

        send(exchange, code, message,
                "application/json; charset=UTF-8");
    }

    private static void send(
            HttpExchange exchange,
            int code,
            String message,
            String contentType) throws IOException {

        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", contentType);

        exchange.sendResponseHeaders(code, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
