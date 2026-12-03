// =============================
// File: SampleData.java
//Group: Thandie Williams, Rodney Hudson, Bradley Villalon-Celaya, & Brice Ever
//Extra credit
// COSC 2351 Final Project: Hospital Patient Queue Management System
// =============================
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Generates random patients for seeding and benchmarks. */
public class SampleData {
    private static final String[] NAMES = {
            "Ava", "Noah", "Olivia", "Liam", "Emma", "Mason", "Sophia", "Ethan", "Isabella", "Logan"
    };
    private static final String[] SYMPTOMS = {
            "Headache", "Chest pain", "Shortness of breath", "Fever", "Dizziness", "Abdominal pain", "Nausea"
    };
    /** EXTRA CREDIT: symptoms typical of an emergency surge (e.g., a multi-car accident). */
    private static final String[] SURGE_SYMPTOMS = {
            "Chest pain", "Shortness of breath", "Severe bleeding", "Head trauma", "Seizure", "Stroke symptoms"
    };

    private static int nextNumber = 1;

    /** Returns the next unique generated ID such as "P0001". */
    private static synchronized String nextId() {
        return String.format("P%04d", nextNumber++);
    }

    /** Returns a random patient with a unique ID such as "P0001". */
    public static Patient randomPatient(Random r) {
        String id = nextId();
        String name = NAMES[r.nextInt(NAMES.length)];
        int severity = 1 + r.nextInt(5);
        String symptoms = SYMPTOMS[r.nextInt(SYMPTOMS.length)];
        return new Patient(id, name, severity, symptoms);
    }

    // =============================================================
    // EXTRA CREDIT: emergency surge generator (3 pts)
    // =============================================================

    /** A burst of 'count' arrivals, about 70% severity 5 and 30% severity 4. */
    public static List<Patient> surge(Random r, int count) {
        return surge(r, count, 4);
    }

    /**
     * A burst of 'count' arrivals that are all at least minSeverity (clamped to 1..5).
     * Within the range, higher severities are more likely (70% of arrivals are severity 5).
     */
    public static List<Patient> surge(Random r, int count, int minSeverity) {
        int min = Math.max(1, Math.min(5, minSeverity));
        List<Patient> burst = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            int severity = (r.nextInt(100) < 70) ? 5 : min + r.nextInt(6 - min);
            String name = NAMES[r.nextInt(NAMES.length)];
            String symptoms = SURGE_SYMPTOMS[r.nextInt(SURGE_SYMPTOMS.length)];
            burst.add(new Patient(nextId(), name, severity, symptoms));
        }
        return burst;
    }

    // =============================================================
    // EXTRA CREDIT: import patients from a CSV file (2 pts)
    // =============================================================

    /** Patients read from a file plus a message for every line that was skipped. */
    public static class ImportResult {
        public final List<Patient> patients = new ArrayList<>();
        public final List<String> errors = new ArrayList<>();
    }

    /**
     * Reads patients from a CSV file. Columns: id,name,severity[,symptoms[,arrival[,discharged]]].
     *  - A header row is optional (it is skipped if the severity column is not a number
     *    and the first column is "id"). This also accepts the file written by the CSV export.
     *  - Quoted fields (with "" for a quote inside) are supported.
     *  - A blank id gets a generated one; a blank arrival means "now".
     *  - Bad lines are skipped and described in ImportResult.errors; they never crash the import.
     *  - Imported patients are all treated as waiting (the discharged column is ignored).
     * @throws IOException if the file is missing or cannot be read.
     */
    public static ImportResult importCsv(String fileName) throws IOException {
        ImportResult result = new ImportResult();
        BufferedReader br;
        try {
            br = Files.newBufferedReader(Paths.get(fileName));
        } catch (InvalidPathException e) {
            throw new IOException("Invalid file name: " + fileName);
        }
        try (br) {
            String line;
            int lineNo = 0;
            while ((line = br.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) continue;
                List<String> f = splitCsv(line);
                if (lineNo == 1 && f.size() >= 3 && f.get(0).equalsIgnoreCase("id")
                        && !isInteger(f.get(2))) {
                    continue; // header row
                }
                if (f.size() < 3) {
                    result.errors.add("Line " + lineNo + ": needs at least id,name,severity");
                    continue;
                }
                try {
                    String name = f.get(1);
                    if (name.isEmpty()) throw new IllegalArgumentException("name is blank");
                    int severity = Integer.parseInt(f.get(2));
                    String symptoms = f.size() > 3 && !f.get(3).isEmpty() ? f.get(3) : null;
                    String id = f.get(0).isEmpty() ? nextId() : f.get(0);
                    reserveIdNumber(id);
                    Patient p;
                    if (f.size() > 4 && !f.get(4).isEmpty()) {
                        p = new Patient(id, name, severity, symptoms, Long.parseLong(f.get(4)));
                    } else {
                        p = new Patient(id, name, severity, symptoms);
                    }
                    result.patients.add(p);
                } catch (NumberFormatException e) {
                    result.errors.add("Line " + lineNo + ": severity/arrival is not a number");
                } catch (IllegalArgumentException e) {
                    result.errors.add("Line " + lineNo + ": " + e.getMessage());
                }
            }
        }
        return result;
    }

    /** If an imported ID looks like P0042, make sure generated IDs never reuse that number. */
    private static synchronized void reserveIdNumber(String id) {
        if (id.matches("P\\d{1,9}")) {
            int n = Integer.parseInt(id.substring(1));
            if (n >= nextNumber) nextNumber = n + 1;
        }
    }

    private static boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Splits one CSV line, honoring double-quoted fields. Fields are trimmed (unquoted ones). */
    static List<String> splitCsv(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        boolean wasQuoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cur.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    cur.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
                wasQuoted = true;
            } else if (c == ',') {
                out.add(wasQuoted ? cur.toString() : cur.toString().trim());
                cur.setLength(0);
                wasQuoted = false;
            } else {
                cur.append(c);
            }
        }
        out.add(wasQuoted ? cur.toString() : cur.toString().trim());
        return out;
    }
}
