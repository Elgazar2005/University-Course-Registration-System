package service;

import model.Student;
import model.Section;
import model.Enrollment;
import model.MeetingSlot;

import repository.EnrollmentRepository;
import java.io.IOException;

import java.util.ArrayList;
import java.time.LocalDate;

public class RegistrationService {

    private ArrayList<Enrollment> enrollments;
    public static final int MAX_CREDITS = 18;
    private EnrollmentRepository enrollmentRepository;

    public RegistrationService() {
        this.enrollments = new ArrayList<>();
        this.enrollmentRepository = new EnrollmentRepository();
    }
    public void initialize(ArrayList<Section> sections)
        throws IOException {

    enrollmentRepository.initialize();

    enrollments = enrollmentRepository.findAll(sections);
}

    public int countEnrolledStudents(Section section) {

        int count = 0;

        for (Enrollment enrollment : enrollments) {

            if (enrollment.isEnrolled()
                    && enrollment.getSection().getSectionId()
                    .equals(section.getSectionId())) {

                count++;
            }
        }

        return count;
    }

    public int getAvailableSeats(Section section) {

        return section.getCapacity()
                - countEnrolledStudents(section);
    }

    public boolean isAlreadyRegistered(Student student,
                                       Section section) {

        for (Enrollment enrollment : enrollments) {

            if (enrollment.isEnrolled()
                    && enrollment.getStudent().getUserId().equals(student.getUserId())
                    && enrollment.getSection().getCourse().getCourseId().equals(section.getCourse().getCourseId())
                    && enrollment.getSection().getSemester().getSemesterId().equals(section.getSemester().getSemesterId())) {

                return true;
            }
        }

        return false;
    }

    public boolean hasTimeConflict(Student student,
                                   Section section) {

        for (Enrollment enrollment : enrollments) {

            if (enrollment.isEnrolled()
                    && enrollment.getStudent().getUserId().equals(student.getUserId())
                    && enrollment.getSection().getSemester()
                    .getSemesterId().equals(
                    section.getSemester().getSemesterId())) {

                Section registeredSection = enrollment.getSection();

                for (MeetingSlot oldSlot :
                        registeredSection.getMeetingSlots()) {

                    for (MeetingSlot newSlot :
                            section.getMeetingSlots()) {

                        if (oldSlot.overlaps(newSlot)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public synchronized Enrollment registerCourse(String enrollmentId,
                                     Student student,
                                     Section section) {

        LocalDate today = LocalDate.now();

        if (student == null || section == null) {
            throw new IllegalArgumentException(
                    "Student and section are required.");
        }

        if (!section.getSemester().isRegistrationOpen(today)) {
            throw new IllegalStateException(
                    "Registration period is closed.");
        }

        if (getAvailableSeats(section) <= 0) {
            throw new IllegalStateException(
                    "Section is full.");
        }

        if (isAlreadyRegistered(student, section)) {
            throw new IllegalStateException(
                    "Course is already registered in this semester.");
        }

        try {
            CourseCatalogService catalog = new CourseCatalogService();
            for (String required : catalog.getPrerequisites(section.getCourse().getCourseId())) {
                boolean passed = false;
                for (model.CompletedCourse completed : catalog.getCompletedCourses(student.getUserId())) {
                    if (completed.getCourseId().equals(required)) passed = true;
                }
                if (!passed) throw new IllegalStateException("Missing prerequisite: " + required);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to check prerequisites.", e);
        }
        int credits = section.getCourse().getCredits();
        for (Enrollment existing : getStudentEnrollments(student)) {
            if (existing.isEnrolled() && existing.getSection().getSemester().getSemesterId().equals(section.getSemester().getSemesterId())) {
                credits += existing.getSection().getCourse().getCredits();
            }
        }
        if (credits > MAX_CREDITS) throw new IllegalStateException("Maximum semester credits exceeded (" + MAX_CREDITS + ").");
        if (hasTimeConflict(student, section)) {
            throw new IllegalStateException(
                    "Timetable conflict detected.");
        }

        Enrollment enrollment = new Enrollment(
                enrollmentId, student, section, today);

        for (Enrollment existing : enrollments) {

            if (existing.getEnrollmentId()
                    .equals(enrollment.getEnrollmentId())) {

                throw new IllegalArgumentException(
                        "Enrollment ID already exists.");
            }
        }

try {
    enrollmentRepository.save(enrollment);
    enrollments.add(enrollment);

} catch (IOException e) {
    throw new IllegalStateException(
            "Unable to save enrollment.", e
    );
}

return enrollment;
    }

    public synchronized void dropCourse(Student student,
                           Enrollment enrollment) {

        LocalDate today = LocalDate.now();

        if (student == null || enrollment == null) {
            throw new IllegalArgumentException(
                    "Student and enrollment are required.");
        }

        if (!enrollments.contains(enrollment)
                || !enrollment.getStudent().getUserId().equals(student.getUserId())) {

            throw new IllegalArgumentException(
                    "Invalid enrollment.");
        }

        if (today.isAfter(enrollment.getSection()
                .getSemester().getDropDeadline())) {

            throw new IllegalStateException(
                    "Drop deadline has passed.");
        }

        Enrollment updated = new Enrollment(enrollment.getEnrollmentId(), enrollment.getStudent(), enrollment.getSection(), enrollment.getRegistrationDate());
    if (!enrollment.isEnrolled()) throw new IllegalStateException("Enrollment is already dropped.");
    updated.drop(today);
try {
    enrollmentRepository.update(updated);
    enrollment.drop(today);

} catch (IOException e) {
    throw new IllegalStateException(
            "Unable to update enrollment.", e
    );
}
    }

    public ArrayList<Enrollment> getStudentEnrollments(
            Student student) {

        ArrayList<Enrollment> result = new ArrayList<>();

        for (Enrollment enrollment : enrollments) {

            if (enrollment.getStudent().getUserId().equals(student.getUserId())) {
                result.add(enrollment);
            }
        }

        return result;
    }

    public ArrayList<Enrollment> getAllEnrollments() {

        return new ArrayList<>(enrollments);
    }
}