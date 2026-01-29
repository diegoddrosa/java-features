# Java 21 Virtual Threads Examples

This package contains comprehensive examples demonstrating Java 21's Virtual Threads feature, from basic usage to advanced patterns.

## Overview

Virtual Threads are lightweight threads introduced in Java 21 (JEP 444) that dramatically reduce the cost of creating and managing threads. They enable applications to handle massive concurrency with simple, synchronous code.

## Running the Examples

### Interactive Mode
```bash
./gradlew run
```

### Run Specific Examples
```bash
# Basic examples
java -cp build/classes/java/main com.example.java_features.virtualthreads.VirtualThreadsDemo basic

# Intermediate examples
java -cp build/classes/java/main com.example.java_features.virtualthreads.VirtualThreadsDemo intermediate

# Advanced examples
java -cp build/classes/java/main com.example.java_features.virtualthreads.VirtualThreadsDemo advanced

# All examples
java -cp build/classes/java/main com.example.java_features.virtualthreads.VirtualThreadsDemo all
```

## Examples Structure

### 1. Basic Examples (`BasicVirtualThreads.java`)
- **Simple Virtual Thread**: Creating and starting a basic virtual thread
- **Named Virtual Threads**: Setting custom names for debugging
- **Unstarted Threads**: Creating threads without immediately starting them
- **Multiple Virtual Threads**: Managing multiple concurrent virtual threads
- **Virtual Thread Factory**: Using factories for thread creation
- **Platform vs Virtual**: Comparing platform and virtual threads
- **Virtual Thread Executor**: Using executor services with virtual threads

### 2. Intermediate Examples (`IntermediateVirtualThreads.java`)
- **Structured Concurrency**: Using `StructuredTaskScope` for coordinated tasks
- **Shutdown on Success**: Racing multiple tasks and using the first result
- **CompletableFuture Integration**: Combining virtual threads with futures
- **Blocking Operations**: Demonstrating non-blocking behavior of virtual threads
- **CountDownLatch**: Coordinating multiple threads with latches
- **CyclicBarrier**: Synchronizing threads at a common barrier point
- **Semaphore**: Controlling access to limited resources
- **Parallel Processing**: Processing collections with virtual threads

### 3. Advanced Examples (`AdvancedVirtualThreads.java`)
- **Performance Comparison**: Benchmarking platform vs virtual threads
- **HTTP Client**: Making concurrent HTTP requests efficiently
- **Producer-Consumer**: Implementing classic concurrency patterns
- **ThreadLocal**: Understanding thread-local storage with virtual threads
- **Exception Handling**: Managing failures in structured concurrency
- **Recursive Decomposition**: Breaking down tasks recursively
- **Rate Limiting**: Controlling request rates with semaphores
- **Work Distribution**: Simulating work-stealing patterns

## Key Concepts

### What are Virtual Threads?
- Lightweight threads managed by the JVM (not the OS)
- Can create millions of virtual threads
- Automatically unmounted during blocking operations
- Remounted when ready to continue execution

### Virtual Threads vs Platform Threads

| Aspect | Platform Threads | Virtual Threads |
|--------|-----------------|-----------------|
| Stack Size | 1-2 MB | ~1 KB |
| Creation Cost | High | Very Low |
| Maximum Count | ~Thousands | Millions |
| OS Mapping | 1:1 | M:N |
| Pooling | Required | Not needed |

### When to Use Virtual Threads

**Good Use Cases:**
- I/O-bound operations (network, file, database)
- High concurrency requirements
- Blocking operations
- Request-per-thread model
- Microservices with many concurrent requests

**Not Ideal For:**
- CPU-intensive computations
- When you need precise thread pinning control
- Legacy code with extensive synchronized blocks

## Best Practices

1. **Don't Pool Virtual Threads**: Create new ones as needed - they're cheap!
2. **Use Structured Concurrency**: Leverage `StructuredTaskScope` for related tasks
3. **Avoid Long Synchronized Blocks**: They can pin virtual threads to carrier threads
4. **Minimize ThreadLocal Usage**: Consider `ScopedValue` instead
5. **Monitor Thread Pinning**: Use `-Djdk.tracePinnedThreads=full` for debugging

## Structured Concurrency

Structured concurrency treats multiple concurrent tasks as a single unit of work:

```java
try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
    var task1 = scope.fork(() -> fetchUser());
    var task2 = scope.fork(() -> fetchOrders());
    
    scope.join();           // Wait for all tasks
    scope.throwIfFailed();  // Propagate failures
    
    return new Result(task1.get(), task2.get());
}
```

Benefits:
- Automatic cleanup and cancellation
- Clear error propagation
- Easier to reason about concurrent code
- No leaked threads

## Performance Characteristics

Virtual threads excel at I/O-bound workloads:

- **10,000 blocking tasks**: Virtual threads ~10x faster than platform thread pools
- **Memory usage**: Dramatically lower with virtual threads
- **Throughput**: Can handle millions of concurrent connections
- **Latency**: Similar to platform threads for individual operations

## Monitoring and Debugging

### Enable Virtual Thread Tracking
```bash
java -Djdk.tracePinnedThreads=full YourApp
```

### JFR Events
Virtual threads emit Java Flight Recorder events:
- `jdk.VirtualThreadStart`
- `jdk.VirtualThreadEnd`
- `jdk.VirtualThreadPinned`

### Thread Dumps
Virtual threads appear in thread dumps with `#` prefix:
```
"VirtualThread-1" #123 virtual
```

## Migration Guide

1. **Identify I/O-bound services** - Best candidates for migration
2. **Replace ExecutorService** - Use `Executors.newVirtualThreadPerTaskExecutor()`
3. **Remove thread pooling** - Create virtual threads per task
4. **Test thoroughly** - Behavior changes can be subtle
5. **Monitor performance** - Measure before and after

## Common Pitfalls

1. **Using virtual threads for CPU-bound tasks** - No benefit, use parallel streams
2. **Pooling virtual threads** - Defeats the purpose, creates overhead
3. **Excessive ThreadLocal usage** - Can be expensive with millions of threads
4. **Long synchronized blocks** - Pins virtual threads to carrier threads
5. **Assuming always faster** - Profile your specific workload

## Requirements

- Java 21 or later
- Enable preview features if using early Java 21 builds:
  ```bash
  java --enable-preview YourApp
  ```

## Additional Resources

- [JEP 444: Virtual Threads](https://openjdk.org/jeps/444)
- [JEP 453: Structured Concurrency](https://openjdk.org/jeps/453)
- [Java 21 Documentation](https://docs.oracle.com/en/java/javase/21/)

## License

This code is provided as educational examples for learning Java 21 Virtual Threads.
