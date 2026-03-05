import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

class D_aryHeapTest {

    @Test
    void testInsertAndDelMinWith4Way() {
        D_aryHeap heap = new D_aryHeap(10, 4);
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
        D_aryHeap heap = new D_aryHeap(10, 4);
        assertTrue(heap.is_empty());
        heap.insert(new Node(5, 0));
        assertFalse(heap.is_empty());
        heap.del_min();
        assertTrue(heap.is_empty());
    }

    @Test
    void testSingleElement() {
        D_aryHeap heap = new D_aryHeap(10, 4);
        heap.insert(new Node(42, 0));
        assertFalse(heap.is_empty());
        Node n = heap.del_min();
        assertNotNull(n);
        assertEquals(42, n.get_freq());
        assertTrue(heap.is_empty());
    }

    @Test
    void testEqualFrequencies() {
        D_aryHeap heap = new D_aryHeap(10, 4);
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
        D_aryHeap heap = new D_aryHeap(10, 4);
        heap.insert(new Node(5, 0));
        heap.insert(new Node(3, 1));
        heap.insert(new Node(8, 2));
        Node root = heap.get_root();
        assertNotNull(root);
        assertEquals(3, root.get_freq());
        // getSize should still include all 3 elements (offset 3 + 3 = 6)
        assertEquals(6, heap.getSize());
    }

    @Test
    void testDelMinOnEmpty() {
        D_aryHeap heap = new D_aryHeap(10, 4);
        assertNull(heap.del_min());
    }

    @Test
    void testWith2Way() {
        D_aryHeap heap = new D_aryHeap(10, 2);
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
    void testWith8Way() {
        D_aryHeap heap = new D_aryHeap(20, 8);
        int[] freqs = {10, 3, 7, 1, 15, 2, 9, 4, 12, 6};
        for (int f : freqs) {
            heap.insert(new Node(f, f));
        }
        int prev = -1;
        while (!heap.is_empty()) {
            Node n = heap.del_min();
            assertNotNull(n);
            assertTrue(n.get_freq() >= prev);
            prev = n.get_freq();
        }
    }

    @Test
    void testManyElements() {
        Random rng = new Random(54321);
        int n = 100;
        D_aryHeap heap = new D_aryHeap(n, 4);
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
