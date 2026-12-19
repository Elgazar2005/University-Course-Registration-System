package ui.registrar;

import java.awt.Component;
import model.Section;
import model.Course;
import model.Semester;
import repository.csv.CSVFileManager;
import model.Enrollment;
import service.RegistrationService;
import java.io.IOException;
import java.util.List;
import model.MeetingSlot;
import service.TimetableService;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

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

courseComboBox.setRenderer(new DefaultListCellRenderer() {

    @Override
    public Component getListCellRendererComponent(
            JList<?> list,
            Object value,
            int index,
            boolean isSelected,
            boolean cellHasFocus) {

        super.getListCellRendererComponent(
                list, value, index, isSelected, cellHasFocus
        );

        if (value instanceof Course) {
            Course course = (Course) value;

            setText(
                    course.getCourseCode()
                    + " - "
                    + course.getTitle()
            );
        }

        return this;
    }
});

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
        JButton meetingTimesButton = new JButton("Manage Meeting Times");

        JPanel buttonsPanel = new JPanel(
                new GridLayout(1, 4, 10, 10));

        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(meetingTimesButton);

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

meetingTimesButton.addActionListener(e -> manageMeetingTimes());}

    public void refreshTable() {

        tableModel.setRowCount(0);

        for (Section section : sections) {

            Object[] row = {
                section.getSectionId(),
                section.getCourse().getCourseCode()
        + " - "
        + section.getCourse().getTitle(),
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

        // Save Section to CSV
        CSVFileManager manager = new CSVFileManager(
                "sections.csv",
                List.of("sectionId", "courseId",
                        "semesterId", "capacity")
        );

        manager.append(List.of(
                sectionId,
                course.getCourseId(),
                semester.getSemesterId(),
                String.valueOf(capacity)
        ));

        // Update in-memory list after successful saving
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

    } catch (IOException e) {

        showError("Failed to save section to CSV: "
                + e.getMessage());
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
                registrationService.countEnrolledStudents(section);

        if (newCapacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero.");
        }

        if (newCapacity < enrolledStudents) {
            throw new IllegalArgumentException(
                    "Capacity cannot be less than enrolled students.");
        }

        CSVFileManager manager = new CSVFileManager(
                "sections.csv",
                List.of("sectionId", "courseId",
                        "semesterId", "capacity")
        );

        boolean updated = manager.updateRecord(
                "sectionId",
                section.getSectionId(),
                List.of(
                        section.getSectionId(),
                        section.getCourse().getCourseId(),
                        section.getSemester().getSemesterId(),
                        String.valueOf(newCapacity)
                )
        );

        if (!updated) {
            showError("Section was not found in CSV file.");
            return;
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

    } catch (IOException e) {

        showError("Failed to update section in CSV: "
                + e.getMessage());
    }
}


private void deleteSection() {
    int selectedRow = sectionsTable.getSelectedRow();

    if (selectedRow == -1) {
        showError("Please select a section.");
        return;
    }

    Section section = sections.get(selectedRow);

    // Prevent deleting sections that have enrollment records
    for (Enrollment enrollment : registrationService.getAllEnrollments()) {
        if (enrollment.getSection().getSectionId()
                .equals(section.getSectionId())) {

            showError("Cannot delete a section with enrollment records.");
            return;
        }
    }

    int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this section?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
    );

    if (confirmation == JOptionPane.YES_OPTION) {
        try {
            CSVFileManager manager = new CSVFileManager(
                    "sections.csv",
                    List.of("sectionId", "courseId", "semesterId", "capacity")
            );

            if (!new TimetableService().getSlotsForSection(section.getSectionId()).isEmpty()) {
                showError("Remove meeting times before deleting this section.");
                return;
            }
            boolean deleted = manager.deleteRecord(
                    "sectionId",
                    section.getSectionId()
            );

            if (!deleted) {
                showError("Section was not found in CSV file.");
                return;
            }

            sections.remove(section);

            refreshTable();
            clearFields();

            JOptionPane.showMessageDialog(
                    this,
                    "Section deleted successfully."
            );

        } catch (IOException e) {
            showError("Failed to delete section from CSV: " + e.getMessage());

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }
}
    
private void manageMeetingTimes() {

    int selectedRow = sectionsTable.getSelectedRow();

    if (selectedRow == -1) {
        showError("Please select a section first.");
        return;
    }

    Section section = sections.get(
            sectionsTable.convertRowIndexToModel(selectedRow)
    );

    try {

        TimetableService timetableService = new TimetableService();

        JDialog dialog = new JDialog(
                (java.awt.Frame) SwingUtilities.getWindowAncestor(this),
                "Meeting Times - " + section.getSectionId(),
                true
        );

        dialog.setLayout(new BorderLayout(10, 10));

        DefaultTableModel meetingModel = new DefaultTableModel(
                new String[]{"Day", "Start Time", "End Time"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable meetingTable = new JTable(meetingModel);
        meetingTable.setRowHeight(25);

        Runnable refreshMeetings = () -> {

            meetingModel.setRowCount(0);

            try {
                for (MeetingSlot slot :
                        timetableService.getSlotsForSection(
                                section.getSectionId())) {

                    meetingModel.addRow(new Object[]{
                            slot.getDayOfWeek(),
                            slot.getStartTime(),
                            slot.getEndTime()
                    });
                }

            } catch (IOException ex) {
                showError("Unable to load meeting times: " + ex.getMessage());
            }
        };

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        JComboBox<DayOfWeek> dayComboBox =
                new JComboBox<>(DayOfWeek.values());

        JSpinner startTimeSpinner = new JSpinner(
                new SpinnerDateModel()
        );

        JSpinner endTimeSpinner = new JSpinner(
                new SpinnerDateModel()
        );

        startTimeSpinner.setEditor(
                new JSpinner.DateEditor(startTimeSpinner, "HH:mm")
        );

        endTimeSpinner.setEditor(
                new JSpinner.DateEditor(endTimeSpinner, "HH:mm")
        );

        formPanel.add(new JLabel("Day:"));
        formPanel.add(dayComboBox);

        formPanel.add(new JLabel("Start Time:"));
        formPanel.add(startTimeSpinner);

        formPanel.add(new JLabel("End Time:"));
        formPanel.add(endTimeSpinner);

        JButton addMeetingButton = new JButton("Add Meeting");
        JButton closeButton = new JButton("Close");

        JPanel buttonsPanel = new JPanel(new GridLayout(1, 2, 10, 10));

        buttonsPanel.add(addMeetingButton);
        JButton removeMeetingButton = new JButton("Remove Meeting");
        buttonsPanel.add(removeMeetingButton);
        removeMeetingButton.addActionListener(e -> {
            try {
                int row = meetingTable.getSelectedRow();
                if (row < 0) throw new IllegalArgumentException("Select a meeting.");
                if (registrationService.countEnrolledStudents(section) > 0) throw new IllegalArgumentException("Cannot change meetings while students are enrolled.");
                MeetingSlot slot = timetableService.getSlotsForSection(section.getSectionId()).get(row);
                timetableService.removeMeetingSlot(slot.getMeetingSlotId());
                section.removeMeetingSlot(slot.getMeetingSlotId());
                refreshMeetings.run();
            } catch (Exception ex) { showError(ex.getMessage()); }
        });
        buttonsPanel.add(closeButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonsPanel, BorderLayout.SOUTH);

        dialog.add(topPanel, BorderLayout.NORTH);
        dialog.add(new JScrollPane(meetingTable), BorderLayout.CENTER);

        addMeetingButton.addActionListener(e -> {

            try {

                DayOfWeek day =
                        (DayOfWeek) dayComboBox.getSelectedItem();

                SimpleDateFormat formatter =
                        new SimpleDateFormat("HH:mm");

                LocalTime startTime = LocalTime.parse(
                        formatter.format((Date) startTimeSpinner.getValue())
                );

                LocalTime endTime = LocalTime.parse(
                        formatter.format((Date) endTimeSpinner.getValue())
                );

                MeetingSlot slot = new MeetingSlot(
                        UUID.randomUUID().toString(),
                        section.getSectionId(),
                        day,
                        startTime,
                        endTime
                );

                for (Enrollment enrollment : registrationService.getAllEnrollments()) {
                    if (enrollment.isEnrolled() && enrollment.getSection().getSectionId().equals(section.getSectionId())) {
                        throw new IllegalArgumentException("Cannot change meeting times while students are enrolled.");
                    }
                }
                timetableService.addMeetingSlot(slot);
                section.addMeetingSlot(slot);

                refreshMeetings.run();

                JOptionPane.showMessageDialog(
                        dialog,
                        "Meeting time added successfully."
                );

            } catch (IllegalArgumentException ex) {

                JOptionPane.showMessageDialog(
                        dialog,
                        ex.getMessage(),
                        "Invalid Meeting Time",
                        JOptionPane.ERROR_MESSAGE
                );

            } catch (IOException ex) {

                JOptionPane.showMessageDialog(
                        dialog,
                        "Failed to save meeting time: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        closeButton.addActionListener(e -> dialog.dispose());

        refreshMeetings.run();

        dialog.setSize(550, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

    } catch (IOException ex) {

        showError("Unable to initialize timetable service: "
                + ex.getMessage());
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