
package service;

import java.io.IOException;

import model.Student;
import repository.UserRepository;

public class StudentRegistrationService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public StudentRegistrationService() {
        this.userRepository = new UserRepository();
        this.passwordHasher = new PasswordHasher();
    }

    public void initialize() throws IOException {
        userRepository.initialize();
    }

    public void registerStudent(
            String studentId,
            String fullName,
            String email,
            String password) throws IOException {

        // Validate required fields
        if (studentId == null || studentId.isBlank()
                || fullName == null || fullName.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()) {

            throw new IllegalArgumentException(
                    "All fields are required.");
        }

        studentId = studentId.trim();
        email = email.trim();
        // Check if student ID already exists
        if (userRepository.findById(studentId).isPresent()) {
            throw new IllegalArgumentException(
                    "Student ID already exists.");
        }

        // Check if email already exists
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "Email already exists.");
        }

        // Hash the password
        String passwordHash =
                passwordHasher.hashPassword(password);

        // Create Student object
        Student student = new Student(
                studentId.trim(),
                fullName.trim(),
                email.trim(),
                passwordHash
        );

        // Save student
        userRepository.save(student);
    }
}
