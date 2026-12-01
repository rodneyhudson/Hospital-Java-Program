// =============================
// File: Patient.java
// COSC 2351 Final Project: Hospital Patient Queue Management System
// =============================
import java.time.Instant;
import java.util.Objects;

/**
 * One patient in the emergency room.
 * Severity runs from 1 (lowest) to 5 (highest).
 */
public class Patient {
    private final String id;          // unique identifier (e.g., "P001")
    private String name;
    private int severity;             // 1 (lowest) .. 5 (highest)
    private final long arrivalEpoch;  // epoch millis, used for FIFO tie-breaks
    private long dischargedEpoch;     // epoch millis, 0 while still waiting
    private String symptoms;          // optional, may be null

    /** Creates a patient who arrives now. */
    public Patient(String id, String name, int severity, String symptoms) {
        this(id, name, severity, symptoms, Instant.now().toEpochMilli());
    }

    /**
     * Creates a patient with a known arrival time.
     * Use this constructor when loading saved state (Feature 8)
     * so that triage order is preserved.
     */
    public Patient(String id, String name, int severity, String symptoms, long arrivalEpoch) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        setSeverity(severity);
        this.symptoms = symptoms;
        this.arrivalEpoch = arrivalEpoch;
    }

    public static Patient of(String id, String name, int severity) {
        return new Patient(id, name, severity, null);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = Objects.requireNonNull(name); }
    public int getSeverity() { return severity; }

    public void setSeverity(int severity) {
        if (severity < 1 || severity > 5) {
            throw new IllegalArgumentException("Severity must be 1..5");
        }
        this.severity = severity;
    }

    public long getArrivalEpoch() { return arrivalEpoch; }
    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }

    public long getDischargedEpoch() { return dischargedEpoch; }
    public void setDischargedEpoch(long dischargedEpoch) { this.dischargedEpoch = dischargedEpoch; }
    public boolean isDischarged() { return dischargedEpoch != 0; }

    /** Records the discharge time as now. Called by HospitalQueue.treatNext(). */
    public void markDischarged() { this.dischargedEpoch = Instant.now().toEpochMilli(); }

    @Override
    public String toString() {
        return "Patient{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", severity=" + severity +
                ", arrival=" + arrivalEpoch +
                (symptoms != null ? ", symptoms='" + symptoms + '\'' : "") +
                '}';
    }

    // -------------------------------------------------------------
    // REQUIRED - Feature 2: Report line
    // -------------------------------------------------------------
    /**
     * Returns one aligned line for reports: ID, name, severity,
     * symptoms and minutes waited (until discharge, or until now
     * if still waiting). Use it in every report your program prints.
     *
     * Example:  P003    Olivia        sev 5  Chest pain           12 min
     */

    public String toReportString() {
        long endTime;

        if (isDischarged()) {
            endTime = dischargedEpoch;
        } else {
            endTime = Instant.now().toEpochMilli();
        }

        long minutesWaited = (endTime - arrivalEpoch) / 60000;

        String symptomText = (symptoms != null) ? symptoms : "";

        return String.format("%-8s %-15s sev %-2d %-20s %d min",
                id, name, severity, symptomText, minutesWaited);
    }


    // EXTRA CREDIT (optional): priority that rises with wait time (aging).
    public int getEffectivePriority() {
        long endTime;

        if (isDischarged()) {
            endTime = dischargedEpoch;
        } else {
            endTime = Instant.now().toEpochMilli();
        }

        long minutesWaited = (endTime - arrivalEpoch) / 60000;

        int agingBonus = (int) (minutesWaited / 10);

        return Math.min(5, severity + agingBonus);
    }
}
