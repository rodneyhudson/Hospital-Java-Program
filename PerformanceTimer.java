// =============================
// File: PerformanceTimer.java
// COSC 2351 Final Project: Hospital Patient Queue Management System
// =============================

/**
 * Times a block of code. Use it with try-with-resources:
 *
 *   try (PerformanceTimer t = new PerformanceTimer("enqueue 1000")) {
 *       ... code to time ...
 *   }
 */
public class PerformanceTimer implements AutoCloseable {
    private final String label;
    private final long start;
    private final boolean print;

    /** Creates a timer that prints its result when closed. */
    public PerformanceTimer(String label) {
        this(label, true);
    }

    /** Creates a timer; pass print = false to read elapsedMs() yourself (e.g., for a table). */
    public PerformanceTimer(String label, boolean print) {
        this.label = label;
        this.print = print;
        this.start = System.nanoTime();
    }

    /** Milliseconds since the timer started. */
    public double elapsedMs() {
        return (System.nanoTime() - start) / 1_000_000.0;
    }

    @Override
    public void close() {
        if (print) {
            System.out.printf("[TIMER] %s: %.3f ms%n", label, elapsedMs());
        }
    }

    // Nothing required in this file.
    // EXTRA CREDIT (optional): memory tracking, and stored timings with min, max and average.
}
