package com.example.java_features.virtualthreads;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public class AdvancedVirtualThreads {

    public static void example1_PerformanceComparison() {
        System.out.println("\n=== Example 1: Performance Comparison (Platform vs Virtual) ===");

        int numberOfTasks = 10000;

        System.out.println("\nTesting with Platform Threads:");
        Instant start = Instant.now();
        try (var executor = Executors.newFixedThreadPool(200)) {
            CountDownLatch latch = new CountDownLatch(numberOfTasks);
            for (int i = 0; i < numberOfTasks; i++) {
                executor.submit(() -> {
                    try {
                        Thread.sleep(Duration.ofMillis(10));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        latch.countDown();
                    }
                });
            }
            try {
                latch.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        Duration platformTime = Duration.between(start, Instant.now());
        System.out.println("Platform threads time: " + platformTime.toMillis() + "ms");

        System.out.println("\nTesting with Virtual Threads:");
        start = Instant.now();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            CountDownLatch latch = new CountDownLatch(numberOfTasks);
            for (int i = 0; i < numberOfTasks; i++) {
                executor.submit(() -> {
                    try {
                        Thread.sleep(Duration.ofMillis(10));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        latch.countDown();
                    }
                });
            }
            try {
                latch.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        Duration virtualTime = Duration.between(start, Instant.now());
        System.out.println("Virtual threads time: " + virtualTime.toMillis() + "ms");

        System.out.println("\nSpeedup: " +
            String.format("%.2f", (double) platformTime.toMillis() / virtualTime.toMillis()) + "x");
    }

    public static void example2_HttpClientWithVirtualThreads() {
        System.out.println("\n=== Example 2: HTTP Client with Virtual Threads ===");

        HttpClient client = HttpClient.newBuilder()
            .executor(Executors.newVirtualThreadPerTaskExecutor())
            .build();

        List<String> urls = List.of(
            "https://httpbin.org/delay/1",
            "https://httpbin.org/delay/1",
            "https://httpbin.org/delay/1"
        );

        Instant start = Instant.now();

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<Integer>> futures = urls.stream()
                .map(url -> CompletableFuture.supplyAsync(() -> {
                    try {
                        HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(url))
                            .GET()
                            .build();

                        HttpResponse<String> response = client.send(request,
                            HttpResponse.BodyHandlers.ofString());

                        System.out.println("Response from " + url + ": " +
                            response.statusCode());
                        return response.statusCode();
                    } catch (IOException | InterruptedException e) {
                        System.err.println("Error fetching " + url + ": " + e.getMessage());
                        return -1;
                    }
                }, executor))
                .toList();

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        }

        Duration elapsed = Duration.between(start, Instant.now());
        System.out.println("Total time for " + urls.size() + " requests: " +
            elapsed.toMillis() + "ms");
    }

    public static void example3_ProducerConsumerPattern() {
        System.out.println("\n=== Example 3: Producer-Consumer Pattern ===");

        BlockingQueue<Integer> queue = new LinkedBlockingQueue<>(10);
        AtomicInteger producedCount = new AtomicInteger(0);
        AtomicInteger consumedCount = new AtomicInteger(0);
        int totalItems = 20;

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 3; i++) {
                final int producerId = i;
                executor.submit(() -> {
                    while (producedCount.get() < totalItems) {
                        try {
                            int item = producedCount.incrementAndGet();
                            if (item <= totalItems) {
                                queue.put(item);
                                System.out.println("Producer " + producerId +
                                    " produced: " + item);
                                Thread.sleep(Duration.ofMillis(50));
                            }
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                });
            }

            for (int i = 0; i < 2; i++) {
                final int consumerId = i;
                executor.submit(() -> {
                    while (consumedCount.get() < totalItems) {
                        try {
                            Integer item = queue.poll(100, TimeUnit.MILLISECONDS);
                            if (item != null) {
                                consumedCount.incrementAndGet();
                                System.out.println("Consumer " + consumerId +
                                    " consumed: " + item);
                                Thread.sleep(Duration.ofMillis(100));
                            }
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                });
            }

            Thread.sleep(Duration.ofSeconds(5));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Produced: " + producedCount.get() +
            ", Consumed: " + consumedCount.get());
    }

    public static void example4_ThreadLocalWithVirtualThreads() {
        System.out.println("\n=== Example 4: ThreadLocal with Virtual Threads ===");

        ThreadLocal<String> threadLocal = ThreadLocal.withInitial(() -> "default");

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> futures = new ArrayList<>();

            for (int i = 0; i < 5; i++) {
                final int threadNum = i;
                Future<?> future = executor.submit(() -> {
                    threadLocal.set("Thread-" + threadNum);
                    System.out.println(Thread.currentThread().getName() +
                        " set value: " + threadLocal.get());

                    try {
                        Thread.sleep(Duration.ofMillis(100));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }

                    System.out.println(Thread.currentThread().getName() +
                        " still has value: " + threadLocal.get());
                });
                futures.add(future);
            }

            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (InterruptedException | ExecutionException e) {
                    System.err.println("Error: " + e.getMessage());
                }
            }
        }
    }

    public static void example5_ExceptionHandling() {
        System.out.println("\n=== Example 5: Exception Handling in Virtual Threads ===");

        try (var scope = StructuredTaskScope.open(Joiner.awaitAllSuccessfulOrThrow())) {
            scope.fork(() -> {
                Thread.sleep(100);
                System.out.println("Task 1 completed successfully");
                return "Success 1";
            });

            scope.fork(() -> {
                Thread.sleep(50);
                throw new RuntimeException("Task 2 failed!");
            });

            scope.fork(() -> {
                Thread.sleep(200);
                System.out.println("Task 3 completed successfully");
                return "Success 3";
            });

            try {
                scope.join();
            } catch (StructuredTaskScope.FailedException e) {
                System.out.println("Caught exception: " + e.getCause().getMessage());
                System.out.println("Other tasks were cancelled due to failure");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void example6_RecursiveTaskDecomposition() {
        System.out.println("\n=== Example 6: Recursive Task Decomposition ===");

        int result = fibonacci(10);
        System.out.println("Fibonacci(10) = " + result);
    }

    private static int fibonacci(int n) {
        if (n <= 1) return n;

        try (var scope = StructuredTaskScope.open(Joiner.awaitAllSuccessfulOrThrow())) {
            var left = scope.fork(() -> fibonacci(n - 1));
            var right = scope.fork(() -> fibonacci(n - 2));

            scope.join();

            return left.get() + right.get();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public static void example7_RateLimiting() {
        System.out.println("\n=== Example 7: Rate Limiting with Virtual Threads ===");

        Semaphore rateLimiter = new Semaphore(3);

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 10; i++) {
                final int requestNum = i;
                executor.submit(() -> {
                    try {
                        rateLimiter.acquire();
                        System.out.println("Request " + requestNum + " processing at " +
                            Instant.now());
                        Thread.sleep(Duration.ofSeconds(1));
                        System.out.println("Request " + requestNum + " completed");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        rateLimiter.release();
                    }
                });
            }

            Thread.sleep(Duration.ofSeconds(5));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void example8_WorkStealingSimulation() {
        System.out.println("\n=== Example 8: Task Processing Simulation ===");

        BlockingQueue<Integer> taskQueue = new LinkedBlockingQueue<>();
        IntStream.range(1, 21).forEach(taskQueue::offer);

        int numberOfWorkers = 4;
        CountDownLatch latch = new CountDownLatch(numberOfWorkers);

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < numberOfWorkers; i++) {
                final int workerId = i;
                executor.submit(() -> {
                    try {
                        while (true) {
                            Integer task = taskQueue.poll(100, TimeUnit.MILLISECONDS);
                            if (task == null) break;

                            System.out.println("Worker " + workerId + " processing task " + task);
                            Thread.sleep(Duration.ofMillis(100));
                            System.out.println("Worker " + workerId + " completed task " + task);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        latch.countDown();
                    }
                });
            }

            latch.await();
            System.out.println("All tasks completed!");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void runAllExamples() {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║          ADVANCED VIRTUAL THREADS EXAMPLES                 ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");

        example1_PerformanceComparison();
        example2_HttpClientWithVirtualThreads();
        example3_ProducerConsumerPattern();
        example4_ThreadLocalWithVirtualThreads();
        example5_ExceptionHandling();
        example6_RecursiveTaskDecomposition();
        example7_RateLimiting();
        example8_WorkStealingSimulation();
    }
}
