package com.example.java_features.virtualthreads;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.stream.IntStream;

public class IntermediateVirtualThreads {

    public static void example1_StructuredConcurrency() {
        System.out.println("\n=== Example 1: Structured Concurrency ===");

        try (var scope = StructuredTaskScope.open(Joiner.awaitAllSuccessfulOrThrow())) {
            var task1 = scope.fork(() -> {
                Thread.sleep(100);
                return "Result from task 1";
            });

            var task2 = scope.fork(() -> {
                Thread.sleep(150);
                return "Result from task 2";
            });

            var task3 = scope.fork(() -> {
                Thread.sleep(50);
                return "Result from task 3";
            });

            scope.join();

            System.out.println(task1.get());
            System.out.println(task2.get());
            System.out.println(task3.get());

        } catch (InterruptedException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    public static void example2_StructuredConcurrencyShutdownOnSuccess() {
        System.out.println("\n=== Example 2: Shutdown On Success ===");

        try (var scope = StructuredTaskScope.open(Joiner.<String>anySuccessfulResultOrThrow())) {
            scope.fork(() -> {
                Thread.sleep(200);
                return "Slow service response";
            });

            scope.fork(() -> {
                Thread.sleep(50);
                return "Fast service response";
            });

            scope.fork(() -> {
                Thread.sleep(100);
                return "Medium service response";
            });

            String result = scope.join();

            System.out.println("First result: " + result);

        } catch (InterruptedException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    public static void example3_VirtualThreadPoolWithCompletableFuture() {
        System.out.println("\n=== Example 3: Virtual Threads with CompletableFuture ===");
        
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<Integer>> futures = new ArrayList<>();
            
            for (int i = 0; i < 5; i++) {
                final int taskNum = i;
                CompletableFuture<Integer> future = CompletableFuture.supplyAsync(() -> {
                    try {
                        Thread.sleep(Duration.ofMillis(100));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    System.out.println("Task " + taskNum + " completed on: " + 
                        Thread.currentThread().getName());
                    return taskNum * 2;
                }, executor);
                
                futures.add(future);
            }
            
            CompletableFuture<Void> allOf = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0]));
            
            allOf.join();
            
            System.out.println("All tasks completed. Results:");
            futures.forEach(f -> System.out.println("  Result: " + f.join()));
        }
    }

    public static void example4_BlockingOperations() {
        System.out.println("\n=== Example 4: Blocking Operations (Virtual Threads Don't Block Carrier) ===");
        
        Instant start = Instant.now();
        
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> futures = new ArrayList<>();
            
            for (int i = 0; i < 10; i++) {
                final int taskNum = i;
                Future<?> future = executor.submit(() -> {
                    try {
                        System.out.println("Task " + taskNum + " starting on: " + 
                            Thread.currentThread());
                        Thread.sleep(Duration.ofSeconds(1));
                        System.out.println("Task " + taskNum + " completed");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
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
        
        Duration elapsed = Duration.between(start, Instant.now());
        System.out.println("Total time: " + elapsed.toMillis() + "ms (should be ~1000ms, not 10000ms)");
    }

    public static void example5_CountDownLatchWithVirtualThreads() {
        System.out.println("\n=== Example 5: CountDownLatch with Virtual Threads ===");
        
        int numberOfTasks = 5;
        CountDownLatch latch = new CountDownLatch(numberOfTasks);
        
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < numberOfTasks; i++) {
                final int taskNum = i;
                executor.submit(() -> {
                    try {
                        System.out.println("Task " + taskNum + " working...");
                        Thread.sleep(Duration.ofMillis(100 * (taskNum + 1)));
                        System.out.println("Task " + taskNum + " done");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        latch.countDown();
                    }
                });
            }
            
            try {
                latch.await();
                System.out.println("All tasks completed!");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void example6_CyclicBarrierWithVirtualThreads() {
        System.out.println("\n=== Example 6: CyclicBarrier with Virtual Threads ===");
        
        int numberOfThreads = 3;
        CyclicBarrier barrier = new CyclicBarrier(numberOfThreads, () -> {
            System.out.println("All threads reached the barrier!");
        });
        
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < numberOfThreads; i++) {
                final int threadNum = i;
                executor.submit(() -> {
                    try {
                        System.out.println("Thread " + threadNum + " doing work phase 1");
                        Thread.sleep(Duration.ofMillis(100 * (threadNum + 1)));
                        System.out.println("Thread " + threadNum + " waiting at barrier");
                        
                        barrier.await();
                        
                        System.out.println("Thread " + threadNum + " doing work phase 2");
                        Thread.sleep(Duration.ofMillis(50));
                        System.out.println("Thread " + threadNum + " completed");
                    } catch (InterruptedException | BrokenBarrierException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
            
            Thread.sleep(Duration.ofSeconds(2));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void example7_SemaphoreWithVirtualThreads() {
        System.out.println("\n=== Example 7: Semaphore with Virtual Threads ===");
        
        Semaphore semaphore = new Semaphore(2);
        
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 5; i++) {
                final int taskNum = i;
                executor.submit(() -> {
                    try {
                        System.out.println("Task " + taskNum + " waiting for permit");
                        semaphore.acquire();
                        System.out.println("Task " + taskNum + " acquired permit, working...");
                        Thread.sleep(Duration.ofMillis(500));
                        System.out.println("Task " + taskNum + " releasing permit");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        semaphore.release();
                    }
                });
            }
            
            Thread.sleep(Duration.ofSeconds(3));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void example8_ParallelStreamWithVirtualThreads() {
        System.out.println("\n=== Example 8: Processing with Virtual Threads ===");
        
        List<Integer> numbers = IntStream.range(0, 10).boxed().toList();
        
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Integer>> futures = numbers.stream()
                .map(num -> executor.submit(() -> {
                    Thread.sleep(Duration.ofMillis(100));
                    int result = num * num;
                    System.out.println("Processed " + num + " -> " + result + 
                        " on " + Thread.currentThread().getName());
                    return result;
                }))
                .toList();
            
            List<Integer> results = futures.stream()
                .map(future -> {
                    try {
                        return future.get();
                    } catch (InterruptedException | ExecutionException e) {
                        throw new RuntimeException(e);
                    }
                })
                .toList();
            
            System.out.println("Results: " + results);
        }
    }

    public static void runAllExamples() {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║        INTERMEDIATE VIRTUAL THREADS EXAMPLES               ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        
        example1_StructuredConcurrency();
        example2_StructuredConcurrencyShutdownOnSuccess();
        example3_VirtualThreadPoolWithCompletableFuture();
        example4_BlockingOperations();
        example5_CountDownLatchWithVirtualThreads();
        example6_CyclicBarrierWithVirtualThreads();
        example7_SemaphoreWithVirtualThreads();
        example8_ParallelStreamWithVirtualThreads();
    }
}
