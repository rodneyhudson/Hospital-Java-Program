
// =============================
// File: HospitalQueue.java
// COSC 2351 Final Project: Hospital Patient Queue Management System
// =============================
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Comparator;

/**
 * The hospital's data:
 *  - waiting:    patients waiting for treatment, in triage order (PriorityQueue)
 *  - registered: every patient ever registered, in registration order (ArrayList)
 *  - discharged: treated patients, in the order they were treated (LinkedList)
 */
public class HospitalQueue {
    private final PriorityQueue<Patient> waiting;
    private final ArrayList<Patient> registered;
    private final LinkedList<Patient> discharged;

    public HospitalQueue() {
        this.waiting = new PriorityQueue<>(
                Comparator.comparingInt(Patient::getEffectivePriority)
                        .reversed()
                        .thenComparingLong(Patient::getArrivalEpoch)
        );

        this.registered = new ArrayList<>();
        this.discharged = new LinkedList<>();
    }

    /** Registers and queues a patient. Returns false if the ID is already registered. */
    public boolean registerPatient(Patient p) {
        Objects.requireNonNull(p);
        if (findById(p.getId()) != null) return false;
        registered.add(p);
        waiting.add(p);
        return true;
    }

    /** Linear search of all registered patients by ID. Returns null if not found. */
    public Patient findById(String id) {
        for (Patient p : registered) {
            if (p.getId().equals(id)) return p;
        }
        return null;
    }

    /** Returns the next patient to treat without removing them, or null if none. */
    public Patient peekNext() {
        refreshQueue();
        return waiting.peek();
    }

    /** Removes the next patient, records the discharge, and returns them (null if none). */
    public Patient treatNext() {
        refreshQueue();

        Patient p = waiting.poll();

        if (p != null) {
            p.markDischarged();
            discharged.add(p);
        }

        return p;
    }

    /** Changes a waiting patient's severity and re-positions them in the queue. */
    public boolean updateSeverity(String patientId, int newSeverity) {
        Patient p = findById(patientId);
        if (p == null) return false;
        boolean removed = waiting.remove(p);
        p.setSeverity(newSeverity);
        if (removed) waiting.add(p);
        return true;
    }

    /** Removes all patients. Useful before loading saved state (Feature 8). */
    public void clear() {
        waiting.clear();
        registered.clear();
        discharged.clear();
    }

    public List<Patient> waitingSnapshot() { return new ArrayList<>(waiting); }
    public List<Patient> registeredSnapshot() { return new ArrayList<>(registered); }
    public List<Patient> dischargedSnapshot() { return new ArrayList<>(discharged); }
    public int waitingSize() { return waiting.size(); }
    public int registeredSize() { return registered.size(); }
    public int dischargedSize() { return discharged.size(); }


    /**
     * Feature 1: Search by name.
     * Returns every patient (waiting or discharged) whose name contains
     * the given text, ignoring case.
     * Big-O: O(n), because this method checks each patient that is regiestered once
     */
    public List<Patient> searchByName(String text) {
        List<Patient> results = new ArrayList<>();

        if (text == null || text.trim().isEmpty()) {
            return results;
        }

        String searchText = text.trim().toLowerCase();

        for (Patient p : registered) {
            if (p.getName().toLowerCase().contains(searchText)) {
                results.add(p);
            }
        }

        return results;
    }

    /**
     * Feature 3: Top 3 most severe.
     * Returns the next (up to) 3 patients in triage order
     * WITHOUT removing them from the waiting queue.
     */
    public List<Patient> topThree() {
        refreshQueue();

        PriorityQueue<Patient> copy =
                new PriorityQueue<>(waiting);

        List<Patient> top = new ArrayList<>();

        for (int i = 0; i < 3 && !copy.isEmpty(); i++) {
            top.add(copy.poll());
        }

        return top;
    }

    /**
     * Feature 4: Queue summary.
     * Print total waiting, total discharged, average severity of waiting
     * patients, the count at each severity level 1-5 (use an int[5] array
     * of counters), and the longest current wait in minutes.
     */
    public void printSummary() {
        int totalWaiting = waiting.size();
        int totalDischarged = discharged.size();

        int[] severityCounts = new int[5];
        int severityTotal = 0;
        long longestWait = 0;
        long currentTime = System.currentTimeMillis();

        for (Patient p : waiting) {
            int severity = p.getSeverity();
            severityCounts[severity - 1]++;
            severityTotal += severity;

            long waitSeconds =
                    (currentTime - p.getArrivalEpoch()) / 1000;

            if (waitSeconds > longestWait) {
                longestWait = waitSeconds;
            }
        }

        double averageSeverity = 0.0;

        if (totalWaiting > 0) {
            averageSeverity = (double) severityTotal / totalWaiting;
        }

        System.out.println("\n=== Queue Summary ===");
        System.out.println("Total waiting: " + totalWaiting);
        System.out.println("Total discharged: " + totalDischarged);
        System.out.printf("Average severity: %.2f%n", averageSeverity);

        System.out.println("\nSeverity Breakdown:");

        for (int i = 0; i < severityCounts.length; i++) {
            System.out.println("Severity " + (i + 1) + ": "
                    + severityCounts[i] + " patient(s)");
        }

        long minutes = longestWait / 60;
        long seconds = longestWait % 60;

        System.out.printf("\nLongest current wait: %d min %02d sec%n",
                minutes, seconds);
    }

    /**
     * Feature 6: CSV export.
     * Write the discharge log to a CSV file with this header row:
     * id,name,severity,symptoms,arrival,discharged
     */
    public void exportDischargedCsv(String fileName) throws IOException {
        try (java.io.PrintWriter out = new java.io.PrintWriter(fileName)) {
            out.println("id, name,severity,symptoms,arrival,discharged");

            for (Patient p : discharged) {
                String symptoms = p.getSymptoms() == null
                        ? "" : p.getSymptoms();

                out.printf("\"%s\", \"%s\", %d, \"%s\", %d,%d%n",
                        p.getId(), p.getName(), p.getSeverity(),
                        symptoms, p.getArrivalEpoch(),
                        p.getDischargedEpoch());
            }
        }
    }

    /**
     * Feature 9: Sorted discharge log.
     * Return the discharged patients sorted by name using a sorting
     * algorithm your team writes (insertion, selection or merge sort).
     * Do NOT use Collections.sort or List.sort.
     * Big-O: O(n^2), because the insertion sort may compare and move some of the patients for each patient that is in the list
     */
    public List<Patient> dischargedSortedByName() {
        List<Patient> copy = new ArrayList<>(discharged);

        for (int i = 1; i < discharged.size(); i++) {
            Patient current = copy.get(i);
            int j = i - 1;

            while (j >= 0 &&
                    copy.get(j).getName().compareToIgnoreCase(current.getName()) > 0) {
                copy.set(j + 1, copy.get(j));
                j--;
            }

            copy.set(j + 1, current);
        }

        return copy;
    }

    public boolean restorePatient(Patient p) {
        if (findById(p.getId()) != null) {
            return false;
        }

        registered.add(p);

        if (p.isDischarged()) {
            discharged.add(p);
        } else {
            waiting.add(p);
        }

        return true;
    }

    private void refreshQueue() {
        List<Patient> patients = new ArrayList<>(waiting);

        waiting.clear();
        waiting.addAll(patients);
    }

    // EXTRA CREDIT (optional): several doctors treating patients at once (threads).
}
