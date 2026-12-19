
package ui.registrar;

import service.AuthenticationService;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class StudentAccountPanel extends JPanel {

    private final AuthenticationService authenticationService;

    private JTextField studentIdField;
    private JTextField fullNameField;
    private JTextField emailField;

    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    private JButton createButton;
    private JButton clearButton;

    public StudentAccountPanel(
            AuthenticationService authenticationService) {

        this.authenticationService = authenticationService;

        initializeUI();
    }

    private void initializeUI() {

        setLayout(new GridBagLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());

        formPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(
                                "Create Student Account"
                        ),
                        BorderFactory.createEmptyBorder(
                                20, 25, 20, 25
                        )
                )
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(10, 8, 10, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JLabel titleLabel = new JLabel("Student Account Information");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1;

        studentIdField = new JTextField(20);
        fullNameField = new JTextField(20);
        emailField = new JTextField(20);

        passwordField = new JPasswordField(20);
        confirmPasswordField = new JPasswordField(20);

        addField(formPanel, gbc, "Student ID:", studentIdField, 1);
        addField(formPanel, gbc, "Full Name:", fullNameField, 2);
        addField(formPanel, gbc, "Email:", emailField, 3);
        addField(formPanel, gbc, "Password:", passwordField, 4);
        addField(formPanel, gbc, "Confirm Password:",
                confirmPasswordField, 5);

        createButton = new JButton("Create Account");
        clearButton = new JButton("Clear");

        createButton.addActionListener(e -> handleCreateAccount());
        clearButton.addActionListener(e -> clearFields());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(createButton);
        buttonPanel.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;

        formPanel.add(buttonPanel, gbc);

        add(formPanel);
    }

    private void addField(
            JPanel panel,
            GridBagConstraints gbc,
            String label,
            JComponent field,
            int row) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;

        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        panel.add(field, gbc);
    }

    private void handleCreateAccount() {

        String studentId = studentIdField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();

        char[] passwordCharacters = passwordField.getPassword();
        char[] confirmCharacters = confirmPasswordField.getPassword();

        String password = new String(passwordCharacters);
        String confirmPassword = new String(confirmCharacters);

        java.util.Arrays.fill(passwordCharacters, '\0');
        java.util.Arrays.fill(confirmCharacters, '\0');

        createButton.setEnabled(false);

        try {

            authenticationService.createStudentAccount(
                    studentId,
                    fullName,
                    email,
                    password,
                    confirmPassword
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Student account created successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearFields();

        } catch (IllegalArgumentException exception) {

            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Invalid Data",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (IOException exception) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to save student account.\n"
                            + exception.getMessage(),
                    "System Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {
            password = null;
            confirmPassword = null;
            createButton.setEnabled(true);
        }
    }

    private void clearFields() {

        studentIdField.setText("");
        fullNameField.setText("");
        emailField.setText("");

        passwordField.setText("");
        confirmPasswordField.setText("");

        studentIdField.requestFocus();
    }
}
