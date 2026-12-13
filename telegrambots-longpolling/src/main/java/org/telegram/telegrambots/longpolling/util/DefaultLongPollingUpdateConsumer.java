package org.telegram.telegrambots.longpolling.util;

import lombok.extern.slf4j.Slf4j;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * A single-threaded {@link LongPollingUpdateConsumer} that processes updates one at a time
 * on a dedicated per-instance background thread.
 *
 * <p>Extend this class and implement {@link #consume(Update)} to handle individual updates.
 * The worker thread is a daemon thread, so it does not keep the JVM alive. A JVM shutdown hook
 * is registered to let already queued updates finish before the JVM terminates.
 * Call {@link #close()} to shut it down explicitly when the bot is deregistered.</p>
 *
 * <p>Updates are queued in an unbounded queue by default, preserving the historical behavior.
 * An unbounded queue can grow until the JVM runs out of memory when updates arrive faster
 * than they are processed. Callers that need backpressure can opt in to a bounded queue by
 * using {@link #DefaultLongPollingUpdateConsumer(int)}. When that queue is full,
 * {@link #consume(List)} blocks the calling thread until there is room for the next update,
 * so the polling loop slows down instead of the queue growing without limits. Processing stays
 * strictly sequential: the calling thread never runs {@link #consume(Update)} itself.</p>
 */
@Slf4j
public abstract class DefaultLongPollingUpdateConsumer implements LongPollingUpdateConsumer {
    private static final long ENQUEUE_TIMEOUT_MILLIS = 100L;
    /**
     * How long a JVM shutdown waits for already queued updates to be processed.
     * Bounded so that a stuck update handler cannot hang the whole JVM shutdown forever.
     */
    private static final long SHUTDOWN_TIMEOUT_MILLIS = TimeUnit.SECONDS.toMillis(10);

    private final ExecutorService updatesProcessorExecutor;
    private final Thread shutdownHook;
    /**
     * Set on the worker thread while {@link #consume(Update)} is running, so {@link #close()}
     * called from inside an update handler does not wait for its own thread to terminate.
     */
    private final ThreadLocal<Boolean> processingUpdate = new ThreadLocal<>();

    /**
     * Creates a consumer with an unbounded queue and a daemon worker thread.
     */
    protected DefaultLongPollingUpdateConsumer() {
        this(createUnboundedExecutor(), true);
    }

    /**
     * Creates a consumer with a bounded queue and a daemon worker thread.
     *
     * @param maxQueueCapacity maximum number of updates waiting to be processed, must be positive
     */
    protected DefaultLongPollingUpdateConsumer(int maxQueueCapacity) {
        this(createBoundedExecutor(maxQueueCapacity), true);
    }

    /**
     * Creates a consumer that uses the given executor to process updates.
     *
     * <p>The executor is shut down by {@link #close()}, but its configuration (including whether
     * its threads are daemon threads) is the caller's responsibility. No shutdown hook is
     * registered for a custom executor.</p>
     *
     * @param updatesProcessorExecutor executor to process updates with, it is shut down by {@link #close()}
     */
    protected DefaultLongPollingUpdateConsumer(ExecutorService updatesProcessorExecutor) {
        this(updatesProcessorExecutor, false);
    }

    private DefaultLongPollingUpdateConsumer(ExecutorService updatesProcessorExecutor, boolean registerShutdownHook) {
        this.updatesProcessorExecutor = Objects.requireNonNull(
                updatesProcessorExecutor, "updatesProcessorExecutor can't be null");
        this.shutdownHook = registerShutdownHook ? registerShutdownHook(updatesProcessorExecutor) : null;
    }

    private static ExecutorService createUnboundedExecutor() {
        return createExecutor(new LinkedBlockingQueue<>());
    }

    private static ExecutorService createBoundedExecutor(int maxQueueCapacity) {
        if (maxQueueCapacity <= 0) {
            throw new IllegalArgumentException("maxQueueCapacity must be positive");
        }

        return createExecutor(new LinkedBlockingQueue<>(maxQueueCapacity));
    }

    private static ExecutorService createExecutor(BlockingQueue<Runnable> queue) {
        return new ThreadPoolExecutor(
                1, 1, 0L, TimeUnit.MILLISECONDS,
                queue,
                createDaemonThreadFactory(),
                DefaultLongPollingUpdateConsumer::waitForQueueRoom
        );
    }

    private static ThreadFactory createDaemonThreadFactory() {
        ThreadFactory defaultThreadFactory = Executors.defaultThreadFactory();
        return runnable -> {
            Thread thread = defaultThreadFactory.newThread(runnable);
            thread.setDaemon(true);
            return thread;
        };
    }

    /**
     * Applies backpressure: waits for room in the queue instead of rejecting the update.
     * <p>
     * The calling thread never runs the update itself, so processing stays sequential.
     * </p>
     */
    private static void waitForQueueRoom(Runnable runnable, ThreadPoolExecutor executor) {
        while (!executor.isShutdown()) {
            try {
                if (executor.getQueue().offer(runnable, ENQUEUE_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)) {
                    return;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RejectedExecutionException("Interrupted while waiting to enqueue update", e);
            }
        }

        throw new RejectedExecutionException("Executor has been shut down");
    }

    private static Thread registerShutdownHook(ExecutorService executor) {
        Thread hook = new Thread(
                () -> shutdownAndAwaitTermination(executor),
                "telegram-bot-update-consumer-shutdown"
        );

        try {
            Runtime.getRuntime().addShutdownHook(hook);
            return hook;
        } catch (IllegalStateException | SecurityException e) {
            log.warn("Unable to register a shutdown hook; queued updates may be lost on JVM shutdown", e);
            return null;
        }
    }

    private static void shutdownAndAwaitTermination(ExecutorService executor) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(SHUTDOWN_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)) {
                log.warn("Timed out after {} ms waiting for queued updates to be processed",
                        SHUTDOWN_TIMEOUT_MILLIS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Interrupted while waiting for queued updates to be processed", e);
        }
    }

    @Override
    public void consume(List<Update> updates) {
        updates.forEach(update -> {
            try {
                updatesProcessorExecutor.execute(() -> {
                    processingUpdate.set(Boolean.TRUE);
                    try {
                        consume(update);
                    } finally {
                        processingUpdate.remove();
                    }
                });
            } catch (RejectedExecutionException ignored) {
                // Executor has been shut down via close(); incoming updates are discarded
            }
        });
    }

    public abstract void consume(Update update);

    @Override
    public void close() {
        updatesProcessorExecutor.shutdown();
        if (shutdownHook == null || Boolean.TRUE.equals(processingUpdate.get())) {
            // Nothing to drain explicitly: a non-daemon worker keeps the JVM alive until it is done.
            // If close() was called from the worker thread itself, waiting for termination would
            // block that thread; queued updates are still processed and the shutdown hook (if any)
            // keeps the JVM alive until they are done.
            return;
        }
        shutdownAndAwaitTermination(updatesProcessorExecutor);
        removeShutdownHook();
    }

    private void removeShutdownHook() {
        if (shutdownHook == null) {
            return;
        }

        try {
            Runtime.getRuntime().removeShutdownHook(shutdownHook);
        } catch (IllegalStateException ignored) {
            // The JVM is already shutting down and the hook is about to run (or has run)
        }
    }
}
