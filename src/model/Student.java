package model;

public class Student extends User {

    public Student(String userId, String fullName,
                   String email, String passwordHash) {

        super(userId, fullName, email, passwordHash);
    }
}
