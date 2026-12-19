
package repository.csv;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CSVFileManager {

    private final Path filePath;
    private final List<String> headers;

    public CSVFileManager(String fileName, List<String> headers) {

        if (fileName == null || fileName.isBlank()
                || fileName.contains("/") || fileName.contains("\\")
                || fileName.contains("..")) {
            throw new IllegalArgumentException("Invalid CSV file name.");
        }

        if (headers == null || headers.isEmpty()) {
            throw new IllegalArgumentException("CSV headers are required.");
        }

        Set<String> uniqueHeaders = new HashSet<>();

        for (String header : headers) {
            if (header == null || header.isBlank()
                    || !uniqueHeaders.add(header)) {
                throw new IllegalArgumentException(
                        "Headers must be non-empty and unique.");
            }
        }

        this.filePath = Paths.get("resources", fileName);
        this.headers = List.copyOf(headers);
    }

    // Create the file and write its header if necessary.
    public void initialize() throws IOException {

        Files.createDirectories(filePath.getParent());

        if (!Files.exists(filePath) || Files.size(filePath) == 0) {

            try (BufferedWriter writer = Files.newBufferedWriter(
                    filePath,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING)) {

                writeRecord(writer, headers);
            }

            return;
        }

        readAll();
    }

    // Read all records from the CSV file.
    public List<List<String>> readAll() throws IOException {

        if (!Files.exists(filePath)) {
            throw new IOException(
                    "CSV file does not exist. Initialize it first: " + filePath);
        }

        List<List<String>> records = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(
                filePath, StandardCharsets.UTF_8)) {

            List<String> record;
            boolean firstRecord = true;

            while ((record = readRecord(reader)) != null) {

                if (firstRecord) {

                    firstRecord = false;

                    if (!record.equals(headers)) {
                        throw new IOException(
                                "Invalid CSV header: " + filePath);
                    }

                    continue;
                }

                if (record.size() != headers.size()) {
                    throw new IOException(
                            "Invalid number of columns in CSV file: " + filePath);
                }

                records.add(List.copyOf(record));
            }

            if (firstRecord) {
                throw new IOException(
                        "CSV file is empty and has no header: " + filePath);
            }
        }

        return records;
    }

    // Append a new record to the CSV file.
    public void append(List<String> values) throws IOException {

        if (values == null || values.size() != headers.size()) {
            throw new IllegalArgumentException(
                    "Record must contain exactly " + headers.size() + " values.");
        }

        if (values.equals(headers)) {
            throw new IllegalArgumentException(
                    "CSV header cannot be appended as a data record.");
        }

        initialize();

        // Ensure the previous record ends with a new line.
        if (Files.size(filePath) > 0) {

            long lastCharacter = Files.size(filePath) - 1;

            try (var channel = Files.newByteChannel(filePath)) {

                channel.position(lastCharacter);

                java.nio.ByteBuffer buffer =
                        java.nio.ByteBuffer.allocate(1);

                channel.read(buffer);
                buffer.flip();

                byte lastByte = buffer.get();

                if (lastByte != '\n') {
                    Files.writeString(
                            filePath,
                            System.lineSeparator(),
                            StandardCharsets.UTF_8,
                            StandardOpenOption.APPEND
                    );
                }
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            writeRecord(writer, values);
        }
    }

    // Update an existing record using a unique column value.
    public boolean updateRecord(
            String keyColumn,
            String keyValue,
            List<String> updatedValues) throws IOException {

        int keyIndex = headers.indexOf(keyColumn);

        if (keyIndex == -1) {
            throw new IllegalArgumentException(
                    "Column not found: " + keyColumn);
        }

        if (keyValue == null || updatedValues == null
                || updatedValues.size() != headers.size()
                || updatedValues.equals(headers)) {
            throw new IllegalArgumentException(
                    "Invalid update values.");
        }

        List<List<String>> records = readAll();

        int matchedIndex = -1;

        for (int i = 0; i < records.size(); i++) {

            if (records.get(i).get(keyIndex).equals(keyValue)) {

                if (matchedIndex != -1) {
                    throw new IOException(
                            "Duplicate key found: " + keyValue);
                }

                matchedIndex = i;
            }
        }

        if (matchedIndex == -1) {
            return false;
        }

        records.set(matchedIndex, List.copyOf(updatedValues));

        Path tempFile = Files.createTempFile(
                filePath.getParent(), "csv-update-", ".tmp");

        try {

            try (BufferedWriter writer = Files.newBufferedWriter(
                    tempFile, StandardCharsets.UTF_8)) {

                writeRecord(writer, headers);

                for (List<String> record : records) {
                    writeRecord(writer, record);
                }
            }

            try {
                Files.move(
                        tempFile,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );

            } catch (java.nio.file.AtomicMoveNotSupportedException e) {

                Files.move(
                        tempFile,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } finally {
            Files.deleteIfExists(tempFile);
        }

        return true;
    }
    


    // Delete an existing record using a unique column value.
    public boolean deleteRecord(
            String keyColumn,
            String keyValue) throws IOException {

        int keyIndex = headers.indexOf(keyColumn);

        if (keyIndex == -1) {
            throw new IllegalArgumentException(
                    "Column not found: " + keyColumn);
        }

        if (keyValue == null) {
            throw new IllegalArgumentException(
                    "Key value cannot be null.");
        }

        List<List<String>> records = readAll();

        int matchedIndex = -1;

        for (int i = 0; i < records.size(); i++) {

            if (records.get(i).get(keyIndex).equals(keyValue)) {

                if (matchedIndex != -1) {
                    throw new IOException(
                            "Duplicate key found: " + keyValue);
                }

                matchedIndex = i;
            }
        }

        if (matchedIndex == -1) {
            return false;
        }

        records.remove(matchedIndex);

        Path tempFile = Files.createTempFile(
                filePath.getParent(), "csv-delete-", ".tmp");

        try {

            try (BufferedWriter writer = Files.newBufferedWriter(
                    tempFile, StandardCharsets.UTF_8)) {

                writeRecord(writer, headers);

                for (List<String> record : records) {
                    writeRecord(writer, record);
                }
            }

            try {
                Files.move(
                        tempFile,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );

            } catch (java.nio.file.AtomicMoveNotSupportedException e) {

                Files.move(
                        tempFile,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } finally {
            Files.deleteIfExists(tempFile);
        }

        return true;
    }

    // Write one CSV record.
    private void writeRecord(
            BufferedWriter writer,
            List<String> values) throws IOException {

        for (int i = 0; i < values.size(); i++) {

            if (i > 0) {
                writer.write(",");
            }

            String value = values.get(i) == null ? "" : values.get(i);

            boolean needsQuotes = value.contains(",")
                    || value.contains("\"")
                    || value.contains("\n")
                    || value.contains("\r");

            if (needsQuotes) {
                writer.write("\"");
                writer.write(value.replace("\"", "\"\""));
                writer.write("\"");
            } else {
                writer.write(value);
            }
        }

        writer.newLine();
    }

    // Read one CSV record.
    private List<String> readRecord(BufferedReader reader) throws IOException {

        List<String> values = new ArrayList<>();
        StringBuilder value = new StringBuilder();

        boolean insideQuotes = false;
        boolean fieldStarted = false;
        boolean quoteClosed = false;
        boolean recordStarted = false;

        int character;

        while ((character = reader.read()) != -1) {

            char current = (char) character;
            recordStarted = true;

            if (insideQuotes) {

                if (current == '"') {

                    reader.mark(1);
                    int next = reader.read();

                    if (next == '"') {
                        value.append('"');
                    } else {
                        insideQuotes = false;
                        quoteClosed = true;

                        if (next != -1) {
                            reader.reset();
                        }
                    }

                } else {
                    value.append(current);
                }

                continue;
            }

            if (quoteClosed) {

                if (current == ',') {
                    values.add(value.toString());
                    value.setLength(0);
                    fieldStarted = false;
                    quoteClosed = false;

                } else if (current == '\n') {
                    values.add(value.toString());
                    return values;

                } else if (current == '\r') {
                    consumeLineFeed(reader);
                    values.add(value.toString());
                    return values;

                } else {
                    throw new IOException(
                            "Unexpected character after closing quote.");
                }

                continue;
            }

            if (current == '"') {

                if (fieldStarted || value.length() > 0) {
                    throw new IOException("Invalid quote in CSV record.");
                }

                insideQuotes = true;
                fieldStarted = true;

            } else if (current == ',') {

                values.add(value.toString());
                value.setLength(0);
                fieldStarted = false;

            } else if (current == '\n') {

                values.add(value.toString());
                return values;

            } else if (current == '\r') {

                consumeLineFeed(reader);
                values.add(value.toString());
                return values;

            } else {

                value.append(current);
                fieldStarted = true;
            }
        }

        if (insideQuotes) {
            throw new IOException("Unclosed quoted field in CSV file.");
        }

        if (!recordStarted) {
            return null;
        }

        values.add(value.toString());
        return values;
    }

    // Handle Windows and Unix line endings.
    private void consumeLineFeed(BufferedReader reader) throws IOException {

        reader.mark(1);
        int next = reader.read();

        if (next != '\n' && next != -1) {
            reader.reset();
        }
    }
}
