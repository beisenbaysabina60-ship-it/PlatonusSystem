package kz.platonus.exception;

/** Thrown when a student cannot be found in the Platonus database. */
public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(int studentId) {
        super("Student with ID " + studentId + " was not found.");
    }
}
