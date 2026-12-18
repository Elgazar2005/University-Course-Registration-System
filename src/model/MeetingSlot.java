package model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Objects;

public class MeetingSlot {
    private final String meetingSlotId;
    private final String sectionId;
    private final DayOfWeek dayOfWeek;
    private final LocalTime startTime;
    private final LocalTime endTime;

    public MeetingSlot(String meetingSlotId, String sectionId, DayOfWeek dayOfWeek,
                       LocalTime startTime, LocalTime endTime) {
        if (meetingSlotId == null || meetingSlotId.isBlank()) throw new IllegalArgumentException("Meeting slot ID is required.");
        if (sectionId == null || sectionId.isBlank()) throw new IllegalArgumentException("Section ID is required.");
        this.dayOfWeek = Objects.requireNonNull(dayOfWeek, "Day is required.");
        this.startTime = Objects.requireNonNull(startTime, "Start time is required.");
        this.endTime = Objects.requireNonNull(endTime, "End time is required.");
        if (!endTime.isAfter(startTime)) throw new IllegalArgumentException("End time must be after start time.");
        this.meetingSlotId = meetingSlotId.trim();
        this.sectionId = sectionId.trim();
    }
    public String getMeetingSlotId() { return meetingSlotId; }
    public String getSectionId() { return sectionId; }
    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public boolean overlaps(MeetingSlot other) {
        return other != null && dayOfWeek == other.dayOfWeek
                && startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
    }
}