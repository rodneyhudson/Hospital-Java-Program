// =============================
// File: Patient.java
// COSC 2351 Final Project: Hospital Patient Queue Management System
// =============================

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Patient {

    private final String id;
    private String name;
    private int severity;
    private final long arrivalEpoch;
    private long dischargedEpoch;
    private String symptoms;

    public Patient(String id, String name, int severity, String symptoms) {
        this(id, name, severity, symptoms, System.currentTimeMillis());
    }

    public Patient(String id, String name, int severity) {
        this(id, name, severity, null, System.currentTimeMillis());
    }

    public Patient(String id, String name, int severity,
                   String symptoms, long arrivalEpoch) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        setSeverity(severity);
        this.arrivalEpoch = arrivalEpoch;
        this.symptoms = symptoms;
        this.dischargedEpoch = 0;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public int getSeverity() {
        return severity;
    }

    public void setSeverity(int severity) {
        if (severity < 1 || severity > 5) {
            throw new IllegalArgumentException(
                    "Severity must be between 1 and 5.");
        }

        this.severity = severity;
    }

    public long getArrivalEpoch() {
        return arrivalEpoch;
    }

    public long getDischargedEpoch() {
        return dischargedEpoch;
    }

    public void setDischargedEpoch(long dischargedEpoch) {
        this.dischargedEpoch = dischargedEpoch;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public void markDischarged() {
        if (dischargedEpoch == 0) {
            dischargedEpoch = System.currentTimeMillis();
        }
    }

    public boolean isDischarged() {
        return dischargedEpoch != 0;
    }

    public long getWaitTimeMillis() {
        long endTime;

        if (isDischarged()) {
            endTime = dischargedEpoch;
        } else {
            endTime = System.currentTimeMillis();
        }

        return Math.max(0, endTime - arrivalEpoch);
    }

    public long getWaitTimeMinutes() {
        return getWaitTimeMillis() / 60000;
    }

    public int getEffectivePriority() {
        long waitMinutes = getWaitTimeMinutes();
        long priorityIncrease = waitMinutes / 10;

        return (int) Math.min(5, severity + priorityIncrease);
    }

    public String getFormattedArrivalTime() {
        return Instant.ofEpochMilli(arrivalEpoch)
                .atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("hh:mm:ss a"));
    }

    public String getFormattedWaitTime() {
        long elapsed = getWaitTimeMillis();

        long minutes = elapsed / 60000;
        long seconds = (elapsed / 1000) % 60;

        return String.format("%d min %02d sec", minutes, seconds);
    }

    public String toReportString() {
        return String.format(
                "%-10s %-15s %-10d %-25s %-15s %-15s",
                id,
                name,
                severity,
                symptoms == null ? "None" : symptoms,
                getFormattedArrivalTime(),
                getFormattedWaitTime());
    }

    @Override
    public String toString() {
        return toReportString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Patient)) return false;

        Patient other = (Patient) obj;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
