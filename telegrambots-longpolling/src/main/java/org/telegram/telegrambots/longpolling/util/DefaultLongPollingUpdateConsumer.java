package org.telegram.telegrambots.longpolling.util;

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
 * The executor is a daemon thread, so it will not prevent JVM shutdown.
 * Call {@link #close()} to shut it down explicitly when the bot is deregistered.</p>
 *
 * <p>Updates are queued in a bounded queue. When the queue is full, {@link #consume(List)}
 * blocks the calling thread until there is room for the next update, so the polling loop slows
 * down instead of the queue growing without limits. Processing stays strictly sequential:
 * the calling thread never runs {@link #consume(Update)} itself.</p>
 */
public abstract class DefaultLongPollingUpdateConsumer implements LongPollingUpdateConsumer {
    private static final int DEFAULT_MAX_QUEUE_CAPACITY = 1024;
    private static final long ENQUEUE_TIMEOUT_MILLIS = 100L;

    private final ExecutorService updatesProcessorExecutor;

    /**
     * Creates a consumer with a bounded queue of {@value #DEFAULT_MAX_QUEUE_CAPACITY} updates.
     */
    protected DefaultLongPollingUpdateConsumer() {
        this(DEFAULT_MAX_QUEUE_CAPACITY);
    }

    /**
     * Creates a consumer with a bounded queue of the given capacity.
     *
     * @param maxQueueCapacity maximum number of updates waiting to be processed, must be positive
     */
    protected DefaultLongPollingUpdateConsumer(int maxQueueCapacity) {
        this(createExecutor(maxQueueCapacity));
    }

    /**
     * Creates a consumer that uses the given executor to process updates.
     *
     * @param updatesProcessorExecutor executor to process updates with, it is shut down by {@link #close()}
     */
    protected DefaultLongPollingUpdateConsumer(ExecutorService updatesProcessorExecutor) {
        this.updatesProcessorExecutor = Objects.requireNonNull(
                updatesProcessorExecutor, "updatesProcessorExecutor can't be null");
    }

    private static ExecutorService createExecutor(int maxQueueCapacity) {
        if (maxQueueCapacity <= 0) {
            throw new IllegalArgumentException("maxQueueCapacity must be positive");
        }

        BlockingQueue<Runnable> queue = new LinkedBlockingQueue<>(maxQueueCapacity);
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

    @Override
    public void consume(List<Update> updates) {
        updates.forEach(update -> {
            try {
                updatesProcessorExecutor.execute(() -> consume(update));
            } catch (RejectedExecutionException ignored) {
                // Executor has been shut down via close(); incoming updates are discarded
            }
        });
    }

    public abstract void consume(Update update);

    @Override
    public void close() {
        updatesProcessorExecutor.shutdown();
    }
}
