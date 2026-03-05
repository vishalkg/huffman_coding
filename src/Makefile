JUNIT_JAR = lib/junit-platform-console-standalone.jar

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

test: all BinaryHeapTest.class D_aryHeapTest.class PairingHeapTest.class HuffmanTreeTest.class RoundtripTest.class EdgeCaseTest.class
	java -jar $(JUNIT_JAR) --class-path . --scan-classpath --disable-banner

BinaryHeapTest.class: BinaryHeapTest.java
	javac -d . -classpath .:$(JUNIT_JAR) BinaryHeapTest.java

D_aryHeapTest.class: D_aryHeapTest.java
	javac -d . -classpath .:$(JUNIT_JAR) D_aryHeapTest.java

PairingHeapTest.class: PairingHeapTest.java
	javac -d . -classpath .:$(JUNIT_JAR) PairingHeapTest.java

HuffmanTreeTest.class: HuffmanTreeTest.java
	javac -d . -classpath .:$(JUNIT_JAR) HuffmanTreeTest.java

RoundtripTest.class: RoundtripTest.java
	javac -d . -classpath .:$(JUNIT_JAR) RoundtripTest.java

EdgeCaseTest.class: EdgeCaseTest.java
	javac -d . -classpath .:$(JUNIT_JAR) EdgeCaseTest.java

clean:
	rm -rf ./*.class
	rm -f encoded.bin decoded.txt code_table.txt test_input.txt test_edge_input.txt
