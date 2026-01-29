package com.example.java_features.virtualthreads;

import java.time.Duration;
import java.util.concurrent.Executors;

public class BasicVirtualThreads {

    public static void example1_SimpleVirtualThread() {
        System.out.println("\n=== Example 1: Simple Virtual Thread ===");
        
        Thread vThread = Thread.ofVirtual().start(() -> {
            System.out.println("Hello from virtual thread: " + Thread.currentThread());
        });
        
        try {
            vThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void example2_VirtualThreadWithName() {
        System.out.println("\n=== Example 2: Virtual Thread with Name ===");
        
        Thread vThread = Thread.ofVirtual()
            .name("my-virtual-thread")
            .start(() -> {
                System.out.println("Thread name: " + Thread.currentThread().getName());
                System.out.println("Is virtual: " + Thread.currentThread().isVirtual());
            });
        
        try {
            vThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void example3_UnstartedVirtualThread() {
        System.out.println("\n=== Example 3: Unstarted Virtual Thread ===");
        
        Thread vThread = Thread.ofVirtual().unstarted(() -> {
            System.out.println("This thread was created but not started immediately");
        });
        
        System.out.println("Thread created but not started yet");
        System.out.println("Thread state: " + vThread.getState());
        
        vThread.start();
        
        try {
            vThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void example4_MultipleVirtualThreads() {
        System.out.println("\n=== Example 4: Multiple Virtual Threads ===");
        
        Thread[] threads = new Thread[5];
        
        for (int i = 0; i < 5; i++) {
            final int threadNum = i;
            threads[i] = Thread.ofVirtual().start(() -> {
                System.out.println("Virtual thread " + threadNum + " executing on: " + 
                    Thread.currentThread());
                try {
                    Thread.sleep(Duration.ofMillis(100));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("Virtual thread " + threadNum + " completed");
            });
        }
        
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void example5_VirtualThreadFactory() {
        System.out.println("\n=== Example 5: Virtual Thread Factory ===");
        
        var factory = Thread.ofVirtual().factory();
        
        Thread vThread1 = factory.newThread(() -> 
            System.out.println("Thread 1: " + Thread.currentThread()));
        Thread vThread2 = factory.newThread(() -> 
            System.out.println("Thread 2: " + Thread.currentThread()));
        
        vThread1.start();
        vThread2.start();
        
        try {
            vThread1.join();
            vThread2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void example6_VirtualThreadVsPlatformThread() {
        System.out.println("\n=== Example 6: Virtual Thread vs Platform Thread ===");
        
        Thread platformThread = Thread.ofPlatform().start(() -> {
            System.out.println("Platform thread: " + Thread.currentThread());
            System.out.println("Is virtual: " + Thread.currentThread().isVirtual());
        });
        
        Thread virtualThread = Thread.ofVirtual().start(() -> {
            System.out.println("Virtual thread: " + Thread.currentThread());
            System.out.println("Is virtual: " + Thread.currentThread().isVirtual());
        });
        
        try {
            platformThread.join();
            virtualThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void example7_VirtualThreadWithExecutor() {
        System.out.println("\n=== Example 7: Virtual Thread Executor ===");
        
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 5; i++) {
                final int taskNum = i;
                executor.submit(() -> {
                    System.out.println("Task " + taskNum + " on: " + Thread.currentThread());
                    return taskNum;
                });
            }
        }
    }

    public static void runAllExamples() {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║           BASIC VIRTUAL THREADS EXAMPLES                   ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        
        example1_SimpleVirtualThread();
        example2_VirtualThreadWithName();
        example3_UnstartedVirtualThread();
        example4_MultipleVirtualThreads();
        example5_VirtualThreadFactory();
        example6_VirtualThreadVsPlatformThread();
        example7_VirtualThreadWithExecutor();
    }
}
