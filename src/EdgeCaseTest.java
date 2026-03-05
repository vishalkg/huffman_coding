import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

class EdgeCaseTest {

    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;
    private ByteArrayOutputStream capturedOut;

    @BeforeEach
    void setUp() {
        capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        System.setErr(originalErr);
        new File("code_table.txt").delete();
        new File("encoded.bin").delete();
        new File("decoded.txt").delete();
        new File("test_edge_input.txt").delete();
    }

    private void writeInputFile(String filename, String content) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            bw.write(content);
        }
    }

    private List<Integer> readOutputFile(String filename) throws IOException {
        List<Integer> result = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.isEmpty()) {
                    result.add(Integer.parseInt(line.trim()));
                }
            }
        }
        return result;
    }

    @Test
    void testEmptyInput() throws Exception {
        writeInputFile("test_edge_input.txt", "");
        // Should not throw - should print a message about empty input
        Encoder.main(new String[]{"test_edge_input.txt"});
        String output = capturedOut.toString();
        assertTrue(output.toLowerCase().contains("empty") || output.toLowerCase().contains("no"),
            "Empty input should produce a message about empty/no data");
        // encoded.bin should not be created
        assertFalse(new File("encoded.bin").exists() && new File("encoded.bin").length() > 0,
            "Empty input should not produce meaningful encoded output");
    }

    @Test
    void testSingleLineInput() throws Exception {
        writeInputFile("test_edge_input.txt", "42\n");
        Encoder.main(new String[]{"test_edge_input.txt"});
        assertTrue(new File("code_table.txt").exists());
        assertTrue(new File("encoded.bin").exists());
        Decoder.main(new String[]{"encoded.bin", "code_table.txt"});
        assertTrue(new File("decoded.txt").exists());
        List<Integer> decoded = readOutputFile("decoded.txt");
        assertEquals(1, decoded.size());
        assertEquals(42, decoded.get(0));
    }

    @Test
    void testLargeNumbers() throws Exception {
        String content = "999999\n888888\n999999\n777777\n888888\n";
        writeInputFile("test_edge_input.txt", content);
        Encoder.main(new String[]{"test_edge_input.txt"});
        Decoder.main(new String[]{"encoded.bin", "code_table.txt"});
        List<Integer> decoded = readOutputFile("decoded.txt");
        int[] expected = {999999, 888888, 999999, 777777, 888888};
        assertEquals(expected.length, decoded.size());
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], decoded.get(i));
        }
    }

    @Test
    void testAllSameSymbol() throws Exception {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            sb.append("7\n");
        }
        writeInputFile("test_edge_input.txt", sb.toString());
        Encoder.main(new String[]{"test_edge_input.txt"});
        Decoder.main(new String[]{"encoded.bin", "code_table.txt"});
        List<Integer> decoded = readOutputFile("decoded.txt");
        assertEquals(100, decoded.size());
        for (int val : decoded) {
            assertEquals(7, val);
        }
    }
}
