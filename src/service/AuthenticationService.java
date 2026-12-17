package service;

import java.io.IOException;
import java.util.Optional;
import model.User;
import repository.UserRepository;

public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    // Initialize the required objects.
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
}
