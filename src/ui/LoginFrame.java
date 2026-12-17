
package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.util.Optional;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import model.User;
import service.AuthenticationService;

public class LoginFrame extends JFrame {

    private final AuthenticationService authenticationService;
    private final Consumer<User> onLoginSuccess;

    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel messageLabel;

    public LoginFrame(
            AuthenticationService authenticationService,
            Consumer<User> onLoginSuccess) {

        this.authenticationService = authenticationService;
        this.onLoginSuccess = onLoginSuccess;

        initializeUI();
    }

    // Build the login window.
    private void initializeUI() {

        setTitle("University Course Registration System");
        setSize(450, 400);
        setMinimumSize(new Dimension(400, 350));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(
                25, 35, 25, 35));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JLabel titleLabel = new JLabel(
                "University Course Registration System",
                SwingConstants.CENTER);

        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1;

        // Email field.
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("Email:"), gbc);

        emailField = new JTextField();
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(emailField, gbc);

        // Password field.
        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(new JLabel("Password:"), gbc);

        passwordField = new JPasswordField();
        gbc.gridx = 0;
        gbc.gridy = 4;
        mainPanel.add(passwordField, gbc);

        // Login button.
        loginButton = new JButton("Sign In");
        loginButton.addActionListener(e -> handleLogin());

        gbc.gridx = 0;
        gbc.gridy = 5;
        mainPanel.add(loginButton, gbc);

        // Message label.
        messageLabel = new JLabel(" ");
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 6;
        mainPanel.add(messageLabel, gbc);

        setLayout(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);

        getRootPane().setDefaultButton(loginButton);
    }

    // Handle the login action.
    private void handleLogin() {

        String email = emailField.getText().trim();
        char[] passwordCharacters = passwordField.getPassword();

        if (email.isBlank() || passwordCharacters.length == 0) {
            messageLabel.setText("Please enter your email and password.");
            java.util.Arrays.fill(passwordCharacters, '\0');
            return;
        }

        String password = new String(passwordCharacters);
        java.util.Arrays.fill(passwordCharacters, '\0');

        loginButton.setEnabled(false);
        messageLabel.setText("Signing in...");

        try {

            Optional<User> result =
                    authenticationService.login(email, password);

            if (result.isPresent()) {

                User user = result.get();

                JOptionPane.showMessageDialog(
                        this,
                        "Welcome, " + user.getFullName() + "!",
                        "Login Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dispose();

                if (onLoginSuccess != null) {
                    onLoginSuccess.accept(user);
                }

            } else {

                messageLabel.setText(" ");
                JOptionPane.showMessageDialog(
                        this,
                        "Invalid email or password.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );

                passwordField.setText("");
                loginButton.setEnabled(true);
            }

        } catch (IOException exception) {

            loginButton.setEnabled(true);

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to access user data.",
                    "System Error",
                    JOptionPane.ERROR_MESSAGE
            );

            exception.printStackTrace();

        } finally {
            password = null;
        }
    }
}
