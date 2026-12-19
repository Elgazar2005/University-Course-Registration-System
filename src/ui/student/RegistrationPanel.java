package ui.student;

import model.Student;
import model.Section;
import model.Enrollment;
import service.RegistrationService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.UUID;

public class RegistrationPanel extends JPanel {

    private Student student;
    private RegistrationService registrationService;
    private ArrayList<Section> sections;        

    private JTable sectionsTable;
    private JTable enrollmentsTable;

    private DefaultTableModel sectionsModel;
    private DefaultTableModel enrollmentsModel;

    private ArrayList<Enrollment> displayedEnrollments;

    public RegistrationPanel(
            Student student,
            RegistrationService registrationService,
            ArrayList<Section> sections) {

        this.student = student;
        this.registrationService = registrationService;
        this.sections = sections;

        displayedEnrollments = new ArrayList<>();

        initializeUI();
        refreshTables();
    }

    private void initializeUI() {

        setLayout(new GridLayout(2, 1, 10, 10));

        JPanel availablePanel = new JPanel();
        availablePanel.setLayout(new BorderLayout());

        JLabel availableLabel =
                new JLabel("Available Sections");

        String[] sectionColumns = {
            "Section ID",
            "Course",
            "Credits",
            "Meeting times",
            "Semester",
            "Capacity",
            "Available Seats"
        };

        sectionsModel = new DefaultTableModel(
                sectionColumns, 0);

        sectionsTable = new JTable(sectionsModel);
        sectionsTable.setDefaultEditor(Object.class, null);

        JButton registerButton =
                new JButton("Register Course");

        availablePanel.add(
                availableLabel, BorderLayout.NORTH);

        availablePanel.add(
                new JScrollPane(sectionsTable),
                BorderLayout.CENTER);

        availablePanel.add(
                registerButton, BorderLayout.SOUTH);

        JPanel registeredPanel = new JPanel();
        registeredPanel.setLayout(new BorderLayout());

        JLabel registeredLabel =
                new JLabel("My Registered Courses");

        String[] enrollmentColumns = {
            "Enrollment ID",
            "Section ID",
            "Registration Date",
            "Status"
        };

        enrollmentsModel = new DefaultTableModel(
                enrollmentColumns, 0);

        enrollmentsTable = new JTable(enrollmentsModel);
        enrollmentsTable.setDefaultEditor(Object.class, null);

        JButton dropButton = new JButton("Drop Course");

        registeredPanel.add(
                registeredLabel, BorderLayout.NORTH);

        registeredPanel.add(
                new JScrollPane(enrollmentsTable),
                BorderLayout.CENTER);

        registeredPanel.add(
                dropButton, BorderLayout.SOUTH);

        add(availablePanel);
        add(registeredPanel);

        registerButton.addActionListener(
                new java.awt.event.ActionListener() {

            @Override
            public void actionPerformed(
                    java.awt.event.ActionEvent e) {

                registerSelectedCourse();
            }
        });

        dropButton.addActionListener(
                new java.awt.event.ActionListener() {

            @Override
            public void actionPerformed(
                    java.awt.event.ActionEvent e) {

                dropSelectedCourse();
            }
        });
    }

    private String meetingTimes(Section section) {
        String text = "";
        for (model.MeetingSlot slot : section.getMeetingSlots()) text += slot.getDayOfWeek() + " " + slot.getStartTime() + "-" + slot.getEndTime() + "; ";
        return text;
    }

    private void refreshSections() {

        sectionsModel.setRowCount(0);

        for (Section section : sections) {

            Object[] row = {
                section.getSectionId(),
                section.getCourse().getCourseCode() + " - " + section.getCourse().getTitle(),
                section.getCourse().getCredits(),
                meetingTimes(section),
                section.getSemester().getSemesterName(),
                section.getCapacity(),
                registrationService.getAvailableSeats(section)
            };

            sectionsModel.addRow(row);
        }
    }

    private void refreshEnrollments() {

        enrollmentsModel.setRowCount(0);
        displayedEnrollments.clear();

        ArrayList<Enrollment> enrollments =
                registrationService
                        .getStudentEnrollments(student);

        for (Enrollment enrollment : enrollments) {

            if (enrollment.isEnrolled()) {

                displayedEnrollments.add(enrollment);

                Object[] row = {
                    enrollment.getEnrollmentId(),
                    enrollment.getSection().getSectionId(),
                    enrollment.getRegistrationDate(),
                    enrollment.getStatus()
                };

                enrollmentsModel.addRow(row);
            }
        }
    }

    public void refreshTables() {

        refreshSections();
        refreshEnrollments();
    }

    private void registerSelectedCourse() {

        int selectedRow = sectionsTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a section.");

            return;
        }

        Section section = sections.get(selectedRow);

        String enrollmentId =
                UUID.randomUUID().toString();

        try {

            registrationService.registerCourse(
                    enrollmentId, student, section);

            JOptionPane.showMessageDialog(
                    this,
                    "Registration successful!");

            refreshTables();

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void dropSelectedCourse() {

        int selectedRow =
                enrollmentsTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a registered course.");

            return;
        }

        Enrollment enrollment =
                displayedEnrollments.get(selectedRow);

        int confirmation =
                JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to drop this course?",
                    "Confirm Drop",
                    JOptionPane.YES_NO_OPTION);

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            registrationService.dropCourse(
                    student, enrollment);

            JOptionPane.showMessageDialog(
                    this,
                    "Course dropped successfully!");

            refreshTables();

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Drop Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}