import java.util.Random;

public class Main {

    private int threadsCount = 8;
    private static Random random = new Random();

    private volatile boolean[] canStop;
    private long[] startTimes;
    private int[] workTimes;

    public static void main(String[] args) {
        new Main().start();
    }

    void start() {

        canStop = new boolean[threadsCount];
        startTimes = new long[threadsCount];
        workTimes = new int[threadsCount];

        for (int i = 0; i < threadsCount; i++) {
            workTimes[i] = random.nextInt(10001) + 5000;
        }

        for (int i = 0; i < threadsCount; i++) {
            int id = i;

            startTimes[i] = System.currentTimeMillis();

            Thread t = new Thread(() -> calculator(id));
            t.start();
        }

        Thread controller = new Thread(this::controller);
        controller.start();
    }

    void controller() {

        boolean allStopped = false;

        while (!allStopped) {
            allStopped = true;

            for (int i = 0; i < threadsCount; i++) {

                if (!canStop[i]) {
                    allStopped = false;

                    long worked = System.currentTimeMillis() - startTimes[i];

                    if (worked >= workTimes[i]) {
                        canStop[i] = true;
                    }
                }
            }

            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    void calculator(int id) {

        long sum = 0;
        long count = 0;
        long step = 2;

        while (!canStop[id]) {
            sum += step;
            count++;
        }

        System.out.println(
                "Thread " + (id + 1) + " sum=" + sum + " count=" + count
        );
    }
}