package ui.registrar;

import model.Semester;
import repository.csv.CSVFileManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SemesterManagementPanel extends JPanel {
    private static final List<String> HEADERS = List.of("semesterId", "semesterName", "startDate",
            "endDate", "registrationStartDate", "registrationEndDate", "dropDeadline");
    private final CSVFileManager csv = new CSVFileManager("semesters.csv", HEADERS);
    private final JTextField idField = new JTextField(10);
    private final JTextField nameField = new JTextField(16);
    private final JTextField startField = new JTextField(10);
    private final JTextField endField = new JTextField(10);
    private final JTextField regStartField = new JTextField(10);
    private final JTextField regEndField = new JTextField(10);
    private final JTextField dropField = new JTextField(10);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Semester", "Start", "End", "Registration Start", "Registration End", "Drop Deadline"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public SemesterManagementPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel form = new JPanel(new GridLayout(0, 4, 7, 7));
        addField(form, "Semester ID", idField); addField(form, "Semester name", nameField);
        addField(form, "Start date (YYYY-MM-DD)", startField); addField(form, "End date", endField);
        addField(form, "Registration start", regStartField); addField(form, "Registration end", regEndField);
        addField(form, "Drop deadline", dropField);
        JButton add = new JButton("Add Semester");
        JButton update = new JButton("Update Selected");
        JButton delete = new JButton("Delete Selected");
        JButton clear = new JButton("Clear");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(add); actions.add(update); actions.add(delete); actions.add(clear);
        JPanel north = new JPanel(new BorderLayout(5,5)); north.add(form, BorderLayout.CENTER); north.add(actions, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        add.addActionListener(e -> save(false));
        update.addActionListener(e -> save(true));
        delete.addActionListener(e -> deleteSelected());
        clear.addActionListener(e -> clearForm());
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) loadSelected(); });
        try { csv.initialize(); refreshTable(); }
        catch (Exception ex) { showError(ex); }
    }

    private void addField(JPanel panel, String label, JTextField field) {
        panel.add(new JLabel(label)); panel.add(field);
    }
    private Semester readForm() {
        return new Semester(idField.getText(), nameField.getText(),
                LocalDate.parse(startField.getText().trim()), LocalDate.parse(endField.getText().trim()),
                LocalDate.parse(regStartField.getText().trim()), LocalDate.parse(regEndField.getText().trim()),
                LocalDate.parse(dropField.getText().trim()));
    }
    private void save(boolean update) {
        try {
            Semester s = readForm();
            List<List<String>> rows = csv.readAll();
            int found = -1;
            for (int i=0;i<rows.size();i++) if (rows.get(i).get(0).equals(s.getSemesterId())) found=i;
            if (!update && found >= 0) throw new IllegalArgumentException("Semester ID already exists.");
            if (update && found < 0) throw new IllegalArgumentException("Select an existing semester to update.");
            List<String> row = List.of(s.getSemesterId(), s.getSemesterName(), s.getStartDate().toString(),
                    s.getEndDate().toString(), s.getRegistrationStartDate().toString(),
                    s.getRegistrationEndDate().toString(), s.getDropDeadline().toString());
            if (update) rows.set(found, row); else rows.add(row);
            rewrite(rows); refreshTable(); clearForm();
            JOptionPane.showMessageDialog(this, update ? "Semester updated." : "Semester added.");
        } catch (Exception ex) { showError(ex); }
    }
    private void deleteSelected() {
        int selected = table.getSelectedRow();
        if (selected < 0) { showError(new IllegalArgumentException("Select a semester first.")); return; }
        String id = tableModel.getValueAt(selected, 0).toString();
        if (JOptionPane.showConfirmDialog(this, "Delete semester " + id + "?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            Path sectionsPath = Paths.get("resources", "sections.csv");
            if (Files.exists(sectionsPath)) {
                for (String line : Files.readAllLines(sectionsPath, StandardCharsets.UTF_8)) {
                    String[] columns = line.split(",", -1);
                    if (columns.length >= 3 && columns[2].equals(id))
                        throw new IllegalStateException("Cannot delete this semester because sections are linked to it.");
                }
            }
            List<List<String>> rows = csv.readAll();
            rows.removeIf(r -> r.get(0).equals(id));
            rewrite(rows); refreshTable(); clearForm();
        } catch (Exception ex) { showError(ex); }
    }
    private void rewrite(List<List<String>> rows) throws IOException {
        Path path = Paths.get("resources", "semesters.csv");
        List<String> lines = new ArrayList<>();
        lines.add(String.join(",", HEADERS));
        for (List<String> row : rows) lines.add(String.join(",", row));
        Files.write(path, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
    private void refreshTable() throws IOException {
        tableModel.setRowCount(0);
        for (List<String> row : csv.readAll()) tableModel.addRow(row.toArray());
    }
    private void loadSelected() {
        int r = table.getSelectedRow(); if (r < 0) return;
        idField.setText(value(r,0)); nameField.setText(value(r,1)); startField.setText(value(r,2));
        endField.setText(value(r,3)); regStartField.setText(value(r,4)); regEndField.setText(value(r,5)); dropField.setText(value(r,6));
        idField.setEditable(false);
    }
    private String value(int r,int c) { return tableModel.getValueAt(r,c).toString(); }
    private void clearForm() {
        idField.setText(""); idField.setEditable(true); nameField.setText(""); startField.setText("");
        endField.setText(""); regStartField.setText(""); regEndField.setText(""); dropField.setText("");
        table.clearSelection();
    }
    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Semester Management", JOptionPane.ERROR_MESSAGE);
    }
}