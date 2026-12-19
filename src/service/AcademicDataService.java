
package service;

import model.Course;
import model.Semester;
import model.Section;

import repository.csv.CSVFileManager;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AcademicDataService {

    private final CourseCatalogService courseService;

    private ArrayList<Course> courses;
    private ArrayList<Semester> semesters;
    private ArrayList<Section> sections;

    public AcademicDataService() {

        courseService = new CourseCatalogService();

        courses = new ArrayList<>();
        semesters = new ArrayList<>();
        sections = new ArrayList<>();
    }

    public void initialize() throws IOException {

        courses = new ArrayList<>(
                courseService.getAllCourses()
        );

        semesters = loadSemesters();
        sections = loadSections();
    }

    private ArrayList<Semester> loadSemesters()
            throws IOException {

        ArrayList<Semester> result = new ArrayList<>();

        CSVFileManager manager = new CSVFileManager(
                "semesters.csv",
                List.of(
                        "semesterId",
                        "semesterName",
                        "startDate",
                        "endDate",
                        "registrationStartDate",
                        "registrationEndDate",
                        "dropDeadline"
                )
        );

        for (List<String> row : manager.readAll()) {

            Semester semester = new Semester(
                    row.get(0),
                    row.get(1),
                    LocalDate.parse(row.get(2)),
                    LocalDate.parse(row.get(3)),
                    LocalDate.parse(row.get(4)),
                    LocalDate.parse(row.get(5)),
                    LocalDate.parse(row.get(6))
            );

            result.add(semester);
        }

        return result;
    }

    private ArrayList<Section> loadSections()
            throws IOException {

        ArrayList<Section> result = new ArrayList<>();

        CSVFileManager manager = new CSVFileManager(
                "sections.csv",
                List.of(
                        "sectionId",
                        "courseId",
                        "semesterId",
                        "capacity"
                )
        );

        for (List<String> row : manager.readAll()) {

            String sectionId = row.get(0);
            String courseId = row.get(1);
            String semesterId = row.get(2);
            int capacity = Integer.parseInt(row.get(3));

            Course course = courses.stream()
                    .filter(c -> c.getCourseId().equals(courseId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Course not found: " + courseId
                    ));

            Semester semester = semesters.stream()
                    .filter(s -> s.getSemesterId().equals(semesterId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Semester not found: " + semesterId
                    ));

            Section section = new Section(
                    sectionId,
                    course,
                    semester,
                    capacity
            );

            for (model.MeetingSlot slot : new TimetableService().getSlotsForSection(sectionId)) {
                section.addMeetingSlot(slot);
            }
            result.add(section);
        }

        return result;
    }

    public ArrayList<Course> getCourses() {
        return courses;
    }

    public ArrayList<Semester> getSemesters() {
        return semesters;
    }

    public ArrayList<Section> getSections() {
        return sections;
    }
}
