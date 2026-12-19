
package ui.registrar;

import model.Registrar;

import javax.swing.*;
import java.awt.*;

public class RegistrarDashboard extends JFrame {

    private final Registrar registrar;
    private final Runnable onLogout;

    public RegistrarDashboard(
            Registrar registrar,
            Runnable onLogout) {

        this.registrar = registrar;
        this.onLogout = onLogout;

        initializeUI();
    }

    private void initializeUI() {

        setTitle("Registrar Dashboard");
        setSize(1000, 650);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Main layout
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());

        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        JLabel titleLabel = new JLabel(
                "University Course Registration System"
        );

        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));

        // Welcome message
        JLabel welcomeLabel = new JLabel(
                "Welcome, " + registrar.getFullName()
        );

        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        // Logout button
        JButton logoutButton = new JButton("Logout");

        logoutButton.addActionListener(e -> handleLogout());

        // Right side header
        JPanel rightPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 15, 0)
        );

        rightPanel.add(welcomeLabel);
        rightPanel.add(logoutButton);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Dashboard tabs
        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab(
                "Courses",
                new CourseManagementPanel()
        );

        tabbedPane.addTab(
                "Sections",
                createPlaceholderPanel("Section Management")
        );

        tabbedPane.addTab(
                "Semesters",
                new SemesterManagementPanel()
        );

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
}
