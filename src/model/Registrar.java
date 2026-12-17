package model;
public class Registrar extends User {

    public Registrar(String userId, String fullName,
                     String email, String passwordHash) {

        super(userId, fullName, email, passwordHash);
    }
}
