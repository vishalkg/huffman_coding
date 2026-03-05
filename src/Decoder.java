import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Decoder {

	public static void add_node(Node huff, int msg, String code){
		if (code.length()==1){
			Node leaf = new Node(0,msg);
			if (code.charAt(0)=='0')
				huff.set_left(leaf);
			else
				huff.set_right(leaf);
			return;
		}
		else {
			if (code.charAt(0)=='0') {
				if (huff.get_left()==null)
					huff.set_left(new Node(0,-1));
				add_node(huff.get_left(),msg,code.substring(1));
			}
			else {
				if (huff.get_right()==null)
					huff.set_right(new Node(0,-1));
				add_node(huff.get_right(), msg, code.substring(1));
			}
		}

	}

	public static int build_huffTree_using_codeTable_txt(Node huff, String file) throws IOException {
		int totalSymbols = 0;
		System.out.print("Reading code_table.txt .. ");
		File input = new File(file);
		try (BufferedReader br = new BufferedReader(new FileReader(input))) {
			String line;
			boolean firstLine = true;
			while ((line = br.readLine())!=null){
				if (firstLine) {
					totalSymbols = Integer.parseInt(line.trim());
					firstLine = false;
					continue;
				}
				String[] parts = line.split(" ");
				int msg = Integer.parseInt(parts[0]);
				String code = parts[1];
				add_node(huff,msg,code);
			}
		}
		return totalSymbols;
	}

	public static void main(String[] args) throws IOException {

		if (args.length < 2){
			System.out.println("Please check .. not all inputs provided");
			System.out.println("Inputs:");
			System.out.println("   -args[0]: encoded.bin");
			System.out.println("   -args[1]: code_table.txt");
			return;
		}
		
		System.out.print("Building huffman tree from code_table.txt .. \n");
		Node huffman_tree = new Node(0,-1);
		int totalSymbols = build_huffTree_using_codeTable_txt(huffman_tree, args[1]);
		System.out.print("Done.\n");

		System.out.print("Reading encoded.bin .. ");
		byte[] code_bin = Files.readAllBytes(Paths.get(args[0]));
		System.out.print("Done.\n");
		
		System.out.print("Generating decoded.txt .. ");;
		File decoded = new File("decoded.txt");
		BufferedWriter output = new BufferedWriter(new FileWriter(decoded));
		Node curr = huffman_tree;
		int symbolsDecoded = 0;

		// Handle single-symbol case: tree root is internal with leaf as left child only
		boolean singleSymbol = (huffman_tree.get_left() != null && huffman_tree.get_right() == null
				&& huffman_tree.get_left().get_msg() != -1);

		for (int i=0;i<code_bin.length && symbolsDecoded < totalSymbols;i++){
			int j = 0;
			int b = code_bin[i] & 0xFF;
			while (j<8 && symbolsDecoded < totalSymbols){
				if (singleSymbol) {
					// For single-symbol trees, every '0' bit decodes one symbol
					int next_bit = (b>>j) & 0x1;
					if (next_bit==0) {
						output.write(huffman_tree.get_left().get_msg()+"\n");
						symbolsDecoded++;
					}
					j++;
				} else {
					if (curr.get_msg()!=-1){
						output.write(curr.get_msg()+"\n");
						symbolsDecoded++;
						curr = huffman_tree;
					}
					else{
						int next_bit = (b>>j) & 0x1;
						if (next_bit==1)
							curr = curr.get_right();
						else
							curr = curr.get_left();
						j++;
					}
				}
			}
		}
		// Handle case where last symbol ends exactly at the last bit
		if (!singleSymbol && curr.get_msg()!=-1 && symbolsDecoded < totalSymbols){
			output.write(curr.get_msg()+"\n");
			symbolsDecoded++;
		}
		output.close();
		System.out.println("Done.\n");
	}
}
