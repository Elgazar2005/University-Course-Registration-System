
package repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import model.User;
import model.Student;
import model.Registrar;
import repository.csv.CSVFileManager;

public class UserRepository {

    private static final String STUDENT_ROLE = "STUDENT";
    private static final String REGISTRAR_ROLE = "REGISTRAR";

    private final CSVFileManager fileManager;

    public UserRepository() {
        this.fileManager = new CSVFileManager(
            "users.csv",
            List.of(
                "userId",
                "fullName",
                "email",
                "passwordHash",
                "role"
            )
        );
    }

    // Initialize the users CSV file.
    public void initialize() throws IOException {
        fileManager.initialize();
    }

    // Save a new Student or Registrar.
    public void save(User user) throws IOException {

        validateUser(user);

        if (idExists(user.getUserId())) {
            throw new IllegalArgumentException(
                "User ID already exists."
            );
        }

        if (emailExists(user.getEmail())) {
            throw new IllegalArgumentException(
                "Email already exists."
            );
        }

        String role = getRole(user);

        List<String> record = List.of(
            user.getUserId().trim(),
            user.getFullName().trim(),
            normalizeEmail(user.getEmail()),
            user.getPasswordHash(),
            role
        );

        fileManager.append(record);
    }

    // Find a user using their email.
    public Optional<User> findByEmail(String email)
            throws IOException {

        if (email == null || email.isBlank()) {
            return Optional.empty();
        }

        String normalizedEmail = normalizeEmail(email);

        for (List<String> record : fileManager.readAll()) {

            if (record.get(2).equalsIgnoreCase(normalizedEmail)) {
                return Optional.of(mapToUser(record));
            }
        }

        return Optional.empty();
    }

    // Find a user using their ID.
    public Optional<User> findById(String userId)
            throws IOException {

        if (userId == null || userId.isBlank()) {
            return Optional.empty();
        }

        String normalizedId = userId.trim();

        for (List<String> record : fileManager.readAll()) {

            if (record.get(0).equals(normalizedId)) {
                return Optional.of(mapToUser(record));
            }
        }

        return Optional.empty();
    }

    // Retrieve all users.
    public List<User> findAll() throws IOException {

        List<User> users = new ArrayList<>();

        for (List<String> record : fileManager.readAll()) {
            users.add(mapToUser(record));
        }

        return users;
    }

    // Check whether an email is already registered.
    public boolean emailExists(String email) throws IOException {
        return findByEmail(email).isPresent();
    }

    // Check whether a user ID is already registered.
    public boolean idExists(String userId) throws IOException {
        return findById(userId).isPresent();
    }

    // Convert a CSV record into the correct User object.
    private User mapToUser(List<String> record) throws IOException {

        String userId = record.get(0);
        String fullName = record.get(1);
        String email = record.get(2);
        String passwordHash = record.get(3);
        String role = record.get(4);

        switch (role) {

            case STUDENT_ROLE:
                return new Student(
                    userId,
                    fullName,
                    email,
                    passwordHash
                );

            case REGISTRAR_ROLE:
                return new Registrar(
                    userId,
                    fullName,
                    email,
                    passwordHash
                );

            default:
                throw new IOException(
                    "Unknown user role in CSV: " + role
                );
        }
    }

    // Determine the role from the actual object type.
    private String getRole(User user) {

        if (user instanceof Student) {
            return STUDENT_ROLE;
        }

        if (user instanceof Registrar) {
            return REGISTRAR_ROLE;
        }

        throw new IllegalArgumentException(
            "Unsupported user type."
        );
    }

    // Validate user data before saving.
    private void validateUser(User user) {

        if (user == null) {
            throw new IllegalArgumentException(
                "User cannot be null."
            );
        }

        if (isBlank(user.getUserId())
                || isBlank(user.getFullName())
                || isBlank(user.getEmail())
                || isBlank(user.getPasswordHash())) {

            throw new IllegalArgumentException(
                "All user fields are required."
            );
        }

        getRole(user);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
