
package app;

import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;

import model.User;
import model.Student;
import model.Registrar;

import service.AuthenticationService;
import service.PasswordHasher;

import repository.UserRepository;
import ui.LoginFrame;

import java.io.IOException;

public class App {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            AuthenticationService authenticationService =
                    new AuthenticationService();

            try {
                authenticationService.initialize();

                createInitialRegistrar();

                LoginFrame loginFrame = new LoginFrame(
                        authenticationService,
                        App::openDashboard
                );

                loginFrame.setVisible(true);

            } catch (Exception exception) {

                JOptionPane.showMessageDialog(
                        null,
                        "Unable to start the system.\n"
                                + exception.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );

                exception.printStackTrace();
            }
        });
    }

    private static void createInitialRegistrar() throws IOException {

        UserRepository userRepository = new UserRepository();

        // Check if a Registrar already exists
        for (User user : userRepository.findAll()) {

            if (user instanceof Registrar) {
                return;
            }
        }

        PasswordHasher passwordHasher = new PasswordHasher();

        String passwordHash = passwordHasher.hashPassword(
                "Registrar@123"
        );

        Registrar registrar = new Registrar(
                "REG001",
                "Registrar User",
                "registrar@university.com",
                passwordHash
        );

        userRepository.save(registrar);
    }

    private static void openDashboard(User user) {

        if (user instanceof Student) {

            JOptionPane.showMessageDialog(
                    null,
                    "Student login successful.\n"
                            + "Dashboard integration is pending."
            );

        } else if (user instanceof Registrar) {

            JOptionPane.showMessageDialog(
                    null,
                    "Registrar login successful.\n"
                            + "Dashboard integration is pending."
            );
        }
    }
}
