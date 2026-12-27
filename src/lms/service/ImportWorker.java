package lms.service;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JProgressBar;
import javax.swing.SwingWorker;
import java.util.List;

public class ImportWorker extends SwingWorker<Integer, Integer> {
    private static final String[][] SAMPLE_BOOKS = {
            {"I001", "Design Patterns", "Erich Gamma"},
            {"I002", "The Pragmatic Programmer", "Andrew Hunt"},
            {"I003", "Code Complete", "Steve McConnell"},
            {"I004", "Java Concurrency in Practice", "Brian Goetz"},
            {"I005", "Domain-Driven Design", "Eric Evans"},
            {"I006", "Clean Architecture", "Robert C. Martin"},
            {"I007", "Head First Design Patterns", "Eric Freeman"},
            {"I008", "Algorithms", "Robert Sedgewick"},
            {"I009", "Operating System Concepts", "Abraham Silberschatz"},
            {"I010", "Database System Concepts", "Abraham Silberschatz"}
    };

    private final LibraryController controller;
    private final JProgressBar progressBar;
    private final JButton importButton;
    private final JLabel statusLabel;
    private final Runnable onComplete;

    public ImportWorker(
            LibraryController controller,
            JProgressBar progressBar,
            JButton importButton,
            JLabel statusLabel,
            Runnable onComplete
    ) {
        this.controller = controller;
        this.progressBar = progressBar;
        this.importButton = importButton;
        this.statusLabel = statusLabel;
        this.onComplete = onComplete;
    }

    @Override
    protected Integer doInBackground() {
        int added = 0;
        int total = SAMPLE_BOOKS.length;

        for (int i = 0; i < total; i++) {
            String[] book = SAMPLE_BOOKS[i];
            try {
                controller.addItem("Book", book[0], book[1], book[2]);
                added++;
            } catch (IllegalArgumentException ignored) {
                // Skip IDs that already exist
            }

            int percent = ((i + 1) * 100) / total;
            publish(percent);

            try {
                Thread.sleep(400);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        return added;
    }

    @Override
    protected void process(List<Integer> chunks) {
        int latest = chunks.get(chunks.size() - 1);
        progressBar.setValue(latest);
        progressBar.setString(latest + "%");
    }

    @Override
    protected void done() {
        importButton.setEnabled(true);
        try {
            int added = get();
            progressBar.setValue(100);
            progressBar.setString("Imported " + added + " book(s)");
            statusLabel.setText("Import finished");
        } catch (Exception e) {
            progressBar.setString("Import failed");
            statusLabel.setText("Import failed: " + e.getMessage());
        }
        onComplete.run();
    }
}