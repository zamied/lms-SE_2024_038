package lms;

public class RaceDemo {
    private static volatile int unsyncCount = 0;
    private static int syncCount = 0;

    private static synchronized void incrementSync() {
        syncCount++;
    }

    public static void main(String[] args) throws InterruptedException {
        int iterations = 1_000_000;
        unsyncCount = 0;
        syncCount = 0;

        Thread t1 = new Thread(() -> {
            for (int i = 0; i < iterations; i++) {
                unsyncCount++;
                incrementSync();
            }
        });

        Thread t2 = new Thread(() -> {
            for (int i = 0; i < iterations; i++) {
                unsyncCount++;
                incrementSync();
            }
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println("Expected      : " + (iterations * 2));
        System.out.println("Unsynchronized: " + unsyncCount);
        System.out.println("Synchronized  : " + syncCount);
    }
}