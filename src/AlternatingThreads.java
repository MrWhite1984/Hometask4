public class AlternatingThreads
{
    public static void run() {
        System.out.println("Запуск чередующихся потоков (3 секунды):");

        final Object monitor = new Object();
        final boolean[] turnOfThread1 = {true};

        Thread t1 = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                synchronized (monitor) {
                    while (!turnOfThread1[0]) {
                        try {
                            monitor.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }
                    System.out.print("1");
                    turnOfThread1[0] = false;
                    monitor.notify();
                }
            }
        });

        Thread t2 = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                synchronized (monitor) {
                    while (turnOfThread1[0]) {
                        try {
                            monitor.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }
                    System.out.print("2");
                    turnOfThread1[0] = true;
                    monitor.notify();
                }
            }
        });

        t1.start();
        t2.start();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            t1.interrupt();
            t2.interrupt();
        }

        try {
            t1.join(100);
            t2.join(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\nЧередование завершено.");
    }
}
