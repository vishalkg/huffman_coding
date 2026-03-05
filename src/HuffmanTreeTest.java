import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

class HuffmanTreeTest {

    /**
     * Traverse the Huffman tree and collect leaf node codes into a map.
     * msg -> binary code string
     */
    private static void collectCodes(Node node, StringBuilder code, Map<Integer, String> codeMap) {
        if (node == null) return;
        if (node.get_msg() != -1) {
            // Leaf node
            String c = code.length() == 0 ? "0" : code.toString();
            codeMap.put(node.get_msg(), c);
            return;
        }
        code.append('0');
        collectCodes(node.get_left(), code, codeMap);
        code.setLength(code.length() - 1);
        code.append('1');
        collectCodes(node.get_right(), code, codeMap);
        code.setLength(code.length() - 1);
    }

    private static Map<Integer, String> getCodes(Node root) {
        Map<Integer, String> codeMap = new HashMap<>();
        collectCodes(root, new StringBuilder(), codeMap);
        return codeMap;
    }

    /**
     * Build a frequency table from an array of symbols, setting Gen_huffman_code.count.
     */
    private static int[] buildFreqTable(int[] symbols) {
        ArrayList<Integer> freqData = new ArrayList<>();
        for (int s : symbols) {
            freqData.add(s);
        }
        return Gen_huffman_code.build_freq_table(freqData);
    }

    /**
     * Check that no code is a prefix of another code (prefix-free property).
     */
    private static void assertPrefixFree(Map<Integer, String> codeMap) {
        String[] codes = codeMap.values().toArray(new String[0]);
        for (int i = 0; i < codes.length; i++) {
            for (int j = 0; j < codes.length; j++) {
                if (i != j) {
                    assertFalse(codes[j].startsWith(codes[i]),
                        "Code \"" + codes[i] + "\" is a prefix of \"" + codes[j] + "\"");
                }
            }
        }
    }

    @Test
    void testBinaryHeapTreePrefixFree() {
        int[] symbols = {0, 0, 0, 0, 1, 1, 2, 3, 3, 3};
        int[] freqTable = buildFreqTable(symbols);
        Node root = Gen_huffman_code.build_tree_using_binary_heap(freqTable);
        Map<Integer, String> codes = getCodes(root);
        assertEquals(4, codes.size());
        assertPrefixFree(codes);
    }

    @Test
    void testPairingHeapTreePrefixFree() {
        int[] symbols = {0, 0, 0, 0, 1, 1, 2, 3, 3, 3};
        int[] freqTable = buildFreqTable(symbols);
        Node root = Gen_huffman_code.build_tree_using_pairing_heap(freqTable);
        Map<Integer, String> codes = getCodes(root);
        assertEquals(4, codes.size());
        assertPrefixFree(codes);
    }

    @Test
    void test4WayHeapTreePrefixFree() {
        int[] symbols = {0, 0, 0, 0, 1, 1, 2, 3, 3, 3};
        int[] freqTable = buildFreqTable(symbols);
        Node root = Gen_huffman_code.build_tree_using_4way_heap(freqTable);
        Map<Integer, String> codes = getCodes(root);
        assertEquals(4, codes.size());
        assertPrefixFree(codes);
    }

    @Test
    void testMoreFrequentShorterCodes() {
        // Symbol 0 appears 10 times, symbol 1 appears 5, symbol 2 appears 1
        int[] symbols = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 2};
        int[] freqTable = buildFreqTable(symbols);
        Node root = Gen_huffman_code.build_tree_using_binary_heap(freqTable);
        Map<Integer, String> codes = getCodes(root);

        // Symbol 0 (freq 10) should have code length <= symbol 2 (freq 1)
        assertTrue(codes.get(0).length() <= codes.get(2).length(),
            "More frequent symbol should have shorter or equal code");
        // Symbol 1 (freq 5) should have code length <= symbol 2 (freq 1)
        assertTrue(codes.get(1).length() <= codes.get(2).length(),
            "More frequent symbol should have shorter or equal code");
    }

    @Test
    void testSingleSymbolTree() {
        int[] symbols = {5, 5, 5};
        int[] freqTable = buildFreqTable(symbols);
        Node root = Gen_huffman_code.build_tree_using_binary_heap(freqTable);
        assertNotNull(root);
        // Root should be internal (msg == -1)
        assertEquals(-1, root.get_msg());
        // Left child should be the leaf
        assertNotNull(root.get_left());
        assertEquals(5, root.get_left().get_msg());
        // Right child should be null for single-symbol tree
        assertNull(root.get_right());
        // Code for symbol 5 should be "0"
        Map<Integer, String> codes = getCodes(root);
        assertEquals(1, codes.size());
        assertEquals("0", codes.get(5));
    }

    @Test
    void testTwoSymbolTree() {
        int[] symbols = {1, 2, 1, 2};
        int[] freqTable = buildFreqTable(symbols);
        Node root = Gen_huffman_code.build_tree_using_binary_heap(freqTable);
        Map<Integer, String> codes = getCodes(root);
        assertEquals(2, codes.size());
        // Each should get a 1-bit code
        for (String code : codes.values()) {
            assertEquals(1, code.length(), "Two-symbol tree should produce 1-bit codes");
        }
    }

    @Test
    void testBuildFreqTable() {
        ArrayList<Integer> freqData = new ArrayList<>();
        freqData.add(0);
        freqData.add(2245);
        freqData.add(0);
        freqData.add(999999);
        int[] table = Gen_huffman_code.build_freq_table(freqData);
        // table should be at least size 1000000
        assertTrue(table.length >= 1000000);
        assertEquals(2, table[0]);
        assertEquals(1, table[2245]);
        assertEquals(1, table[999999]);
        // count should be 3 unique symbols
        assertEquals(3, Gen_huffman_code.count);
    }

    @Test
    void testBuildFreqTableEmpty() {
        ArrayList<Integer> freqData = new ArrayList<>();
        int[] table = Gen_huffman_code.build_freq_table(freqData);
        assertEquals(0, table.length);
        assertEquals(0, Gen_huffman_code.count);
    }
}
