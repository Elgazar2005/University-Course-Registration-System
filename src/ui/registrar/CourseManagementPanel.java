
package ui.registrar;

import javax.swing.*;
import java.awt.*;

public class CourseManagementPanel extends JPanel {

    public CourseManagementPanel() {

        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel(
                "Course Management - Coming Soon",
                SwingConstants.CENTER
        );

        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        add(titleLabel, BorderLayout.CENTER);
    }
}
