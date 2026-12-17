package model;

public abstract class User {

    private String userId;
    private String fullName;
    private String email;
    private String passwordHash;

    public User(String userId, String fullName,
                String email, String passwordHash) {

        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public String getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
