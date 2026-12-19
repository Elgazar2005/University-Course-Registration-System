package model;

public class CompletedCourse {

    private String completedCourseId;
    private String studentId;
    private String courseId;

    public CompletedCourse(String completedCourseId,
                           String studentId,
                           String courseId) {

        this.completedCourseId = completedCourseId;
        this.studentId = studentId;
        this.courseId = courseId;
    }

    public String getCompletedCourseId() {
        return completedCourseId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getCourseId() {
        return courseId;
    }
}