package model;

public class Course {

    private String courseId;
    private String courseCode;
    private String title;
    private int credits;

    public Course(String courseId, String courseCode,
                  String title, int credits) {

        this.courseId = courseId;
        this.courseCode = courseCode;
        this.title = title;
        this.credits = credits;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getTitle() {
        return title;
    }

    public int getCredits() {
        return credits;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }
}