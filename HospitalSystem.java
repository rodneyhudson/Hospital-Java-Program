// File: HospitalSystem.java (Main)
// COSC 2351 Final Project: Hospital Patient Queue Management System
// Team: Group 2
// Members: Rodney Hudson, Bradley Villalon Celaya, Brice Everhart, Thandie Williams
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.Scanner;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class HospitalSystem {
    private static final Scanner SC = new Scanner(System.in);

    public static void main(String[] args) {
        HospitalQueue hq = new HospitalQueue();
        seed(hq, 10);

        boolean running = true;
        while (running) {
            printMenu();
            String choice = SC.nextLine().trim();
            switch (choice) {
                case "1" -> register(hq);
                case "2" -> showNext(hq);
                case "3" -> treatNext(hq);
                case "4" -> updateSeverity(hq);
                case "5" -> showStatus(hq);
                case "6" -> searchByName(hq);
                case "7" -> showTopThree(hq);
                case "8" -> hq.printSummary();
                case "9" -> treatmentSession(hq);
                case "10" -> showSortedDischarged(hq);
                case "11" -> exportCsv(hq);
                case "12" -> saveState(hq);
                case "13" -> loadState(hq);
                case "14" -> benchmark();
                case "0" -> running = false;
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
        System.out.println("Exiting system. Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\n=== Hospital Triage System ===");
        System.out.println(" 1) Register patient");
        System.out.println(" 2) Peek next patient");
        System.out.println(" 3) Treat next patient");
        System.out.println(" 4) Update severity");
        System.out.println(" 5) Show queue status");
        System.out.println(" 6) Search patients by name");
        System.out.println(" 7) Show top 3 most severe");
        System.out.println(" 8) Queue summary");
        System.out.println(" 9) Run treatment session");
        System.out.println("10) Show discharge log sorted by name");
        System.out.println("11) Export discharge log to CSV");
        System.out.println("12) Save system state");
        System.out.println("13) Load system state");
        System.out.println("14) Run benchmark comparison");
        System.out.println(" 0) Exit");
        System.out.print("Choose: ");
    }

    private static void register(HospitalQueue hq) {
        System.out.print("ID: ");
        String id = SC.nextLine().trim();
        System.out.print("Name: ");
        String name = SC.nextLine().trim();
        System.out.print("Severity (1..5): ");
        int sev;
        try {
            sev = Integer.parseInt(SC.nextLine().trim());
            if (sev < 1 || sev > 5) {
                System.out.println("Severity must be between 1 and 5");
                return;
            }
        }catch (NumberFormatException e) {
            System.out.println("Please put a number between 1 and 5");
            return;
        }

        System.out.print("Symptoms (optional): ");
        String s = SC.nextLine().trim();
        Patient p = new Patient(id, name, sev, s.isEmpty() ? null : s);
        boolean ok = hq.registerPatient(p);
        System.out.println(ok ? "Registered and queued." : "Patient id already exists.");}


    private static void showNext(HospitalQueue hq) {
        Patient p = hq.peekNext();

        if (p == null) {
            System.out.println("Queue empty.");
            return;
        }

        long elapsed = System.currentTimeMillis() - p.getArrivalEpoch();

        long minutes = elapsed / 60000;
        long seconds = (elapsed / 1000) % 60;

        System.out.println("\n=== Next Patient ===");
        System.out.println("ID: " + p.getId());
        System.out.println("Name: " + p.getName());
        System.out.println("Severity: " + p.getSeverity());
        System.out.println("Symptoms: " +
                (p.getSymptoms() == null ? "None" : p.getSymptoms()));
        System.out.printf("Wait Time: %d min %02d sec%n", minutes, seconds);
    }

    private static void treatNext(HospitalQueue hq) {
        Patient p = hq.treatNext();
        if (p == null) {
            System.out.println("Queue empty.");
            return;
        }
        System.out.println("\n=== Treated Patient ===");
        printPatientTable(List.of(p));
    }

    private static void updateSeverity(HospitalQueue hq) {
        System.out.print("Patient ID: ");
        String id = SC.nextLine().trim();
        System.out.print("New Severity (1..5): ");
        int sev ;
        try{ sev = Integer.parseInt(SC.nextLine().trim());
            if (sev < 1 || sev > 5) {
                System.out.println("Invalid severity. Severity must be between 1 and 5.");
                return;
            }
        }catch(NumberFormatException e) {
            System.out.println("The number entered must be between 1 and 5.");
            return;
        }
        boolean ok = hq.updateSeverity(id, sev);
        System.out.println(ok ? "Updated severity." : "Patient not found.");
    }

    private static void showStatus(HospitalQueue hq) {
        System.out.printf("Waiting: %d | Discharged: %d%n",
                hq.waitingSize(), hq.dischargedSize());

        List<Patient> snapshot = hq.waitingSnapshot();
        snapshot.sort(new TriageComparator());

        System.out.println("\n=== Current Patient Queue ===");

        System.out.printf("%-5s %-10s %-15s %-10s %-25s %-15s %-15s%n",
                "No.", "ID", "Name", "Severity", "Symptoms", "Arrival Time", "Wait Time");

        System.out.println("-".repeat(101));

        int i = 1;

        for (Patient p : snapshot) {
            long elapsed = System.currentTimeMillis() - p.getArrivalEpoch();

            long minutes = elapsed / 60000;
            long seconds = (elapsed / 1000) % 60;

            String waitTime = String.format("%d min %02d sec",
                    minutes, seconds);

            String arrivalTime = Instant.ofEpochMilli(p.getArrivalEpoch())
                    .atZone(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("hh:mm:ss a"));

            String symptoms = p.getSymptoms() == null
                    ? "None" : p.getSymptoms();

            System.out.printf("%-5d %-10s %-15s %-10d %-25s %-15s %-15s%n",
                    i++, p.getId(), p.getName(), p.getSeverity(),
                    symptoms, arrivalTime, waitTime);
        }

        if (snapshot.isEmpty()) {
            System.out.println("No patients currently waiting.");
        }
    }

    private static void seed(HospitalQueue hq, int n) {
        Random r = new Random(42);
        for (int i = 0; i < n; i++) {
            hq.registerPatient(SampleData.randomPatient(r));
        }
    }



    /** Feature 1 handler: prompts for text and prints matches (method is in HospitalQueue). */
    private static void searchByName(HospitalQueue hq) {
        System.out.print("Name or part of a name: ");
        String text = SC.nextLine().trim();
        List<Patient> results = hq.searchByName(text);
        if (results.isEmpty()) {
            System.out.println("No matching patients.");
        }
        for (Patient p : results) {
            System.out.println(p.toReportString());
        }
    }

    /** Feature 3 handler (method is in HospitalQueue). */
    private static void showTopThree(HospitalQueue hq) {
        List<Patient> top = hq.topThree();
        if (top.isEmpty()) {
            System.out.println("Queue empty.");
            return;
        }
        System.out.println("\n=== Top 3 Patients ===");
        printPatientTable(top);
    }

    private static void printPatientTable(List<Patient> patients) {
        System.out.printf("%-5s %-10s %-15s %-10s %-25s %-15s %-15s%n",
                "No.", "ID", "Name", "Severity", "Symptoms", "Arrival Time", "Wait Time");
        System.out.println("-".repeat(101));
        int i = 1;
        for (Patient p : patients) {
            long end = p.isDischarged() ? p.getDischargedEpoch() : System.currentTimeMillis();
            long elapsed = Math.max(0, end - p.getArrivalEpoch());
            String waitTime = String.format("%d min %02d sec",
                    elapsed / 60000, (elapsed / 1000) % 60);
            String arrivalTime = Instant.ofEpochMilli(p.getArrivalEpoch())
                    .atZone(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("hh:mm:ss a"));
            String symptoms = p.getSymptoms() == null ? "None" : p.getSymptoms();
            System.out.printf("%-5d %-10s %-15s %-10d %-25s %-15s %-15s%n",
                    i++, p.getId(), p.getName(), p.getSeverity(), symptoms, arrivalTime, waitTime);
        }
    }

    /**
     * Feature 5: Treatment session.
     * Ask for N, treat the next N patients, then print a session report:
     * each patient treated (use toReportString), the average wait,
     * and the severities seen.
     */
    private static void treatmentSession(HospitalQueue hq) {
        System.out.print("how many patients need to be treated?");

        try{
            int amount = Integer.parseInt(SC.nextLine().trim());
            if (amount <= 0) {
                System.out.println("please enter a positive number.");
                return;
            }
            long totalWait =0;
            int treatedCount =0;
            int[] severityCounts = new int[5];

            for (int i =0; i<amount; i++) {
                Patient p = hq.treatNext();

                if (p == null) {
                    break;
                }
                System.out.println(p.toReportString());
                long waitMinutes = (p.getDischargedEpoch() - p.getArrivalEpoch())/60000;

                totalWait += waitMinutes;
                severityCounts[p.getSeverity()-1]++;
                treatedCount++;
            }
            if (treatedCount == 0) {
                System.out.println("No patients were treated.");
                return;
            }
            double averageWait = (double)totalWait / treatedCount;
            System.out.printf("Patients treated: %d%n", treatedCount);
            System.out.printf("Average waiting time: %.2f minutes%n", averageWait);

            System.out.println("Severities treated:");
            for (int i =0; i<severityCounts.length; i++) {
                if (severityCounts[i] > 0) {
                    System.out.println("Severity " + (i +1) + ": " + severityCounts[i]);
                }
            }

        }catch(NumberFormatException e){
            System.out.println("Please enter a number.");
        }
    }

    /** Feature 9 handler (method is in HospitalQueue). */
    private static void showSortedDischarged(HospitalQueue hq) {
        List<Patient> sorted = hq.dischargedSortedByName();
        if (sorted.isEmpty()) {
            System.out.println("No discharged patients yet.");
        }
        for (Patient p : sorted) {
            System.out.println(p.toReportString());
        }
    }

    /** Feature 6 handler: asks for a file name and calls exportDischargedCsv. */
    private static void exportCsv(HospitalQueue hq) {
        System.out.print("File name: ");
        String fileName=SC.nextLine().trim();

        if (fileName.isEmpty()) {
            System.out.println("File name cannot be empty.");
            return;
        }
        try {
            hq.exportDischargedCsv(fileName);
            System.out.println("Successfully exported.");
        }catch(java.io.IOException e){
            System.out.println("Error while exporting."+ e.getMessage());
        }
    }

    /**
     * Feature 7: Save state.
     * Save all registered patients, the waiting list and the discharge log
     * to a text or CSV file (include arrival and discharge times).
     */
    private static void saveState(HospitalQueue hq) {
        System.out.print(" save File name: ");
        String fileName=SC.nextLine().trim();

        if(fileName.isEmpty()) {
            System.out.println("File name cannot be empty.");
            return;
        }
        try(java.io.PrintWriter out = new java.io.PrintWriter(fileName)){
            for(Patient p : hq.registeredSnapshot()){
                String symptoms = p.getSymptoms() == null? "" : p.getSymptoms();
                out.println(p.getId()+"|"+p.getName()+"|"+p.getSeverity()+"|"+symptoms
                        + "|" +p.getArrivalEpoch()+"|"+p.getDischargedEpoch());
            }
            System.out.println("Successfully saved.");
        } catch(java.io.IOException e){
            System.out.println("Error while saving."+ e.getMessage());
        }
    }

    /**
     * Feature 8: Load state.
     * Restore a saved file so triage order and arrival times match what was saved.
     * Hints: hq.clear(); the Patient constructor that takes arrivalEpoch;
     * Patient.setDischargedEpoch. You may add methods to HospitalQueue.
     * If the file is missing or malformed, keep the current data.
     */
    private static void loadState(HospitalQueue hq) {
        System.out.print(" load File name: ");
        String fileName=SC.nextLine().trim();

        if(fileName.isEmpty()) {
            System.out.println("File name cannot be empty.");
            return;
        }
        java.util.ArrayList<Patient> loaded =
                new java.util.ArrayList<>();
        try (java.io.BufferedReader in = new java.io.BufferedReader(
                new java.io.FileReader(fileName))){
            String line;
            while((line = in.readLine()) !=null){
                String[] parts = line.split("\\|", -1);
                if(parts.length != 6) {
                    throw new IllegalArgumentException("Invalid saved data.");
                }
                Patient p = new Patient(
                        parts[0], parts[1], Integer.parseInt(parts[2]),
                        parts[3].isEmpty()? null : parts[3], Long.parseLong(parts[4]));
                long dischargedTime= Long.parseLong(parts[5]);
                if(dischargedTime != 0) {
                    p.setDischargedEpoch(dischargedTime);
                }
                loaded.add(p);
            }
            hq.clear();
            for(Patient p : loaded){
                hq.restorePatient(p);
            }
            System.out.println("Successfully loaded.");
        }catch(Exception e){
            System.out.println("Error while loading."+ e.getMessage());
        }
    }

    /**
     * Feature 10: Benchmark comparison.
     * The code below times the PriorityQueue version for one size.
     * TODO: run it for 1,000, 2,000 and 5,000 patients, add the same timing
     * for a LinkedList kept in sorted order (insert each patient at its
     * correct position; remove from the front), and print a results table.
     * Times the structures directly (not registerPatient, whose duplicate-ID
     * check is a linear search) so the real patients are not affected.
     */
    private static void benchmark() {
        int[] sizes = {1000,2000,5000};
        System.out.println("Benchmark Results");
        System.out.println("size | pq Enqueue | Pq Dequeue | List Insert | List Remove");

        for(int n : sizes) {
            Random r = new Random(42);
            Patient[] patients = new Patient[n];

            for(int i = 0; i < n; i++) {
                patients[i]=SampleData.randomPatient(r);
            }
            PriorityQueue<Patient> pq = new PriorityQueue<>(new TriageComparator());
            long start = System.nanoTime();
            for(Patient p : patients) {
                pq.add(p);
            }
            long pqEnqueueTime = System.nanoTime() - start;
            start = System.nanoTime();
            while(!pq.isEmpty()) {
                pq.poll();
            }
            long pqDequeueTime = System.nanoTime() - start;
            LinkedList<Patient> sortedList= new LinkedList<>();
            start = System.nanoTime();
            for(Patient p : patients) {
                int position =0;
                while (position < sortedList.size() && new TriageComparator().compare(sortedList.get(position), p) <= 0) {
                    position++;
                }
                sortedList.add(position, p);
            }
            long lsitInsertTime = System.nanoTime() - start;
            start = System.nanoTime();
            while(!sortedList.isEmpty()) {
                sortedList.removeFirst();
            }
            long lsitRemoveTime = System.nanoTime() - start;
            System.out.printf(
                    "%4d | %10.3f | %10.3f | %11.3f | %11.3f%n",
                    n, pqEnqueueTime/1_000_000.0, pqDequeueTime/1_000_000.0,
                    lsitInsertTime/1_000_000.0, lsitRemoveTime/1_000_000.0);

        }


        LinkedList<Patient> sortedList = new LinkedList<>();
        // TODO: Feature 10 - time inserting each patient into sortedList at its
        // correct position, then time removing from the front; repeat for
        // 1,000, 2,000 and 5,000 patients and print a results table.
    }

    // EXTRA CREDIT (optional): JavaFX interface showing the queue.
}
