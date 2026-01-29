package com.example.java_features.virtualthreads;

import java.util.Scanner;

public class VirtualThreadsDemo {

    public static void main(String[] args) {
        printWelcome();
        
        if (args.length > 0) {
            runSpecificExample(args[0]);
        } else {
            runInteractiveMenu();
        }
    }
    
    private static void printWelcome() {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                            ║");
        System.out.println("║         JAVA 21 VIRTUAL THREADS DEMONSTRATION              ║");
        System.out.println("║                                                            ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("Virtual Threads are lightweight threads introduced in Java 21");
        System.out.println("that dramatically reduce the cost of creating and managing");
        System.out.println("threads, enabling massive concurrency.");
        System.out.println();
    }
    
    private static void runInteractiveMenu() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        
        while (running) {
            printMenu();
            System.out.print("Enter your choice: ");
            
            String choice = scanner.nextLine().trim();
            System.out.println();
            
            switch (choice) {
                case "1" -> BasicVirtualThreads.runAllExamples();
                case "2" -> IntermediateVirtualThreads.runAllExamples();
                case "3" -> AdvancedVirtualThreads.runAllExamples();
                case "4" -> runAllExamples();
                case "5" -> printKeyConceptsGuide();
                case "6" -> printBestPractices();
                case "0" -> {
                    System.out.println("Thank you for exploring Virtual Threads!");
                    running = false;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
            
            if (running) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }
        
        scanner.close();
    }
    
    private static void printMenu() {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                      MAIN MENU                             ║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");
        System.out.println("║  1. Basic Examples                                         ║");
        System.out.println("║     - Simple virtual thread creation                       ║");
        System.out.println("║     - Thread naming and properties                         ║");
        System.out.println("║     - Virtual thread factories                             ║");
        System.out.println("║     - Comparison with platform threads                     ║");
        System.out.println("║                                                            ║");
        System.out.println("║  2. Intermediate Examples                                  ║");
        System.out.println("║     - Structured concurrency                               ║");
        System.out.println("║     - Thread coordination (Latch, Barrier, Semaphore)     ║");
        System.out.println("║     - CompletableFuture integration                        ║");
        System.out.println("║     - Blocking operations handling                         ║");
        System.out.println("║                                                            ║");
        System.out.println("║  3. Advanced Examples                                      ║");
        System.out.println("║     - Performance benchmarks                               ║");
        System.out.println("║     - HTTP client with virtual threads                     ║");
        System.out.println("║     - Producer-consumer patterns                           ║");
        System.out.println("║     - Exception handling strategies                        ║");
        System.out.println("║     - Rate limiting and work distribution                  ║");
        System.out.println("║                                                            ║");
        System.out.println("║  4. Run All Examples                                       ║");
        System.out.println("║                                                            ║");
        System.out.println("║  5. Key Concepts Guide                                     ║");
        System.out.println("║  6. Best Practices                                         ║");
        System.out.println("║                                                            ║");
        System.out.println("║  0. Exit                                                   ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
    }
    
    private static void runSpecificExample(String arg) {
        switch (arg.toLowerCase()) {
            case "basic" -> BasicVirtualThreads.runAllExamples();
            case "intermediate" -> IntermediateVirtualThreads.runAllExamples();
            case "advanced" -> AdvancedVirtualThreads.runAllExamples();
            case "all" -> runAllExamples();
            default -> {
                System.out.println("Unknown argument: " + arg);
                System.out.println("Valid arguments: basic, intermediate, advanced, all");
            }
        }
    }
    
    private static void runAllExamples() {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║              RUNNING ALL EXAMPLES                          ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        
        BasicVirtualThreads.runAllExamples();
        System.out.println("\n" + "=".repeat(60) + "\n");
        
        IntermediateVirtualThreads.runAllExamples();
        System.out.println("\n" + "=".repeat(60) + "\n");
        
        AdvancedVirtualThreads.runAllExamples();
        
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║           ALL EXAMPLES COMPLETED!                          ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
    }
    
    private static void printKeyConceptsGuide() {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║              KEY CONCEPTS GUIDE                            ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println();
        
        System.out.println("1. WHAT ARE VIRTUAL THREADS?");
        System.out.println("   - Lightweight threads managed by the JVM, not the OS");
        System.out.println("   - Can create millions of virtual threads");
        System.out.println("   - Mounted on platform threads (carrier threads) when executing");
        System.out.println();
        
        System.out.println("2. VIRTUAL THREADS vs PLATFORM THREADS");
        System.out.println("   Platform Threads:");
        System.out.println("   - Heavy (1-2 MB stack size)");
        System.out.println("   - Limited by OS resources (~thousands)");
        System.out.println("   - 1:1 mapping with OS threads");
        System.out.println();
        System.out.println("   Virtual Threads:");
        System.out.println("   - Lightweight (~1 KB)");
        System.out.println("   - Millions can be created");
        System.out.println("   - M:N mapping (many virtual to few platform threads)");
        System.out.println();
        
        System.out.println("3. HOW VIRTUAL THREADS WORK");
        System.out.println("   - Created by Thread.ofVirtual() or Executors.newVirtualThreadPerTaskExecutor()");
        System.out.println("   - Automatically unmounted during blocking operations");
        System.out.println("   - Remounted when ready to continue");
        System.out.println("   - No thread pooling needed!");
        System.out.println();
        
        System.out.println("4. STRUCTURED CONCURRENCY");
        System.out.println("   - Treats multiple tasks as a single unit of work");
        System.out.println("   - Ensures all subtasks complete before parent continues");
        System.out.println("   - Automatic cleanup and cancellation");
        System.out.println("   - Uses StructuredTaskScope");
        System.out.println();
        
        System.out.println("5. WHEN TO USE VIRTUAL THREADS");
        System.out.println("   ✓ I/O-bound operations (network, file, database)");
        System.out.println("   ✓ High concurrency requirements");
        System.out.println("   ✓ Blocking operations");
        System.out.println("   ✓ Request-per-thread model");
        System.out.println();
        System.out.println("   ✗ CPU-intensive tasks (use platform threads or parallel streams)");
        System.out.println("   ✗ When you need thread pinning control");
        System.out.println();
        
        System.out.println("6. BLOCKING OPERATIONS");
        System.out.println("   Virtual threads handle blocking gracefully:");
        System.out.println("   - Thread.sleep()");
        System.out.println("   - I/O operations");
        System.out.println("   - Lock acquisition");
        System.out.println("   - Blocking queue operations");
        System.out.println();
    }
    
    private static void printBestPractices() {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                 BEST PRACTICES                             ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println();
        
        System.out.println("1. CREATING VIRTUAL THREADS");
        System.out.println("   ✓ Use Thread.ofVirtual().start() for simple cases");
        System.out.println("   ✓ Use Executors.newVirtualThreadPerTaskExecutor() for task submission");
        System.out.println("   ✓ Don't pool virtual threads - create new ones as needed");
        System.out.println();
        
        System.out.println("2. AVOID THREAD POOLING");
        System.out.println("   ✗ Don't use fixed thread pools with virtual threads");
        System.out.println("   ✓ Create a new virtual thread for each task");
        System.out.println("   ✓ Virtual threads are cheap - don't reuse them");
        System.out.println();
        
        System.out.println("3. SYNCHRONIZED BLOCKS");
        System.out.println("   ⚠ Synchronized blocks can pin virtual threads");
        System.out.println("   ✓ Consider using ReentrantLock instead");
        System.out.println("   ✓ Keep synchronized blocks short");
        System.out.println();
        
        System.out.println("4. THREAD-LOCAL VARIABLES");
        System.out.println("   ⚠ ThreadLocal works but can be expensive with many virtual threads");
        System.out.println("   ✓ Consider using ScopedValue (Java 21+)");
        System.out.println("   ✓ Minimize ThreadLocal usage");
        System.out.println();
        
        System.out.println("5. STRUCTURED CONCURRENCY");
        System.out.println("   ✓ Use StructuredTaskScope for related tasks");
        System.out.println("   ✓ Ensures proper cleanup and error handling");
        System.out.println("   ✓ Makes concurrent code easier to understand");
        System.out.println();
        
        System.out.println("6. MONITORING AND DEBUGGING");
        System.out.println("   ✓ Use JFR (Java Flight Recorder) for profiling");
        System.out.println("   ✓ Enable virtual thread events: -Djdk.tracePinnedThreads=full");
        System.out.println("   ✓ Monitor carrier thread pool size");
        System.out.println();
        
        System.out.println("7. MIGRATION STRATEGY");
        System.out.println("   ✓ Start with I/O-bound services");
        System.out.println("   ✓ Replace ExecutorService with virtual thread executor");
        System.out.println("   ✓ Test thoroughly - behavior changes are subtle");
        System.out.println("   ✓ Monitor performance and resource usage");
        System.out.println();
        
        System.out.println("8. COMMON PITFALLS");
        System.out.println("   ✗ Using virtual threads for CPU-bound tasks");
        System.out.println("   ✗ Pooling virtual threads");
        System.out.println("   ✗ Excessive use of ThreadLocal");
        System.out.println("   ✗ Long-running synchronized blocks");
        System.out.println("   ✗ Assuming virtual threads are always faster");
        System.out.println();
    }
}
