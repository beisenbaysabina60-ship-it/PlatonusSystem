package kz.platonus.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class StudentNotFoundExceptionTest {
    @Test
    void messageContainsMissingStudentId() {
        StudentNotFoundException exception = new StudentNotFoundException(404);
        assertEquals("Student with ID 404 was not found.", exception.getMessage());
    }
}
