package lms.service;

import java.util.function.IntConsumer;

public class OverdueChecker implements Runnable {
    private final LibraryController controller;
    private final long intervalMillis;
    private final IntConsumer onCount;

    public OverdueChecker(LibraryController controller, long intervalMillis, IntConsumer onCount) {
        this.controller = controller;
        this.intervalMillis = intervalMillis;
        this.onCount = onCount;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                int overdue = controller.countOverdue();
                onCount.accept(overdue);
                Thread.sleep(intervalMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}