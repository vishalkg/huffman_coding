all: Node.class PairNode.class BinaryHeap.class PairingHeap.class D_aryHeap.class Gen_huffman_code.class Encoder.class Decoder.class

Node.class: Node.java
	javac -d . -classpath . Node.java

PairNode.class: PairNode.java
	javac -d . -classpath . PairNode.java

BinaryHeap.class: BinaryHeap.java
	javac -d . -classpath . BinaryHeap.java

PairingHeap.class: PairingHeap.java
	javac -d . -classpath . PairingHeap.java

D_aryHeap.class: D_aryHeap.java
	javac -d . -classpath . D_aryHeap.java

Gen_huffman_code.class: Gen_huffman_code.java
	javac -d . -classpath . Gen_huffman_code.java

Encoder.class: Encoder.java
	javac -d . -classpath . Encoder.java

Decoder.class: Decoder.java
	javac -d . -classpath . Decoder.java

clean:
	rm -rf ./*.class
	rm -f encoded.bin decoded.txt code_table.txt
