// =============================
// File: TriageComparator.java
// COSC 2351 Final Project: Hospital Patient Queue Management System
// =============================
import java.util.Comparator;

/**
 * Triage order: higher severity first, then earlier arrival,
 * then patient ID so the order is always well defined.
 */
public class TriageComparator implements Comparator<Patient> {
    @Override
    public int compare(Patient a, Patient b) {
        int bySeverity = Integer.compare(b.getSeverity(), a.getSeverity());
        if (bySeverity != 0) return bySeverity;
        int byArrival = Long.compare(a.getArrivalEpoch(), b.getArrivalEpoch());
        if (byArrival != 0) return byArrival;
        return a.getId().compareTo(b.getId());
    }

    // EXTRA CREDIT: Weighted Comparator
    public int compareWeighted(Patient a, Patient b) {

        // Get the current time.
        long now = System.currentTimeMillis();

        // Calculate how many minutes each patient waited.
        long waitA = (now - a.getArrivalEpoch()) / 60000;
        long waitB = (now - b.getArrivalEpoch()) / 60000;

        // Multiply severity by minutes waited.
        long scoreA = a.getSeverity() * waitA;
        long scoreB = b.getSeverity() * waitB;

        // If scores are equal, use the original rules.
        if (scoreA == scoreB) {
            return compare(a, b);
        }

        // Give priority to the higher score.
        return Long.compare(scoreB, scoreA);
    }
}
