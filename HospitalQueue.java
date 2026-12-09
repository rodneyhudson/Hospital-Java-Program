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
        this.waiting = new PriorityQueue<>(new TriageComparator());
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
        return waiting.peek();
    }

    /** Removes the next patient, records the discharge, and returns them (null if none). */
    public Patient treatNext() {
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

    // =============================================================
    // REQUIRED FEATURES - complete each method below.
    // You may add helper methods, fields and classes.
    // =============================================================

    /**
     * Feature 1: Search by name.
     * Returns every patient (waiting or discharged) whose name contains
     * the given text, ignoring case.
     * Big-O: O(n), because this method checks each patient that is regiestered once
     */
    /**
     * Returns a copy of the patients currently waiting.
     * The copy prevents other code from changing the actual priority queue.
     * The patients are returned in the queue's current order.
     */
    /**COMMENT
     * Searches all registered patients for a matching name.
     * The search ignores uppercase and lowercase differences.
     * It checks each patient once, so the time complexity is O(n).
     */
    public List<Patient> searchByName(String text) {
        List<Patient> results = new ArrayList<>();
        if(text==null || text.trim().isEmpty()){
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
    /**COMMENT
     * Finds the next three highest-priority patients.
     * It copies the waiting queue so the original queue is not changed.
     * The copied queue is polled until three patients are selected or it is empty.
     */
    public List<Patient> topThree() {
        PriorityQueue<Patient> copy =
                new PriorityQueue<>(waiting);
        List<Patient> top = new ArrayList<>();

        for (int i=0; i <3 && !copy.isEmpty(); i++) {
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
    /**COMMENT
     * Prints information about the current hospital queue.
     * It counts waiting patients, discharged patients, severity levels,
     * average severity, and the longest waiting time.
     */
    public void printSummary() {
        int totalWaiting = waiting.size();
        int totalDischarged = discharged.size();

        int[] severityCounts = new int[5];
        int severityTotal =0;
        long longestWait =0;
        long currentTime=System.currentTimeMillis();

        for (Patient p : waiting) {
            int severity = p.getSeverity();
            severityCounts[severity-1]++;
            severityTotal += severity;

            long waitMinutes = (currentTime - p.getArrivalEpoch())/60000;

            if (waitMinutes > longestWait) {
                longestWait = waitMinutes;
            }
        }
        double averageSeverity = 0.0;

        if(totalWaiting > 0){
            averageSeverity = (double) severityTotal/totalWaiting;
        }
        System.out.println("Queue summary");
        System.out.println("total waiting : " + totalWaiting);
        System.out.println("total discharged : " + totalDischarged);
        System.out.println("average severity : " + averageSeverity);

        for (int i=0; i < severityCounts.length; i++) {
            System.out.println("Severity " + (i + 1) + ": " + severityCounts[i]);
        }
        System.out.println("longest current wait is : " + longestWait + " minutes");
    }

    /**
     * Feature 6: CSV export.
     * Write the discharge log to a CSV file with this header row:
     * id,name,severity,symptoms,arrival,discharged
     */
    /**COMMENT
     * Exports the discharged patient records to a CSV file.
     * The file includes each patient's ID, name, severity, symptoms,
     * arrival time, and discharge time.
     */
    public void exportDischargedCsv(String fileName) throws IOException {
        try(java.io.PrintWriter out = new java.io.PrintWriter(fileName)) {
            out.println("id, name,severity,symptoms,arrival,discharged");

            for (Patient p : discharged) {
                String symptoms = p.getSymptoms() == null
                        ? "" : p.getSymptoms();

                out.printf("\"%s\", \"%s\", %d, \"%s\", %d,%d%n",
                        p.getId(), p.getName(),p.getSeverity(),symptoms,p.getArrivalEpoch(),p.getDischargedEpoch());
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
    /**COMMENT
     * Creates a copy of the discharge list and sorts it by patient name.
     * The method uses insertion sort instead of a built-in sorting method.
     * Its time complexity is O(n^2) because patients may need to be shifted.
     */
    public List<Patient> dischargedSortedByName() {
        List<Patient> copy = new ArrayList<>(discharged);
        for (int i =1; i < discharged.size(); i++) {
            Patient current = copy.get(i);
            int j=i-1;

            while(j>=0 && copy.get(j).getName().compareToIgnoreCase(current.getName())>0) {
                copy.set(j+1, copy.get(j));
                j--;
            }
            copy.set(j+1, current);
        }
        return copy;
    }
    public boolean restorePatient(Patient p) {
        if(findById(p.getId()) !=null) {
            return false;
        }
        registered.add(p);
        if(p.isDischarged()) {
            discharged.add(p);
        }else{
            waiting.add(p);
        }
        return true;
    }

    // EXTRA CREDIT (optional): several doctors treating patients at once (threads).
    /**COMMENT
     * Uses multiple threads to represent several doctors treating patients.
     * Each doctor removes patients from the waiting queue and records the discharge.
     * The method returns a list of all patients treated by the doctor threads.
     */
    public List<Patient> treatWithDoctors(int doctorCount) {
        List<Patient> results = new ArrayList<>();
        if (doctorCount <= 0) {
            return results;
        }
        Thread[] doctors = new Thread[doctorCount];
        for (int i = 0; i < doctorCount; i++) {
            doctors[i] = new Thread(() -> {
                while (true) {
                    Patient patient;
                    synchronized (waiting) {
                        patient = waiting.poll();
                    }
                    if (patient == null) {
                        break;
                    }
                    patient.markDischarged();
                    synchronized (discharged) {
                        discharged.add(patient);
                    }
                    synchronized (results) {
                        results.add(patient);
                    }
                }
            });
            doctors[i].start();
        }
        for (Thread t : doctors) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        return results;
    }

}
//* Codex was used to help with some code and formatting
