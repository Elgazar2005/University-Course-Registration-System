
package repository;

import model.Student;
import model.User;
import model.Section;
import model.Enrollment;

import repository.csv.CSVFileManager;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EnrollmentRepository {

    private final CSVFileManager fileManager;
    private final UserRepository userRepository;

    public EnrollmentRepository() {

        fileManager = new CSVFileManager(
                "enrollments.csv",
                List.of(
                        "enrollmentId",
                        "studentId",
                        "sectionId",
                        "status",
                        "registrationDate",
                        "dropDate"
                )
        );

        userRepository = new UserRepository();
    }

    public void initialize() throws IOException {

        fileManager.initialize();
        userRepository.initialize();
    }

    public void save(Enrollment enrollment)
            throws IOException {

        if (enrollment == null) {

            throw new IllegalArgumentException(
                    "Enrollment is required.");
        }

        for (List<String> record : fileManager.readAll()) {

            if (record.get(0).equals(
                    enrollment.getEnrollmentId())) {

                throw new IllegalArgumentException(
                        "Enrollment ID already exists.");
            }
        }

        fileManager.append(toRecord(enrollment));
    }

    private List<String> toRecord(Enrollment enrollment) {

        String dropDate = "";

        if (enrollment.getDropDate() != null) {

            dropDate = enrollment.getDropDate().toString();
        }

        return List.of(
                enrollment.getEnrollmentId(),
                enrollment.getStudent().getUserId(),
                enrollment.getSection().getSectionId(),
                enrollment.getStatus(),
                enrollment.getRegistrationDate().toString(),
                dropDate
        );
    }


    public ArrayList<Enrollment> findAll(
            ArrayList<Section> sections) throws IOException {

        ArrayList<Enrollment> enrollments =
                new ArrayList<>();

        for (List<String> record : fileManager.readAll()) {

            Enrollment enrollment =
                    mapToEnrollment(record, sections);

            for (Enrollment existing : enrollments) {

                if (existing.getEnrollmentId().equals(
                        enrollment.getEnrollmentId())) {

                    throw new IOException(
                            "Duplicate enrollment ID.");
                }
            }

            enrollments.add(enrollment);
        }

        return enrollments;
    }

    private Enrollment mapToEnrollment(
            List<String> record,
            ArrayList<Section> sections) throws IOException {

        String enrollmentId = record.get(0);
        String studentId = record.get(1);
        String sectionId = record.get(2);
        String status = record.get(3);

        Optional<User> user =
                userRepository.findById(studentId);

        if (user.isEmpty()
                || !(user.get() instanceof Student)) {

            throw new IOException(
                    "Student not found: " + studentId);
        }

        Student student = (Student) user.get();

        Section section = findSection(sectionId, sections);

        try {

            LocalDate registrationDate =
                    LocalDate.parse(record.get(4));

            Enrollment enrollment = new Enrollment(
                    enrollmentId,
                    student,
                    section,
                    registrationDate
            );

            if (status.equals("DROPPED")) {

                LocalDate dropDate =
                        LocalDate.parse(record.get(5));

                enrollment.drop(dropDate);

            } else if (!status.equals("ENROLLED")
                    || !record.get(5).isEmpty()) {

                throw new IOException(
                        "Invalid enrollment status or drop date.");
            }

            return enrollment;

        } catch (RuntimeException e) {

            throw new IOException(
                    "Invalid enrollment: " + enrollmentId, e);
        }
    }

    private Section findSection(
            String sectionId,
            ArrayList<Section> sections) throws IOException {

        for (Section section : sections) {

            if (section.getSectionId().equals(sectionId)) {

                return section;
            }
        }

        throw new IOException(
                "Section not found: " + sectionId);
    }
    public void update(Enrollment enrollment) throws IOException {

    if (enrollment == null) {
        throw new IllegalArgumentException(
                "Enrollment is required."
        );
    }

    boolean updated = fileManager.updateRecord(
            "enrollmentId",
            enrollment.getEnrollmentId(),
            toRecord(enrollment)
    );

    if (!updated) {
        throw new IllegalArgumentException(
                "Enrollment not found."
        );
    }
}
}
