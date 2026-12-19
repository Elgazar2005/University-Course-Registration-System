package ui.student;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;

import model.Student;

public class StudentDashboard extends JFrame {

    private Student student;

    public StudentDashboard(Student student) {

        this.student = student;

        setTitle("Student Dashboard");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JLabel welcomeLabel = new JLabel(
                "Welcome, " + student.getFullName()
        );

        topPanel.add(welcomeLabel);

        JButton logoutButton = new JButton("Logout");
        topPanel.add(logoutButton);

        add(topPanel, BorderLayout.NORTH);

        CourseCatalogPanel catalogPanel = new CourseCatalogPanel();

        add(catalogPanel, BorderLayout.CENTER);

        logoutButton.addActionListener(e -> {

            dispose();

            JOptionPane.showMessageDialog(
                    null,
                    "You have logged out successfully."
            );
        });
    }
}