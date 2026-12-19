
package ui.registrar;

import model.Course;
import service.CourseCatalogService;
import repository.csv.CSVFileManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class CourseManagementPanel extends JPanel {

    private final CourseCatalogService courseService;

    private JTextField courseIdField;
    private JTextField courseCodeField;
    private JTextField titleField;
    private JTextField creditsField;

    private JTable coursesTable;
    private DefaultTableModel tableModel;

    public CourseManagementPanel() {
        courseService = new CourseCatalogService();
        initializeUI();
        refreshTable();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        courseIdField = new JTextField();
        courseCodeField = new JTextField();
        titleField = new JTextField();
        creditsField = new JTextField();

        formPanel.add(new JLabel("Course ID:"));
        formPanel.add(courseIdField);

        formPanel.add(new JLabel("Course Code:"));
        formPanel.add(courseCodeField);

        formPanel.add(new JLabel("Course Title:"));
        formPanel.add(titleField);

        formPanel.add(new JLabel("Credits:"));
        formPanel.add(creditsField);

        JButton addButton = new JButton("Add Course");
        JButton updateButton = new JButton("Update Course");
        JButton deleteButton = new JButton("Delete Course");
        JButton refreshButton = new JButton("Refresh");
        JButton clearButton = new JButton("Clear");

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(refreshButton);
        buttonsPanel.add(clearButton);
        JButton prerequisiteButton = new JButton("Add Prerequisite");
        buttonsPanel.add(prerequisiteButton);
        prerequisiteButton.addActionListener(e -> {
            try {
                if (coursesTable.getSelectedRow() < 0) throw new IllegalArgumentException("Select a course.");
                String id = courseIdField.getText().trim();
                String required = JOptionPane.showInputDialog(this, "Prerequisite course ID:");
                if (required != null) {
                    courseService.addPrerequisite(id, required.trim());
                    JOptionPane.showMessageDialog(this, "Prerequisite added.");
                }
            } catch (Exception ex) { showError(ex.getMessage()); }
        });

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonsPanel, BorderLayout.SOUTH);

        String[] columns = {
                "Course ID",
                "Course Code",
                "Course Title",
                "Credits"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        coursesTable = new JTable(tableModel);
        coursesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Load selected course into the form
        coursesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = coursesTable.getSelectedRow();

                if (selectedRow != -1) {
                    courseIdField.setText(
                            tableModel.getValueAt(selectedRow, 0).toString()
                    );
                    courseCodeField.setText(
                            tableModel.getValueAt(selectedRow, 1).toString()
                    );
                    titleField.setText(
                            tableModel.getValueAt(selectedRow, 2).toString()
                    );
                    creditsField.setText(
                            tableModel.getValueAt(selectedRow, 3).toString()
                    );

                    // Course ID must not change because other files reference it
                    courseIdField.setEditable(false);
                }
            }
        });

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(coursesTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> addCourse());
        updateButton.addActionListener(e -> updateCourse());
        deleteButton.addActionListener(e -> deleteCourse());
        refreshButton.addActionListener(e -> refreshTable());
        clearButton.addActionListener(e -> clearFields());
    }

    private void addCourse() {
        try {
            String courseId = courseIdField.getText().trim();
            String courseCode = courseCodeField.getText().trim();
            String title = titleField.getText().trim();

            if (courseId.isEmpty() || courseCode.isEmpty()
                    || title.isEmpty() || creditsField.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("Please fill in all fields.");
            }

            int credits = Integer.parseInt(creditsField.getText().trim());

            if (credits <= 0) {
                throw new IllegalArgumentException("Credits must be greater than zero.");
            }

            List<Course> existingCourses = courseService.getAllCourses();

            for (Course existing : existingCourses) {
                if (existing.getCourseCode().equalsIgnoreCase(courseCode)) {
                    throw new IllegalArgumentException("Course code already exists.");
                }
            }

            Course course = new Course(courseId, courseCode, title, credits);
            courseService.addCourse(course);

            refreshTable();
            clearFields();

            JOptionPane.showMessageDialog(this, "Course added successfully.");

        } catch (NumberFormatException e) {
            showError("Credits must be a valid number.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (IOException e) {
            showError("Unable to save course: " + e.getMessage());
        }
    }

    private void updateCourse() {
        int selectedRow = coursesTable.getSelectedRow();

        if (selectedRow == -1) {
            showError("Please select a course to update.");
            return;
        }

        try {
            String courseId = courseIdField.getText().trim();
            String courseCode = courseCodeField.getText().trim();
            String title = titleField.getText().trim();

            if (courseCode.isEmpty() || title.isEmpty()
                    || creditsField.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("Please fill in all fields.");
            }

            int credits = Integer.parseInt(creditsField.getText().trim());

            if (credits <= 0) {
                throw new IllegalArgumentException("Credits must be greater than zero.");
            }

            List<Course> existingCourses = courseService.getAllCourses();

            for (Course existing : existingCourses) {
                if (!existing.getCourseId().equals(courseId)
                        && existing.getCourseCode().equalsIgnoreCase(courseCode)) {
                    throw new IllegalArgumentException("Course code already exists.");
                }
            }

            CSVFileManager manager = new CSVFileManager(
                    "courses.csv",
                    List.of("courseId", "courseCode", "title", "credits")
            );

            boolean updated = manager.updateRecord(
                    "courseId",
                    courseId,
                    List.of(courseId, courseCode, title, String.valueOf(credits))
            );

            if (!updated) {
                showError("Course was not found in CSV file.");
                return;
            }

            refreshTable();
            clearFields();

            JOptionPane.showMessageDialog(this, "Course updated successfully.");

        } catch (NumberFormatException e) {
            showError("Credits must be a valid number.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (IOException e) {
            showError("Unable to update course: " + e.getMessage());
        }
    }

    private void deleteCourse() {
        int selectedRow = coursesTable.getSelectedRow();

        if (selectedRow == -1) {
            showError("Please select a course to delete.");
            return;
        }

        String courseId = courseIdField.getText().trim();

        try {
            // Prevent deleting a course that is used by existing sections
            CSVFileManager sectionsManager = new CSVFileManager(
                    "sections.csv",
                    List.of("sectionId", "courseId", "semesterId", "capacity")
            );

            for (List<String> row : sectionsManager.readAll()) {
                if (row.get(1).equals(courseId)) {
                    showError("Cannot delete this course because it has sections.");
                    return;
                }
            }

            for (Course c : courseService.getAllCourses()) {
                if (courseService.getPrerequisites(c.getCourseId()).contains(courseId) || (c.getCourseId().equals(courseId) && !courseService.getPrerequisites(courseId).isEmpty())) throw new IllegalArgumentException("Course has prerequisite links.");
            }
            for (List<String> row : new CSVFileManager("completed_courses.csv", List.of("completedCourseId", "studentId", "courseId")).readAll()) {
                if (row.get(2).equals(courseId)) throw new IllegalArgumentException("Course has completion records.");
            }
            int confirmation = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete this course?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }

            CSVFileManager coursesManager = new CSVFileManager(
                    "courses.csv",
                    List.of("courseId", "courseCode", "title", "credits")
            );

            boolean deleted = coursesManager.deleteRecord("courseId", courseId);

            if (!deleted) {
                showError("Course was not found in CSV file.");
                return;
            }

            refreshTable();
            clearFields();

            JOptionPane.showMessageDialog(this, "Course deleted successfully.");

        } catch (IOException e) {
            showError("Unable to delete course: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private void refreshTable() {
        try {
            tableModel.setRowCount(0);

            List<Course> courses = courseService.getAllCourses();

            for (Course course : courses) {
                Object[] row = {
                        course.getCourseId(),
                        course.getCourseCode(),
                        course.getTitle(),
                        course.getCredits()
                };

                tableModel.addRow(row);
            }

        } catch (IOException e) {
            showError("Unable to load courses: " + e.getMessage());
        }
    }

    private void clearFields() {
        coursesTable.clearSelection();

        courseIdField.setEditable(true);

        courseIdField.setText("");
        courseCodeField.setText("");
        titleField.setText("");
        creditsField.setText("");

        courseIdField.requestFocus();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Course Management Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
