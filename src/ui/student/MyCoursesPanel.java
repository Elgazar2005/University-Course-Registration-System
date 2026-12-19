
package ui.student;

import java.awt.BorderLayout;
import java.io.IOException;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import model.Student;
import model.Enrollment;
import model.Section;
import model.Course;
import model.Semester;

import service.RegistrationService;

public class MyCoursesPanel extends JPanel {

    private final Student student;
    private final RegistrationService registrationService;
    private final DefaultTableModel tableModel;

    public MyCoursesPanel(
            Student student,
            RegistrationService registrationService) {

        this.student = student;
        this.registrationService = registrationService;

        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("My Registered Courses");
        add(title, BorderLayout.NORTH);

        String[] columns = {
                "Course Code",
                "Course Name",
                "Section",
                "Semester",
                "Credits",
                "Registration Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(25);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadCourses());

        add(refreshButton, BorderLayout.SOUTH);

        loadCourses();
    }

    private void loadCourses() {

        tableModel.setRowCount(0);

        try {

            ArrayList<Enrollment> enrollments =
                    registrationService.getStudentEnrollments(student);

            for (Enrollment enrollment : enrollments) {

                if (!enrollment.isEnrolled()) {
                    continue;
                }

                Section section = enrollment.getSection();
                Course course = section.getCourse();
                Semester semester = section.getSemester();

                Object[] row = {
                        course.getCourseCode(),
                        course.getTitle(),
                        section.getSectionId(),
                        semester.getSemesterName(),
                        course.getCredits(),
                        enrollment.getRegistrationDate()
                };

                tableModel.addRow(row);
            }

            if (tableModel.getRowCount() == 0) {
                tableModel.addRow(new Object[]{
                        "No registered courses", "", "", "", "", ""
                });
            }

        } catch (Exception exception) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load registered courses: "
                            + exception.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
