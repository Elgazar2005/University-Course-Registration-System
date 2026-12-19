package model;

import java.util.ArrayList;
import java.util.List;

public class Section {

    private final String sectionId;
    private Course course;
    private Semester semester;
    private int capacity;
    private List<MeetingSlot> meetingSlots;

    public Section(String sectionId, Course course,
                   Semester semester, int capacity) {

        if (sectionId == null || sectionId.isBlank()) {
            throw new IllegalArgumentException("Section ID is required.");
        }

        if (course == null || semester == null) {
            throw new IllegalArgumentException("Course and semester are required.");
        }

        this.sectionId = sectionId;
        this.course = course;
        this.semester = semester;

        setCapacity(capacity);

        this.meetingSlots = new ArrayList<>();
    }

    public String getSectionId() {
        return sectionId;
    }

    public Course getCourse() {
        return course;
    }

    public Semester getSemester() {
        return semester;
    }

    public int getCapacity() {
        return capacity;
    }

    public List<MeetingSlot> getMeetingSlots() {
        return new ArrayList<>(meetingSlots);
    }

    public void setCapacity(int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive.");
        }

        this.capacity = capacity;
    }

    public void addMeetingSlot(MeetingSlot slot) {

        if (slot == null) {
            throw new IllegalArgumentException("Meeting slot is required.");
        }

        if (!sectionId.equals(slot.getSectionId())) {
            throw new IllegalArgumentException("Invalid section ID.");
        }

        for (MeetingSlot existingSlot : meetingSlots) {

            if (existingSlot.overlaps(slot)) {
                throw new IllegalArgumentException("Meeting time conflict.");
            }
        }

        meetingSlots.add(slot);
    }

    public void removeMeetingSlot(String id) {
        for (int i = 0; i < meetingSlots.size(); i++) {
            if (meetingSlots.get(i).getMeetingSlotId().equals(id)) { meetingSlots.remove(i); return; }
        }
    }

    public boolean hasAvailableSeats(int enrolledStudents) {
        return enrolledStudents >= 0 && enrolledStudents < capacity;
    }

    @Override
    public String toString() {
        return sectionId;
    }
}
