package model;

import java.time.LocalDate;

public class Enrollment {

    private final String enrollmentId;
    private final Student student;
    private final Section section;
    private String status;
    private final LocalDate registrationDate;
    private LocalDate dropDate;

    public Enrollment(String enrollmentId, Student student,
                      Section section, LocalDate registrationDate) {

        if (enrollmentId == null || enrollmentId.isBlank()) {
            throw new IllegalArgumentException("Enrollment ID is required.");
        }

        if (student == null || section == null) {
            throw new IllegalArgumentException("Student and section are required.");
        }

        if (registrationDate == null) {
            throw new IllegalArgumentException("Registration date is required.");
        }

        this.enrollmentId = enrollmentId.trim();
        this.student = student;
        this.section = section;
        this.registrationDate = registrationDate;
        this.status = "ENROLLED";
        this.dropDate = null;
    }

    public String getEnrollmentId() {
        return enrollmentId;
    }

    public Student getStudent() {
        return student;
    }

    public Section getSection() {
        return section;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public LocalDate getDropDate() {
        return dropDate;
    }

    public boolean isEnrolled() {
        return status.equals("ENROLLED");
    }

    public void drop(LocalDate date) {

        if (!isEnrolled()) {
            throw new IllegalStateException("Enrollment is already dropped.");
        }

        if (date == null || date.isBefore(registrationDate)) {
            throw new IllegalArgumentException("Invalid drop date.");
        }

        this.status = "DROPPED";
        this.dropDate = date;
    }

    @Override
    public String toString() {
        return enrollmentId + " - " + status;
    }
}
