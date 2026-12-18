package model;

import java.time.LocalDate;
import java.util.Objects;

public class Semester {
    private final String semesterId;
    private String semesterName;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate registrationStartDate;
    private LocalDate registrationEndDate;
    private LocalDate dropDeadline;

    public Semester(String semesterId, String semesterName, LocalDate startDate,
                    LocalDate endDate, LocalDate registrationStartDate,
                    LocalDate registrationEndDate, LocalDate dropDeadline) {
        if (semesterId == null || semesterId.isBlank()) throw new IllegalArgumentException("Semester ID is required.");
        this.semesterId = semesterId.trim();
        setSemesterName(semesterName);
        setDates(startDate, endDate, registrationStartDate, registrationEndDate, dropDeadline);
    }

    public void setDates(LocalDate start, LocalDate end, LocalDate regStart,
                         LocalDate regEnd, LocalDate drop) {
        Objects.requireNonNull(start, "Semester start date is required.");
        Objects.requireNonNull(end, "Semester end date is required.");
        Objects.requireNonNull(regStart, "Registration start date is required.");
        Objects.requireNonNull(regEnd, "Registration end date is required.");
        Objects.requireNonNull(drop, "Drop deadline is required.");
        if (end.isBefore(start)) throw new IllegalArgumentException("Semester end date must be after its start date.");
        if (regEnd.isBefore(regStart)) throw new IllegalArgumentException("Registration end date must be after registration start date.");
        if (regStart.isBefore(start) || regEnd.isAfter(end))
            throw new IllegalArgumentException("Registration dates must be inside the semester dates.");
        if (drop.isBefore(start) || drop.isAfter(end))
            throw new IllegalArgumentException("Drop deadline must be inside the semester dates.");
        this.startDate = start; this.endDate = end;
        this.registrationStartDate = regStart; this.registrationEndDate = regEnd;
        this.dropDeadline = drop;
    }

    public String getSemesterId() { return semesterId; }
    public String getSemesterName() { return semesterName; }
    public void setSemesterName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Semester name is required.");
        this.semesterName = name.trim();
    }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public LocalDate getRegistrationStartDate() { return registrationStartDate; }
    public LocalDate getRegistrationEndDate() { return registrationEndDate; }
    public LocalDate getDropDeadline() { return dropDeadline; }
    public boolean isRegistrationOpen(LocalDate date) {
        return date != null && !date.isBefore(registrationStartDate) && !date.isAfter(registrationEndDate);
    }
    @Override public String toString() { return semesterName + " (" + semesterId + ")"; }
}