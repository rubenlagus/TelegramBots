package org.telegram.telegrambots.longpolling.util;

import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

public class TestDefaultLongPollingUpdateConsumer {

    @Test
    public void testUpdatesProcessedOnSeparateThread() throws Exception {
        Thread callingThread = Thread.currentThread();
        AtomicReference<Thread> processingThread = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        DefaultLongPollingUpdateConsumer consumer = new DefaultLongPollingUpdateConsumer() {
            @Override
            public void consume(Update update) {
                processingThread.set(Thread.currentThread());
                latch.countDown();
            }
        };

        Update update = new Update();
        update.setUpdateId(1);
        consumer.consume(List.of(update));

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertNotSame(callingThread, processingThread.get());

        consumer.close();
    }

    @Test
    public void testEachInstanceHasOwnExecutor() throws Exception {
        CountDownLatch latch1 = new CountDownLatch(1);
        CountDownLatch latch2 = new CountDownLatch(1);
        AtomicReference<Thread> thread1 = new AtomicReference<>();
        AtomicReference<Thread> thread2 = new AtomicReference<>();

        DefaultLongPollingUpdateConsumer consumer1 = new DefaultLongPollingUpdateConsumer() {
            @Override
            public void consume(Update update) {
                thread1.set(Thread.currentThread());
                latch1.countDown();
            }
        };

        DefaultLongPollingUpdateConsumer consumer2 = new DefaultLongPollingUpdateConsumer() {
            @Override
            public void consume(Update update) {
                thread2.set(Thread.currentThread());
                latch2.countDown();
            }
        };

        Update update = new Update();
        update.setUpdateId(1);
        consumer1.consume(List.of(update));
        consumer2.consume(List.of(update));

        assertTrue(latch1.await(5, TimeUnit.SECONDS));
        assertTrue(latch2.await(5, TimeUnit.SECONDS));
        assertNotSame(thread1.get(), thread2.get());

        consumer1.close();
        consumer2.close();
    }

    @Test
    public void testCloseStopsProcessing() throws Exception {
        CountDownLatch firstLatch = new CountDownLatch(1);
        AtomicBoolean secondProcessed = new AtomicBoolean(false);

        DefaultLongPollingUpdateConsumer consumer = new DefaultLongPollingUpdateConsumer() {
            @Override
            public void consume(Update update) {
                if (update.getUpdateId() == 1) {
                    firstLatch.countDown();
                } else {
                    secondProcessed.set(true);
                }
            }
        };

        Update update1 = new Update();
        update1.setUpdateId(1);
        consumer.consume(List.of(update1));
        assertTrue(firstLatch.await(5, TimeUnit.SECONDS));

        consumer.close();

        Update update2 = new Update();
        update2.setUpdateId(2);
        consumer.consume(List.of(update2));

        Thread.sleep(200);
        assertFalse(secondProcessed.get(), "No updates should be processed after close()");
    }

    @Test
    public void testUpdatesProcessedInOrder() throws Exception {
        List<Integer> processed = new CopyOnWriteArrayList<>();
        CountDownLatch latch = new CountDownLatch(3);

        DefaultLongPollingUpdateConsumer consumer = new DefaultLongPollingUpdateConsumer() {
            @Override
            public void consume(Update update) {
                processed.add(update.getUpdateId());
                latch.countDown();
            }
        };

        Update u1 = new Update(); u1.setUpdateId(1);
        Update u2 = new Update(); u2.setUpdateId(2);
        Update u3 = new Update(); u3.setUpdateId(3);
        consumer.consume(List.of(u1, u2, u3));

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals(List.of(1, 2, 3), processed);

        consumer.close();
    }

    @Test
    public void testConsumerOneDoesNotBlockConsumerTwo() throws Exception {
        CountDownLatch blockingLatch = new CountDownLatch(1);
        CountDownLatch consumer2Latch = new CountDownLatch(1);

        DefaultLongPollingUpdateConsumer blockingConsumer = new DefaultLongPollingUpdateConsumer() {
            @Override
            public void consume(Update update) {
                awaitLatch(blockingLatch);
            }
        };

        DefaultLongPollingUpdateConsumer consumer2 = new DefaultLongPollingUpdateConsumer() {
            @Override
            public void consume(Update update) {
                consumer2Latch.countDown();
            }
        };

        Update update = new Update();
        update.setUpdateId(1);
        blockingConsumer.consume(List.of(update));
        consumer2.consume(List.of(update));

        assertTrue(consumer2Latch.await(5, TimeUnit.SECONDS),
                "consumer2 should process independently of the blocked consumer1");

        blockingLatch.countDown();
        blockingConsumer.close();
        consumer2.close();
    }

    @Test
    public void testDefaultWorkerThreadIsDaemon() throws Exception {
        AtomicReference<Thread> processingThread = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        DefaultLongPollingUpdateConsumer consumer = new DefaultLongPollingUpdateConsumer() {
            @Override
            public void consume(Update update) {
                processingThread.set(Thread.currentThread());
                latch.countDown();
            }
        };

        Update update = new Update();
        update.setUpdateId(1);
        consumer.consume(List.of(update));

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertTrue(processingThread.get().isDaemon(), "The default executor must not prevent JVM shutdown");

        consumer.close();
    }

    @Test
    public void testShutdownHookIsRegisteredForOwnedExecutorsOnly() throws Exception {
        DefaultLongPollingUpdateConsumer defaultConsumer = new DefaultLongPollingUpdateConsumer() {
            @Override
            public void consume(Update update) {
            }
        };
        DefaultLongPollingUpdateConsumer customExecutorConsumer = new DefaultLongPollingUpdateConsumer(
                Executors.newSingleThreadExecutor()) {
            @Override
            public void consume(Update update) {
            }
        };

        Thread hook = shutdownHookOf(defaultConsumer);
        assertNotNull(hook, "Daemon consumers need a shutdown hook to drain queued updates");
        assertNull(shutdownHookOf(customExecutorConsumer),
                "A custom executor is the caller's responsibility, so no shutdown hook is registered");

        defaultConsumer.close();
        customExecutorConsumer.close();
        assertFalse(Runtime.getRuntime().removeShutdownHook(hook), "close() must remove the shutdown hook");
    }

    @Test
    public void testShutdownHookDrainsQueuedUpdates() throws Exception {
        CountDownLatch firstStarted = new CountDownLatch(1);
        CountDownLatch releaseFirst = new CountDownLatch(1);
        CountDownLatch allProcessed = new CountDownLatch(3);

        DefaultLongPollingUpdateConsumer consumer = new DefaultLongPollingUpdateConsumer() {
            @Override
            public void consume(Update update) {
                if (update.getUpdateId() == 1) {
                    firstStarted.countDown();
                    awaitLatch(releaseFirst);
                }
                allProcessed.countDown();
            }
        };

        consumer.consume(updates(1, 2, 3));
        assertTrue(firstStarted.await(5, TimeUnit.SECONDS));

        Thread hook = shutdownHookOf(consumer);
        assertNotNull(hook);
        Thread hookRunner = new Thread(hook);
        hookRunner.setDaemon(true);
        hookRunner.start();
        hookRunner.join(300);
        assertTrue(hookRunner.isAlive(), "The shutdown hook must wait for queued updates to be processed");

        releaseFirst.countDown();
        hookRunner.join(5000);
        assertFalse(hookRunner.isAlive(), "The shutdown hook must return once the queue is drained");
        assertTrue(allProcessed.await(5, TimeUnit.SECONDS));

        consumer.close();
    }

    @Test
    @SuppressWarnings("resource") // close() is invoked from the closer thread below
    public void testCloseDrainsQueuedUpdates() throws Exception {
        CountDownLatch firstStarted = new CountDownLatch(1);
        CountDownLatch releaseFirst = new CountDownLatch(1);
        CountDownLatch allProcessed = new CountDownLatch(3);

        DefaultLongPollingUpdateConsumer consumer = new DefaultLongPollingUpdateConsumer() {
            @Override
            public void consume(Update update) {
                if (update.getUpdateId() == 1) {
                    firstStarted.countDown();
                    awaitLatch(releaseFirst);
                }
                allProcessed.countDown();
            }
        };

        consumer.consume(updates(1, 2, 3));
        assertTrue(firstStarted.await(5, TimeUnit.SECONDS));

        Thread closer = new Thread(consumer::close);
        closer.setDaemon(true);
        closer.start();
        closer.join(300);
        assertTrue(closer.isAlive(), "close() must wait for queued updates to be processed");

        releaseFirst.countDown();
        closer.join(5000);
        assertFalse(closer.isAlive());
        assertTrue(allProcessed.await(5, TimeUnit.SECONDS));
    }

    @Test
    @SuppressWarnings("resource") // close() is invoked from the update handler below
    public void testCloseFromUpdateHandlerDoesNotBlockItsOwnThread() throws Exception {
        CountDownLatch closeReturned = new CountDownLatch(1);
        CountDownLatch secondProcessed = new CountDownLatch(1);

        DefaultLongPollingUpdateConsumer consumer = new DefaultLongPollingUpdateConsumer() {
            @Override
            public void consume(Update update) {
                if (update.getUpdateId() == 1) {
                    close();
                    closeReturned.countDown();
                } else {
                    secondProcessed.countDown();
                }
            }
        };

        consumer.consume(updates(1, 2));

        assertTrue(closeReturned.await(5, TimeUnit.SECONDS), "close() must not wait for its own thread");
        assertTrue(secondProcessed.await(5, TimeUnit.SECONDS),
                "Updates queued before close() must still be processed");
    }

    @Test
    public void testBoundedQueueBlocksProducer() throws Exception {
        CountDownLatch firstStarted = new CountDownLatch(1);
        CountDownLatch releaseFirst = new CountDownLatch(1);
        List<Integer> processed = new CopyOnWriteArrayList<>();

        DefaultLongPollingUpdateConsumer consumer = new DefaultLongPollingUpdateConsumer(1) {
            @Override
            public void consume(Update update) {
                if (update.getUpdateId() == 1) {
                    firstStarted.countDown();
                    awaitLatch(releaseFirst);
                }
                processed.add(update.getUpdateId());
            }
        };

        Thread producer = new Thread(() -> consumer.consume(updates()));
        producer.setDaemon(true);
        producer.start();

        assertTrue(firstStarted.await(5, TimeUnit.SECONDS));
        producer.join(300);
        assertTrue(producer.isAlive(),
                "consume() must block when the queue is full instead of dropping or running updates");

        releaseFirst.countDown();
        producer.join(5000);
        assertFalse(producer.isAlive());
        assertEquals(List.of(1, 2, 3, 4, 5), processed);

        consumer.close();
    }

    @Test
    @SuppressWarnings("resource") // close() is invoked from the closer thread below
    public void testCloseUnblocksProducerWaitingForQueueRoom() throws Exception {
        CountDownLatch firstStarted = new CountDownLatch(1);
        CountDownLatch releaseFirst = new CountDownLatch(1);

        DefaultLongPollingUpdateConsumer consumer = new DefaultLongPollingUpdateConsumer(1) {
            @Override
            public void consume(Update update) {
                if (update.getUpdateId() == 1) {
                    firstStarted.countDown();
                    awaitLatch(releaseFirst);
                }
            }
        };

        Thread producer = new Thread(() -> consumer.consume(updates()));
        producer.setDaemon(true);
        producer.start();

        assertTrue(firstStarted.await(5, TimeUnit.SECONDS));
        producer.join(300);
        assertTrue(producer.isAlive(), "consume() should be waiting for room in the queue");

        Thread closer = new Thread(consumer::close);
        closer.setDaemon(true);
        closer.start();

        producer.join(5000);
        assertFalse(producer.isAlive(), "close() must not leave the producer blocked forever");

        releaseFirst.countDown();
        closer.join(5000);
        assertFalse(closer.isAlive());
    }

    private static List<Update> updates() {
        return updates(1, 2, 3, 4, 5);
    }

    private static List<Update> updates(int... updateIds) {
        List<Update> updates = new ArrayList<>();
        for (int updateId : updateIds) {
            Update update = new Update();
            update.setUpdateId(updateId);
            updates.add(update);
        }
        return updates;
    }

    private static Thread shutdownHookOf(DefaultLongPollingUpdateConsumer consumer) throws Exception {
        Field field = DefaultLongPollingUpdateConsumer.class.getDeclaredField("shutdownHook");
        field.setAccessible(true);
        return (Thread) field.get(consumer);
    }

    /**
     * Blocks the calling thread until the latch is released.
     * <p>
     * Used from {@link DefaultLongPollingUpdateConsumer#consume(Update)} implementations, which
     * cannot declare checked exceptions, so an interrupt is converted into an unchecked one.
     * </p>
     */
    private static void awaitLatch(CountDownLatch latch) {
        try {
            if (!latch.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Latch was not released within 5 seconds");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for latch", e);
        }
    }
}
