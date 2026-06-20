import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.LongStream;

public class FunctionalPiEstimator {

    public static void main(String[] args) throws Exception {
        long totalPoints = 100_000_000L;
        int cores = Runtime.getRuntime().availableProcessors();

        System.out.println("Using " + cores + " cores.");
        System.out.println("Generating " + totalPoints + " points using Functional Parallelism...");

        long startTime = System.currentTimeMillis();
        long numInsidePoints = 0;
        ExecutorService customThreadPool = Executors.newFixedThreadPool(cores);

        numInsidePoints = customThreadPool.submit(() ->
            LongStream.range(0, totalPoints)
                .parallel()
                .filter(i -> {
                    double x = ThreadLocalRandom.current().nextDouble();
                    double y = ThreadLocalRandom.current().nextDouble();
                    return (x * x + y * y) <= 1.0;
                })
                .count()
        ).get();

        customThreadPool.shutdown();
        customThreadPool.close();

        double pi = 4.0 * numInsidePoints / totalPoints;
        long endTime = System.currentTimeMillis();

        System.out.println("Estimated Pi : " + pi);
        System.out.println("Actual Pi    : " + Math.PI);
        System.out.println("Time taken   : " + (endTime - startTime) + " ms");
    }
}