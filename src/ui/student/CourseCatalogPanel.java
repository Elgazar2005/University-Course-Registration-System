package ui.student;

import java.awt.BorderLayout;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import model.Course;
import service.CourseCatalogService;

public class CourseCatalogPanel extends JPanel {

    private CourseCatalogService courseCatalogService;
    private JTable courseTable;
    private DefaultTableModel tableModel;

    public CourseCatalogPanel() {

        courseCatalogService = new CourseCatalogService();

        setLayout(new BorderLayout(10, 10));

        JLabel titleLabel = new JLabel("Course Catalog");

        add(titleLabel, BorderLayout.NORTH);

        String[] columns = {
                "Course ID",
                "Course Code",
                "Course Title",
                "Credits",
                "Prerequisites"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        courseTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(courseTable);

        add(scrollPane, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");

        refreshButton.addActionListener(e -> loadCourses());

        add(refreshButton, BorderLayout.SOUTH);

        loadCourses();
    }

    private void loadCourses() {

        tableModel.setRowCount(0);

        try {

            List<Course> courses =
                    courseCatalogService.getAllCourses();

            for (Course course : courses) {

                List<String> prerequisiteIds =
                        courseCatalogService.getPrerequisites(
                                course.getCourseId()
                        );

                List<String> prerequisiteCodes = new ArrayList<>();

                for (String prerequisiteId : prerequisiteIds) {

                    Course prerequisite =
                            courseCatalogService.findCourseById(
                                    prerequisiteId
                            );

                    if (prerequisite != null) {
                        prerequisiteCodes.add(
                                prerequisite.getCourseCode()
                        );
                    }
                }

                String prerequisites;

                if (prerequisiteCodes.isEmpty()) {
                    prerequisites = "None";
                } else {
                    prerequisites = String.join(", ", prerequisiteCodes);
                }

                Object[] row = {
                        course.getCourseId(),
                        course.getCourseCode(),
                        course.getTitle(),
                        course.getCredits(),
                        prerequisites
                };

                tableModel.addRow(row);
            }

        } catch (IOException exception) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load courses.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            exception.printStackTrace();
        }
    }
}