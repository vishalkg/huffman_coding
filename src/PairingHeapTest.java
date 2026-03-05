import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

class PairingHeapTest {

    @Test
    void testInsertAndDelMin() {
        PairingHeap heap = new PairingHeap();
        int[] freqs = {5, 3, 8, 1, 4};
        for (int f : freqs) {
            heap.insert(new Node(f, f));
        }
        int[] expected = {1, 3, 4, 5, 8};
        for (int e : expected) {
            Node n = heap.del_min();
            assertNotNull(n);
            assertEquals(e, n.get_freq());
        }
    }

    @Test
    void testIsEmpty() {
        PairingHeap heap = new PairingHeap();
        assertTrue(heap.is_empty());
        heap.insert(new Node(5, 0));
        assertFalse(heap.is_empty());
        heap.del_min();
        assertTrue(heap.is_empty());
    }

    @Test
    void testSingleElement() {
        PairingHeap heap = new PairingHeap();
        heap.insert(new Node(42, 0));
        assertFalse(heap.is_empty());
        Node n = heap.del_min();
        assertNotNull(n);
        assertEquals(42, n.get_freq());
        assertTrue(heap.is_empty());
    }

    @Test
    void testEqualFrequencies() {
        PairingHeap heap = new PairingHeap();
        heap.insert(new Node(7, 0));
        heap.insert(new Node(7, 1));
        heap.insert(new Node(7, 2));
        List<Integer> msgs = new ArrayList<>();
        while (!heap.is_empty()) {
            Node n = heap.del_min();
            assertNotNull(n);
            assertEquals(7, n.get_freq());
            msgs.add(n.get_msg());
        }
        assertEquals(3, msgs.size());
        Collections.sort(msgs);
        assertEquals(List.of(0, 1, 2), msgs);
    }

    @Test
    void testGetRoot() {
        PairingHeap heap = new PairingHeap();
        heap.insert(new Node(5, 0));
        heap.insert(new Node(3, 1));
        heap.insert(new Node(8, 2));
        PairNode root = heap.get_root();
        assertNotNull(root);
        assertEquals(3, root.get_freq());
    }

    @Test
    void testDelMinOnEmpty() {
        PairingHeap heap = new PairingHeap();
        assertNull(heap.del_min());
    }

    @Test
    void testGetRootOnEmpty() {
        PairingHeap heap = new PairingHeap();
        assertNull(heap.get_root());
    }

    @Test
    void testManyElements() {
        Random rng = new Random(99999);
        int n = 100;
        PairingHeap heap = new PairingHeap();
        for (int i = 0; i < n; i++) {
            heap.insert(new Node(rng.nextInt(10000), i));
        }
        int prev = -1;
        for (int i = 0; i < n; i++) {
            Node node = heap.del_min();
            assertNotNull(node);
            assertTrue(node.get_freq() >= prev, "Extraction order must be non-decreasing");
            prev = node.get_freq();
        }
        assertTrue(heap.is_empty());
    }
}
