
package ui.student;

import java.awt.BorderLayout;
import java.io.IOException;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import model.Course;
import model.CompletedCourse;

import service.CourseCatalogService;

public class CompletedCoursesPanel extends JPanel {

    private final String studentId;
    private final CourseCatalogService courseCatalogService;
    private final DefaultTableModel tableModel;

    public CompletedCoursesPanel(String studentId) {

        this.studentId = studentId;
        this.courseCatalogService = new CourseCatalogService();

        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Completed Courses");
        add(title, BorderLayout.NORTH);

        String[] columns = {
                "Course Code",
                "Course Name",
                "Credits"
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
        refreshButton.addActionListener(e -> loadCompletedCourses());

        add(refreshButton, BorderLayout.SOUTH);

        loadCompletedCourses();
    }

    private void loadCompletedCourses() {

        tableModel.setRowCount(0);

        try {

            List<CompletedCourse> completedCourses =
                    courseCatalogService.getCompletedCourses(studentId);

            for (CompletedCourse completedCourse : completedCourses) {

                Course course = courseCatalogService.findCourseById(
                        completedCourse.getCourseId()
                );

                if (course == null) {
                    continue;
                }

                Object[] row = {
                        course.getCourseCode(),
                        course.getTitle(),
                        course.getCredits()
                };

                tableModel.addRow(row);
            }

            if (tableModel.getRowCount() == 0) {
                tableModel.addRow(new Object[]{
                        "No completed courses", "", ""
                });
            }

        } catch (IOException exception) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load completed courses.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            exception.printStackTrace();
        }
    }
}
