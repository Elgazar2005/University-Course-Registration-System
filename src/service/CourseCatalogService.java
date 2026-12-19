package service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import model.Course;
import model.CompletedCourse;
import repository.csv.CSVFileManager;

public class CourseCatalogService {

    private CSVFileManager courseFile;
    private CSVFileManager prerequisiteFile;
    private CSVFileManager completedCourseFile;

    public CourseCatalogService() {

        courseFile = new CSVFileManager(
                "courses.csv",
                Arrays.asList("courseId", "courseCode", "title", "credits")
        );

        prerequisiteFile = new CSVFileManager(
                "course_prerequisites.csv",
                Arrays.asList("courseId", "prerequisiteCourseId")
        );

        completedCourseFile = new CSVFileManager(
                "completed_courses.csv",
                Arrays.asList("completedCourseId", "studentId", "courseId")
        );
    }

    public void initialize() throws IOException {

        courseFile.initialize();
        prerequisiteFile.initialize();
        completedCourseFile.initialize();
    }


    public List<Course> getAllCourses() throws IOException {

        initialize();

        List<Course> courses = new ArrayList<>();
        List<List<String>> records = courseFile.readAll();

        for (List<String> record : records) {

            String courseId = record.get(0);
            String courseCode = record.get(1);
            String title = record.get(2);
            int credits = Integer.parseInt(record.get(3));

            Course course = new Course(
                    courseId, courseCode, title, credits
            );

            courses.add(course);
        }

        return courses;
    }

    public Course findCourseById(String courseId) throws IOException {

        List<Course> courses = getAllCourses();

        for (Course course : courses) {

            if (course.getCourseId().equals(courseId)) {
                return course;
            }
        }

        return null;
    }

    public void addCourse(Course course) throws IOException {

        initialize();

        if (findCourseById(course.getCourseId()) != null) {
            throw new IllegalArgumentException(
                    "A course with this ID already exists."
            );
        }

        courseFile.append(Arrays.asList(
                course.getCourseId(),
                course.getCourseCode(),
                course.getTitle(),
                String.valueOf(course.getCredits())
        ));
    }

    public List<String> getPrerequisites(String courseId)
            throws IOException {

        initialize();

        List<String> prerequisites = new ArrayList<>();
        List<List<String>> records = prerequisiteFile.readAll();

        for (List<String> record : records) {

            if (record.get(0).equals(courseId)) {
                prerequisites.add(record.get(1));
            }
        }

        return prerequisites;
    }

    public List<CompletedCourse> getCompletedCourses(String studentId)
            throws IOException {

        initialize();

        List<CompletedCourse> completedCourses = new ArrayList<>();
        List<List<String>> records = completedCourseFile.readAll();

        for (List<String> record : records) {

            if (record.get(1).equals(studentId)) {

                CompletedCourse completedCourse = new CompletedCourse(
                        record.get(0),
                        record.get(1),
                        record.get(2)
                );

                completedCourses.add(completedCourse);
            }
        }

        return completedCourses;
    }

    public void addCompletedCourse(CompletedCourse completedCourse)
            throws IOException {

        initialize();

        completedCourseFile.append(Arrays.asList(
                completedCourse.getCompletedCourseId(),
                completedCourse.getStudentId(),
                completedCourse.getCourseId()
        ));
    }
}