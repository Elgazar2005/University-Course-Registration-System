package ui.student;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

import model.Student;
import model.Section;
import service.RegistrationService;
import java.util.ArrayList;

public class StudentDashboard extends JFrame {

    private final Student student;
    private final Runnable onLogout;
    private final RegistrationService registrationService;
private final ArrayList<Section> sections;

   public StudentDashboard(
        Student student,
        RegistrationService registrationService,
        ArrayList<Section> sections, Runnable onLogout) {
    this.onLogout = onLogout;

    this.student = student;
    this.registrationService = registrationService;
    this.sections = sections;

    initializeUI();
}

    private void initializeUI() {

        setTitle("Student Dashboard");
        setSize(1000, 650);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());

        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        JLabel titleLabel = new JLabel(
                "University Course Registration System"
        );

        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));

        JLabel welcomeLabel = new JLabel(
                "Welcome, " + student.getFullName()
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

        // Navigation Tabs
        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab(
                "Course Catalog",
                new CourseCatalogPanel()
        );

        tabbedPane.addTab(
                "Registration",
                  new RegistrationPanel(
                student,
                registrationService,
                sections
        )
        );

        tabbedPane.addTab(
                "My Courses",
                new MyCoursesPanel(student, registrationService)
        );

        tabbedPane.addTab(
                "Timetable",
                new TimetablePanel(student.getUserId())
        );

        tabbedPane.addTab(
                "Completed Courses",
                new CompletedCoursesPanel(student.getUserId())
        );

        tabbedPane.addChangeListener(e -> {
            java.awt.Component selected = tabbedPane.getSelectedComponent();
            if (selected instanceof MyCoursesPanel) ((MyCoursesPanel) selected).loadCourses();
            if (selected instanceof TimetablePanel) ((TimetablePanel) selected).loadData();
            if (selected instanceof RegistrationPanel) ((RegistrationPanel) selected).refreshTables();
        });
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createPlaceholderPanel(String title) {

        JPanel panel = new JPanel(new BorderLayout());

        JLabel label = new JLabel(
                title + " - Coming Soon",
                SwingConstants.CENTER
        );

        label.setFont(new Font("Arial", Font.BOLD, 18));

        panel.add(label, BorderLayout.CENTER);

        return panel;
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
            if (onLogout != null) onLogout.run();

            JOptionPane.showMessageDialog(
                    null,
                    "You have logged out successfully."
            );
        }
    }
}