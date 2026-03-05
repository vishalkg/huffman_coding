import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;

public class Encoder {

	private static void fillNwrite_code_table(Node huffman_tree, StringBuilder code, String[] code_table, BufferedWriter output) throws IOException {
		if (huffman_tree.get_msg() != -1){
			if (code.length() == 0) code.append('0');
			code_table[huffman_tree.get_msg()] = code.toString();
			output.write(huffman_tree.get_msg()+" "+code.toString()+"\n");
			return;
		}
		else{
			if (huffman_tree.get_left()!=null) {
				code.append('0');
				fillNwrite_code_table(huffman_tree.get_left(),code,code_table,output);
				code.setLength(code.length() - 1);
			}
			if (huffman_tree.get_right()!=null) {
				code.append('1');
				fillNwrite_code_table(huffman_tree.get_right(),code,code_table,output);
				code.setLength(code.length() - 1);
			}
		}
	}
	
	private static byte[] get_binary_data(ArrayList<Integer> freq_data, String[] code_table) {
		BitSet buff = new BitSet();
		int bitIndex = 0;
		for (int i=0;i<freq_data.size();i++){
			String symbol = code_table[freq_data.get(i)];
			for (int j=0;j<symbol.length();j++){
				if (symbol.charAt(j) == '1')
					buff.set(bitIndex);
				bitIndex++;
			}
		}
		if (bitIndex == 0) return new byte[0];
		int numBytes = (bitIndex + 7) / 8;
		byte[] result = buff.toByteArray();
		if (result.length < numBytes) {
			byte[] padded = new byte[numBytes];
			System.arraycopy(result, 0, padded, 0, result.length);
			return padded;
		}
		return result;
	}

	public static void main (String[] args) throws InterruptedException, IOException {
		/**Read the input file and build the frequency table**/
		File input_file = null;
		Node huffman_tree = new Node(0,-1);

		if (args.length == 0){
			System.out.println("Input not provided ... terminating");
			return;
		}

		input_file = new File(args[0]);
		ArrayList<Integer> freq_data = new ArrayList<>();
		try (BufferedReader reader = new BufferedReader(new FileReader(input_file))) {
			System.out.println("Reading input file ... ");
			String line;
			int lineNum = 0;
			while ((line = reader.readLine())!=null) {
				lineNum++;
				if (!line.equals("")) {
					try {
						int val = Integer.parseInt(line.trim());
						if (val < 0) {
							System.out.println("Error: Negative value " + val + " at line " + lineNum + ". Only non-negative integers are supported.");
							return;
						}
						freq_data.add(val);
					} catch (NumberFormatException e) {
						System.out.println("Error: Invalid integer \"" + line + "\" at line " + lineNum + ". Each line must contain a non-negative integer.");
						return;
					}
				}
			}
		}

		if (freq_data.isEmpty()) {
			System.out.println("Input file is empty or contains no valid data.");
			return;
		}

		int[] freq_table = Gen_huffman_code.build_freq_table(freq_data);

		System.out.print("\nBuilding huffman tree... ");
		huffman_tree = Gen_huffman_code.build_tree_using_4way_heap(freq_table);
		System.out.print("Done.\n");

		System.out.print("Generating code_table.txt .. ");
		String[] code_table = new String[Collections.max(freq_data)+1];
		Arrays.fill(code_table, "-1");
		File code_table_out = new File("code_table.txt");
		BufferedWriter output = new BufferedWriter(new FileWriter(code_table_out));
		output.write(freq_data.size()+"\n");
		fillNwrite_code_table(huffman_tree,new StringBuilder(),code_table,output);
		output.close();
		System.out.print("Done.\n");

		File encoded_out = new File("encoded.bin");
		FileOutputStream fos = new FileOutputStream(encoded_out); 
		System.out.print("Generating encoded.bin .. ");
		fos.write(get_binary_data(freq_data,code_table));
		System.out.print("Done.\n");
		fos.close();

	}
}
