package ui.student;

import repository.csv.CSVFileManager;
import service.TimetableService;
import model.MeetingSlot;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class TimetablePanel extends JPanel {
    private final String studentId;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Day", "Start Time", "End Time", "Course Code", "Course", "Section"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public TimetablePanel() { this(null); }
    public TimetablePanel(String studentId) {
        this.studentId = studentId;
        setLayout(new BorderLayout(8,8));
        setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        JLabel title = new JLabel(studentId == null ? "Timetable" : "My Timetable - " + studentId);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        JButton refresh = new JButton("Refresh");
        JPanel top = new JPanel(new BorderLayout()); top.add(title, BorderLayout.WEST); top.add(refresh, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        JTable table = new JTable(model); table.setRowHeight(25);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh.addActionListener(e -> loadData());
        loadData();
    }

    private void loadData() {
        model.setRowCount(0);
        try {
            TimetableService service = new TimetableService();
            Map<String,String[]> sections = readMap("sections.csv", 0);
            Map<String,String[]> courses = readMap("courses.csv", 0);
            Set<String> visibleSectionIds = new LinkedHashSet<>();
            if (studentId == null || studentId.isBlank()) {
                visibleSectionIds.addAll(sections.keySet());
            } else {
                Path p = Paths.get("resources","enrollments.csv");
                if (Files.exists(p)) {
                    for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                        String[] c = line.split(",", -1);
                        if (c.length >= 4 && c[1].equals(studentId) && c[3].equalsIgnoreCase("Registered"))
                            visibleSectionIds.add(c[2]);
                    }
                }
            }
            java.util.List<MeetingSlot> slots = service.getAllMeetingSlots();
            slots.sort(Comparator.comparing(MeetingSlot::getDayOfWeek).thenComparing(MeetingSlot::getStartTime));
            for (MeetingSlot slot : slots) {
                if (!visibleSectionIds.contains(slot.getSectionId())) continue;
                String[] section = sections.get(slot.getSectionId());
                String courseId = section != null && section.length > 1 ? section[1] : "";
                String[] course = courses.get(courseId);
                String code = course != null && course.length > 1 ? course[1] : courseId;
                String name = course != null && course.length > 2 ? course[2] : "Unknown course";
                model.addRow(new Object[]{slot.getDayOfWeek(), slot.getStartTime(), slot.getEndTime(), code, name, slot.getSectionId()});
            }
            if (model.getRowCount() == 0)
                model.addRow(new Object[]{"No timetable entries", "", "", "", "", ""});
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Timetable", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Map<String,String[]> readMap(String file, int keyIndex) throws Exception {
        Map<String,String[]> map = new HashMap<>();
        Path p = Paths.get("resources", file);
        if (!Files.exists(p)) return map;
        java.util.List<String> lines = Files.readAllLines(p, StandardCharsets.UTF_8);
        for (int i=1;i<lines.size();i++) {
            String[] row = lines.get(i).split(",", -1);
            if (row.length > keyIndex) map.put(row[keyIndex], row);
        }
        return map;
    }
}