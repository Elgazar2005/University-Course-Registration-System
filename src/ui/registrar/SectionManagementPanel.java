package ui.registrar;

import model.Section;
import model.Course;
import model.Semester;
import model.Enrollment;
import service.RegistrationService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.util.ArrayList;

public class SectionManagementPanel extends JPanel {

    private ArrayList<Section> sections;
    private RegistrationService registrationService;

    private JTextField sectionIdField;
    private JTextField capacityField;

    private JComboBox<Course> courseComboBox;
    private JComboBox<Semester> semesterComboBox;

    private JTable sectionsTable;
    private DefaultTableModel tableModel;

    public SectionManagementPanel(
            ArrayList<Section> sections,
            ArrayList<Course> courses,
            ArrayList<Semester> semesters,
            RegistrationService registrationService) {

        this.sections = sections;
        this.registrationService = registrationService;

        courseComboBox = new JComboBox<>();
        semesterComboBox = new JComboBox<>();

        for (Course course : courses) {
            courseComboBox.addItem(course);
        }

        for (Semester semester : semesters) {
            semesterComboBox.addItem(semester);
        }

        initializeUI();
        refreshTable();
    }

    private void initializeUI() {

        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(
                new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(
                new GridLayout(4, 2, 10, 10));

        sectionIdField = new JTextField();
        capacityField = new JTextField();

        formPanel.add(new JLabel("Section ID:"));
        formPanel.add(sectionIdField);

        formPanel.add(new JLabel("Course:"));
        formPanel.add(courseComboBox);

        formPanel.add(new JLabel("Semester:"));
        formPanel.add(semesterComboBox);

        formPanel.add(new JLabel("Capacity:"));
        formPanel.add(capacityField);

        JButton addButton = new JButton("Add Section");
        JButton updateButton = new JButton("Update Capacity");
        JButton deleteButton = new JButton("Delete Section");

        JPanel buttonsPanel = new JPanel(
                new GridLayout(1, 3, 10, 10));

        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);

        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonsPanel, BorderLayout.SOUTH);

        String[] columns = {
            "Section ID",
            "Course",
            "Semester",
            "Capacity",
            "Enrolled",
            "Available Seats"
        };

        tableModel = new DefaultTableModel(columns, 0);

        sectionsTable = new JTable(tableModel);

        sectionsTable.setDefaultEditor(Object.class, null);

        add(topPanel, BorderLayout.NORTH);

        add(new JScrollPane(sectionsTable),
                BorderLayout.CENTER);

        addButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                addSection();
            }
        });

        updateButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                updateSection();
            }
        });

        deleteButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                deleteSection();
            }
        });
    }

    public void refreshTable() {

        tableModel.setRowCount(0);

        for (Section section : sections) {

            Object[] row = {
                section.getSectionId(),
                section.getCourse(),
                section.getSemester().getSemesterName(),
                section.getCapacity(),
                registrationService
                        .countEnrolledStudents(section),
                registrationService
                        .getAvailableSeats(section)
            };

            tableModel.addRow(row);
        }
    }

    private void addSection() {

        try {

            String sectionId =
                    sectionIdField.getText().trim();

            Course course =
                    (Course) courseComboBox.getSelectedItem();

            Semester semester =
                    (Semester) semesterComboBox.getSelectedItem();

            int capacity = Integer.parseInt(
                    capacityField.getText().trim());

            if (sectionId.isEmpty()) {

                throw new IllegalArgumentException(
                        "Section ID is required.");
            }

            if (course == null || semester == null) {

                throw new IllegalArgumentException(
                        "Course and semester are required.");
            }

            if (capacity <= 0) {

                throw new IllegalArgumentException(
                        "Capacity must be greater than zero.");
            }

            for (Section section : sections) {

                if (section.getSectionId().equals(sectionId)) {

                    throw new IllegalArgumentException(
                            "Section ID already exists.");
                }
            }

            Section section = new Section(
                    sectionId, course, semester, capacity);

            sections.add(section);

            refreshTable();
            clearFields();

            JOptionPane.showMessageDialog(
                    this, "Section added successfully.");

        } catch (NumberFormatException e) {

            showError("Capacity must be a valid number.");

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());
        }
    }

    private void updateSection() {

        int selectedRow = sectionsTable.getSelectedRow();

        if (selectedRow == -1) {

            showError("Please select a section.");

            return;
        }

        Section section = sections.get(selectedRow);

        try {

            int newCapacity = Integer.parseInt(
                    capacityField.getText().trim());

            int enrolledStudents =
                    registrationService
                            .countEnrolledStudents(section);

            if (newCapacity <= 0) {

                throw new IllegalArgumentException(
                        "Capacity must be greater than zero.");
            }

            if (newCapacity < enrolledStudents) {

                throw new IllegalArgumentException(
                        "Capacity cannot be less than enrolled students.");
            }

            section.setCapacity(newCapacity);

            refreshTable();
            clearFields();

            JOptionPane.showMessageDialog(
                    this, "Section updated successfully.");

        } catch (NumberFormatException e) {

            showError("Capacity must be a valid number.");

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());
        }
    }

    private void deleteSection() {

        int selectedRow = sectionsTable.getSelectedRow();

        if (selectedRow == -1) {

            showError("Please select a section.");

            return;
        }

        Section section = sections.get(selectedRow);

        for (Enrollment enrollment :
                registrationService.getAllEnrollments()) {

            if (enrollment.getSection().getSectionId()
                    .equals(section.getSectionId())) {

                showError(
                        "Cannot delete a section with enrollment records.");

                return;
            }
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this section?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {

            sections.remove(section);

            refreshTable();
            clearFields();

            JOptionPane.showMessageDialog(
                    this, "Section deleted successfully.");
        }
    }

    private void clearFields() {

        sectionIdField.setText("");
        capacityField.setText("");
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Section Management Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
