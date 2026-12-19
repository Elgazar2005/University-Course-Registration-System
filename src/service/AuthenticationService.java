
package service;

import java.io.IOException;
import java.util.Optional;

import model.User;
import model.Student;
import repository.UserRepository;

public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public AuthenticationService() {
        this.userRepository = new UserRepository();
        this.passwordHasher = new PasswordHasher();
    }

    // Prepare the users file.
    public void initialize() throws IOException {
        userRepository.initialize();
    }

    // Authenticate a user using email and password.
    public Optional<User> login(String email, String password)
            throws IOException {

        if (email == null || email.isBlank()
                || password == null || password.isEmpty()) {
            return Optional.empty();
        }

        Optional<User> user =
                userRepository.findByEmail(email);

        if (user.isEmpty()) {
            return Optional.empty();
        }

        User currentUser = user.get();

        boolean passwordMatches = passwordHasher.verifyPassword(
                password,
                currentUser.getPasswordHash()
        );

        if (passwordMatches) {
            return Optional.of(currentUser);
        }

        return Optional.empty();
    }

    // Create a new Student account.
    public void createStudentAccount(
            String studentId,
            String fullName,
            String email,
            String password,
            String confirmPassword
    ) throws IOException {

        if (studentId == null || studentId.isBlank()
                || fullName == null || fullName.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()
                || confirmPassword == null || confirmPassword.isBlank()) {

            throw new IllegalArgumentException(
                    "All fields are required."
            );
        }

        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException(
                    "Passwords do not match."
            );
        }

        String passwordHash =
                passwordHasher.hashPassword(password);

        Student student = new Student(
                studentId.trim(),
                fullName.trim(),
                email.trim(),
                passwordHash
        );

        userRepository.save(student);
    }
}
