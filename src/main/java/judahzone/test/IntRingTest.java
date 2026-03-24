package judahzone.test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

import judahzone.prism.IntRing;
import judahzone.prism.MidiPack;

public class IntRingTest {

    @Test
    void offerPollBasicAndSentinels() {
        // IntRing(3) rounds to power-of-two (4); usable slots = cap-1 = 3
        IntRing ring = new IntRing(3);
        assertTrue(ring.offer(11));
        assertTrue(ring.offer(22));
        assertTrue(ring.offer(33));
        assertFalse(ring.offer(44)); // full
        assertEquals(3, ring.size());
        assertEquals(11, ring.poll());
        assertEquals(22, ring.poll());
        assertEquals(33, ring.poll());
        assertEquals(Integer.MIN_VALUE, ring.poll()); // empty sentinel for poll()
    }

    @Test
    void packHelpersAndExtraction() {
        IntRing ring = new IntRing(4);
        assertTrue(ring.offerAdd(10, 20));
        int packed = ring.pollPack();
        assertNotEquals(0, packed); // not EMPTY
        assertEquals(MidiPack.CMD_ADD, IntRing.cmdType(packed));
        assertEquals(10, IntRing.data1(packed));
        assertEquals(20, IntRing.data2(packed));
        // now empty: pollPack returns EMPTY (0)
        assertEquals(0, ring.pollPack());
    }

    @Test
    void wrapAroundBehavior() {
        IntRing ring = new IntRing(4); // underlying buffer=4, usable=3
        assertTrue(ring.offer(1));
        assertTrue(ring.offer(2));
        assertTrue(ring.offer(3));
        assertEquals(1, ring.poll());
        assertTrue(ring.offer(4)); // wrap-around into slot freed by poll
        assertEquals(2, ring.poll());
        assertEquals(3, ring.poll());
        assertEquals(4, ring.poll());
        assertTrue(ring.isEmpty());
    }

    // Simple concurrency smoke test (SPSC) to ensure no deadlocks under basic load.
    @Test
    void spscConcurrencySmoke() throws Exception {
        final IntRing ring = new IntRing(8);
        final int N = 1000;
        CountDownLatch done = new CountDownLatch(2);

        Thread producer = new Thread(() -> {
            for (int i = 1; i <= N; i++) {
                while (!ring.offer(i)) Thread.yield();
            }
            done.countDown();
        });

        Thread consumer = new Thread(() -> {
            int count = 0;
            while (count < N) {
                int v = ring.poll();
                if (v != Integer.MIN_VALUE) count++;
                else Thread.yield();
            }
            done.countDown();
        });

        producer.start(); consumer.start();
        assertTrue(done.await(2, TimeUnit.SECONDS), "SPSC threads did not finish in time");
    }
}
