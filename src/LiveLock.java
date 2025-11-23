public class LiveLock {
    public static void run() {
        var state = new Object() {
            boolean taken = true;
            int attempts1 = 0;
            int attempts2 = 0;
        };

        Thread t1 = new Thread(() -> {
            while (state.attempts1 < 10) {
                synchronized (state) {
                    if (!state.taken) {
                        System.out.println("Поток 1: успешно занял ресурс!");
                        return;
                    } else {
                        state.taken = true;
                        System.out.println("Поток 1: уступает, устанавливает resourceTaken = true (попытка " + (state.attempts1 + 1) + ")");
                        state.attempts1++;
                    }
                }
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            System.out.println("Поток 1: сдался после 10 попыток");
        });

        Thread t2 = new Thread(() -> {
            while (state.attempts2 < 10) {
                synchronized (state) {
                    if (state.taken) {
                        System.out.println("Поток 2: успешно занял ресурс!");
                        return;
                    } else {
                        state.taken = false;
                        System.out.println("Поток 2: уступает, устанавливает resourceTaken = false (попытка " + (state.attempts2 + 1) + ")");
                        state.attempts2++;
                    }
                }
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            System.out.println("Поток 2: сдался после 10 попыток");
        });

        t1.start();
        t2.start();

        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
