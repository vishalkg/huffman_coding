import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

class RoundtripTest {

    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;

    @BeforeEach
    void setUp() {
        // Suppress stdout during encoder/decoder runs
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        System.setErr(originalErr);
        // Clean up generated files
        new File("code_table.txt").delete();
        new File("encoded.bin").delete();
        new File("decoded.txt").delete();
        new File("test_input.txt").delete();
    }

    private void writeInputFile(String filename, int[] values) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            for (int v : values) {
                bw.write(v + "\n");
            }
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

    private void runRoundtrip(int[] input) throws Exception {
        writeInputFile("test_input.txt", input);
        Encoder.main(new String[]{"test_input.txt"});
        assertTrue(new File("code_table.txt").exists(), "code_table.txt should be created");
        assertTrue(new File("encoded.bin").exists(), "encoded.bin should be created");
        Decoder.main(new String[]{"encoded.bin", "code_table.txt"});
        assertTrue(new File("decoded.txt").exists(), "decoded.txt should be created");
        List<Integer> decoded = readOutputFile("decoded.txt");
        assertEquals(input.length, decoded.size(), "Decoded output should have same number of symbols");
        for (int i = 0; i < input.length; i++) {
            assertEquals(input[i], decoded.get(i), "Mismatch at position " + i);
        }
    }

    @Test
    void testSmallInputRoundtrip() throws Exception {
        int[] input = {0, 2245, 0, 999999, 2245, 0, 0, 2245, 2245, 34, 446, 34, 446, 34, 999999, 2};
        runRoundtrip(input);
    }

    @Test
    void testTwoSymbolRoundtrip() throws Exception {
        int[] input = {1, 2, 1, 2};
        runRoundtrip(input);
    }

    @Test
    void testSingleSymbolRoundtrip() throws Exception {
        int[] input = {5, 5, 5};
        runRoundtrip(input);
    }

    @Test
    void testManySymbolsRoundtrip() throws Exception {
        // Generate input with ~20 different symbols
        int[] symbols = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9,
                         10, 50, 100, 200, 500, 1000, 5000, 10000, 50000, 99999};
        int[] input = new int[60];
        for (int i = 0; i < input.length; i++) {
            input[i] = symbols[i % symbols.length];
        }
        runRoundtrip(input);
    }
}
