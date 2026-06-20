import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

class OopPiEstimator {

    private static class NumInsidePoints {
        private final AtomicLong numInsidePoints = new AtomicLong(0);

        public void add(long num) {
            this.numInsidePoints.addAndGet(num);
        }

        public long get() {
            return numInsidePoints.get();
        }
    }

    private static class Worker implements Runnable {
        private final long pointsToGenerate;
        private final NumInsidePoints numInsidePoints;

        public Worker(long pointsToGenerate, NumInsidePoints numInsidePoints) {
            this.pointsToGenerate = pointsToGenerate;
            this.numInsidePoints = numInsidePoints;
        }

        public void run() {
            long localNumInsidePoints = 0;
            for (long i = 0; i < pointsToGenerate; i++) {
                double x = ThreadLocalRandom.current().nextDouble();
                double y = ThreadLocalRandom.current().nextDouble();
                if ((x * x + y * y) <= 1.0) {
                    localNumInsidePoints++;
                }
            }
            numInsidePoints.add(localNumInsidePoints);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        long totalPoints = 100_000_000L;
        int cores = Runtime.getRuntime().availableProcessors();

        System.out.println("Using " + cores + " cores.");
        System.out.println("Generating " + totalPoints + " points using OOP Parallelism...");

        long startTime = System.currentTimeMillis();
        NumInsidePoints numInsidePoints = new NumInsidePoints();
        ExecutorService threadPool = Executors.newFixedThreadPool(cores);
        long pointsPerThread = totalPoints / cores;

        for (int i = 0; i < cores; i++) {
            threadPool.submit(new Worker(pointsPerThread, numInsidePoints));
        }

        threadPool.shutdown();
        threadPool.awaitTermination(1, TimeUnit.MINUTES);

        double pi = 4.0 * numInsidePoints.get() / totalPoints;
        long endTime = System.currentTimeMillis();

        System.out.println("Estimated Pi : " + pi);
        System.out.println("Actual Pi    : " + Math.PI);
        System.out.println("Time taken   : " + (endTime - startTime) + " ms");
    }
}