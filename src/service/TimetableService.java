package service;

import model.MeetingSlot;
import repository.csv.CSVFileManager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;

public class TimetableService {
    private static final List<String> HEADERS =
            List.of("meetingSlotId", "sectionId", "dayOfWeek", "startTime", "endTime");
    private final CSVFileManager slotsFile = new CSVFileManager("meeting_slots.csv", HEADERS);

    public TimetableService() throws IOException { slotsFile.initialize(); }

    public List<MeetingSlot> getAllMeetingSlots() throws IOException {
        List<MeetingSlot> result = new ArrayList<>();
        for (List<String> row : slotsFile.readAll()) result.add(fromRow(row));
        return result;
    }

    public List<MeetingSlot> getSlotsForSection(String sectionId) throws IOException {
        List<MeetingSlot> result = new ArrayList<>();
        for (MeetingSlot slot : getAllMeetingSlots())
            if (slot.getSectionId().equals(sectionId)) result.add(slot);
        result.sort(Comparator.comparing(MeetingSlot::getDayOfWeek).thenComparing(MeetingSlot::getStartTime));
        return result;
    }

    public void addMeetingSlot(MeetingSlot slot) throws IOException {
        Objects.requireNonNull(slot, "Meeting slot is required.");
        for (MeetingSlot existing : getAllMeetingSlots()) {
            if (existing.getMeetingSlotId().equals(slot.getMeetingSlotId()))
                throw new IllegalArgumentException("Meeting slot ID already exists.");
            if (existing.getSectionId().equals(slot.getSectionId()) && existing.overlaps(slot))
                throw new IllegalArgumentException("This meeting time overlaps a meeting in this section.");
        }
        slotsFile.append(toRow(slot));
    }

    public void removeMeetingSlot(String id) throws IOException {
        slotsFile.deleteRecord("meetingSlotId", id);
    }

    public boolean hasConflict(List<MeetingSlot> first, List<MeetingSlot> second) {
        if (first == null || second == null) return false;
        for (MeetingSlot a : first) for (MeetingSlot b : second) if (a.overlaps(b)) return true;
        return false;
    }

    public boolean hasStudentConflict(String studentId, String proposedSectionId) throws IOException {
        List<String> enrolledSections = new ArrayList<>();
        Path enrollmentPath = Paths.get("resources", "enrollments.csv");
        if (!Files.exists(enrollmentPath)) return false;
        List<String> lines = Files.readAllLines(enrollmentPath, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            String[] c = lines.get(i).split(",", -1);
            if (c.length >= 4 && c[1].equals(studentId) && c[3].equalsIgnoreCase("ENROLLED"))
                enrolledSections.add(c[2]);
        }
        List<MeetingSlot> proposed = getSlotsForSection(proposedSectionId);
        for (String section : enrolledSections)
            if (!section.equals(proposedSectionId) && hasConflict(proposed, getSlotsForSection(section))) return true;
        return false;
    }

    private MeetingSlot fromRow(List<String> r) {
        return new MeetingSlot(r.get(0), r.get(1), DayOfWeek.valueOf(r.get(2).toUpperCase(Locale.ROOT)),
                LocalTime.parse(r.get(3)), LocalTime.parse(r.get(4)));
    }
    private List<String> toRow(MeetingSlot s) {
        return List.of(s.getMeetingSlotId(), s.getSectionId(), s.getDayOfWeek().name(),
                s.getStartTime().toString(), s.getEndTime().toString());
    }
}