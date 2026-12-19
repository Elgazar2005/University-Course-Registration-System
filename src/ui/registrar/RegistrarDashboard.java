
package ui.registrar;

import model.Registrar;
import model.Course;
import model.Semester;
import model.Section;

import service.AuthenticationService;
import service.AcademicDataService;
import service.RegistrationService;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class RegistrarDashboard extends JFrame {

    private final Registrar registrar;
    private final Runnable onLogout;

    private final AuthenticationService authenticationService;
    private final AcademicDataService academicDataService;
    private final RegistrationService registrationService;

    private final ArrayList<Section> sections;
    private final ArrayList<Course> courses;
    private final ArrayList<Semester> semesters;

    public RegistrarDashboard(
            Registrar registrar,
            Runnable onLogout,
            AuthenticationService authenticationService,
            AcademicDataService academicDataService,
            RegistrationService registrationService) {

        this.registrar = registrar;
        this.onLogout = onLogout;
        this.authenticationService = authenticationService;

        this.academicDataService = academicDataService;
        this.registrationService = registrationService;

        this.courses = academicDataService.getCourses();
        this.semesters = academicDataService.getSemesters();
        this.sections = academicDataService.getSections();

        initializeUI();
    }

    private void initializeUI() {

        setTitle("Registrar Dashboard");
        setSize(1000, 650);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());

        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        JLabel titleLabel = new JLabel(
                "University Course Registration System"
        );

        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));

        JLabel welcomeLabel = new JLabel(
                "Welcome, " + registrar.getFullName()
        );

        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> handleLogout());

        JPanel rightPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 15, 0)
        );

        rightPanel.add(welcomeLabel);
        rightPanel.add(logoutButton);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab(
                "Courses",
                new CourseManagementPanel()
        );

        tabbedPane.addTab(
                "Sections",
                new SectionManagementPanel(
                        sections,
                        courses,
                        semesters,
                        registrationService
                )
        );

        tabbedPane.addTab(
                "Semesters",
                new SemesterManagementPanel()
        );

        tabbedPane.addTab(
                "Student Accounts",
                new StudentAccountPanel(authenticationService)
        );

        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 1) {
                try {
                    academicDataService.initialize();
                    registrationService.initialize(academicDataService.getSections());
                    tabbedPane.setComponentAt(1, new SectionManagementPanel(academicDataService.getSections(), academicDataService.getCourses(), academicDataService.getSemesters(), registrationService));
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
            }
        });
        add(tabbedPane, BorderLayout.CENTER);

        setVisible(true);
    }

    private void handleLogout() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            dispose();

            if (onLogout != null) {
                onLogout.run();
            }
        }
    }
}