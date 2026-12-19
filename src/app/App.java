package app;

import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;

import model.User;
import model.Student;
import model.Registrar;
import model.Section;

import service.AuthenticationService;
import service.PasswordHasher;
import service.AcademicDataService;
import service.RegistrationService;

import ui.LoginFrame;
import ui.registrar.RegistrarDashboard;
import ui.student.StudentDashboard;

import repository.UserRepository;

import java.io.IOException;
import java.util.ArrayList;

public class App {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            AuthenticationService authenticationService =
                    new AuthenticationService();

            try {
                authenticationService.initialize();

                createInitialRegistrar();

                // Load shared academic data
                AcademicDataService academicDataService =
                        new AcademicDataService();

                academicDataService.initialize();

                ArrayList<Section> sections =
                        academicDataService.getSections();

                // Create and initialize shared registration service
                RegistrationService registrationService =
                        new RegistrationService();

                registrationService.initialize(sections);

                showLoginFrame(
                        authenticationService,
                        academicDataService,
                        registrationService
                );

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

    private static void showLoginFrame(
            AuthenticationService authenticationService,
            AcademicDataService academicDataService,
            RegistrationService registrationService) {

        LoginFrame loginFrame = new LoginFrame(
                authenticationService,
                user -> openDashboard(
                        user,
                        authenticationService,
                        academicDataService,
                        registrationService
                )
        );

        loginFrame.setVisible(true);
    }

    private static void createInitialRegistrar()
            throws IOException {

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

    private static void openDashboard(
            User user,
            AuthenticationService authenticationService,
            AcademicDataService academicDataService,
            RegistrationService registrationService) {

        try {
            academicDataService.initialize();
            registrationService.initialize(academicDataService.getSections());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Unable to reload academic data: " + e.getMessage());
            showLoginFrame(authenticationService, academicDataService, registrationService);
            return;
        }
        if (user instanceof Student) {

            Student student = (Student) user;

            StudentDashboard studentDashboard =
                    new StudentDashboard(
                            student,
                            registrationService,
                            academicDataService.getSections(),
                            () -> showLoginFrame(authenticationService, academicDataService, registrationService)
                    );

            studentDashboard.setVisible(true);

        } else if (user instanceof Registrar) {

            Registrar registrar = (Registrar) user;

            new RegistrarDashboard(
                    registrar,
                    () -> showLoginFrame(
                            authenticationService,
                            academicDataService,
                            registrationService
                    ),
                    authenticationService,
                    academicDataService,
                    registrationService
            );
        }
    }
}
