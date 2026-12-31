# Huffman File Compression Tool

A Java 25 file compression and decompression tool implementing **Huffman Coding** with configurable **n-byte symbol grouping**, bit-level I/O, tree serialization, a **JavaFX desktop UI**, and a **CLI interface**.

*(The repository also includes a standalone algorithm solution in `p1/` for Weighted Job Scheduling.)*

---

## Features

- **N-Byte Symbol Grouping:** Compress files using 1-byte or multi-byte (`n`-byte) symbol chunks (`ByteSequence`), padded with `0` bytes on the final partial chunk and trimmed back to exact original byte length on decompression.
- **Custom `.hc` Binary Format:** Stores metadata header + pre-order bit-serialized Huffman tree + bit-packed encoded payload.
- **Dual Mode Entry Point:**
  - **JavaFX GUI** (`Main` with no arguments or `.\mvnw.cmd javafx:run`): Minimal single-window UI with file picker, byte group size spinner (`1–8`), background worker execution, elapsed time, and compression ratio display.
  - **CLI Mode** (`Main c <file> <n>` / `Main d <file.hc>`): Scriptable command-line compression and decompression.
- **Zero-Setup Build & Run:** Configured with Maven Wrapper (`mvnw.cmd`) and `javafx-maven-plugin` targeting JDK 25 and JavaFX 25.

---

## Quick Start

From the project root (`c:\Users\PCCV\Desktop\all code files\huffman`):

### Launch the JavaFX GUI
```powershell
.\mvnw.cmd javafx:run
```

### Run via CLI
```powershell
# 1. Compile
.\mvnw.cmd compile

# 2. Compress a file (e.g., huffmanCode\abc.txt with byte group size = 1)
java -cp target\classes Main c huffmanCode\abc.txt 1

# 3. Decompress the generated .hc file
java -cp target\classes Main d huffmanCode\23010300.1.abc.txt.hc
```

- **Compressed output naming:** `23010300.<n>.<filename>.hc` (created alongside the input file).
- **Decompressed output naming:** `extracted.<baseName>` (strips trailing `.hc`, created alongside the input file).

---

## Project Structure

```text
huffman/
├── pom.xml
├── mvnw.cmd
├── .mvn/wrapper/maven-wrapper.properties
├── huffmanCode/
│   ├── Main.java              # GUI/CLI entry point & compress/decompress orchestration
│   ├── HuffmanUI.java         # JavaFX Application (single-window UI + background Task)
│   ├── Encode.java            # N-byte frequency counting & file compression
│   ├── Decode.java            # Header parsing, tree deserialization & decompression
│   ├── HuffmanCoding.java     # PriorityQueue tree builder, DFS code generator & Code record
│   ├── Node.java              # Huffman tree Node & NodeComparator
│   ├── ByteSequence.java      # Immutable byte[] wrapper with precomputed hashCode
│   ├── TreeSerializer.java    # Pre-order bit-level Huffman tree serializer/deserializer
│   ├── BitOutPutStream.java   # Bit-buffered OutputStream writer
│   ├── BitInputStream.java    # Bit-buffered InputStream reader
│   ├── abc.txt                # Sample 12-byte test input
│   └── huffman_23010300.jar   # Packaged JAR artifact
└── p1/
    └── Main.java              # Standalone Weighted Job Scheduling solution
```

---

## Architecture & Work Done

### 1. Compression & Decompression Pipeline (`huffmanCode/`)

- **[`Main.java`](huffmanCode/Main.java)**
  - Launches `HuffmanUI` via `Application.launch(HuffmanUI.class, args)` when `args.length == 0`.
  - Runs CLI compress (`c <inPath> <n>`) or decompress (`d <inPath>`) when arguments are provided.
  - Exposes shared `compress(Path inPath, int n)` and `decompress(Path inPath)` static helpers used by both CLI and GUI, returning timing (`ms`), compression ratio, and output path.

- **[`HuffmanUI.java`](huffmanCode/HuffmanUI.java)**
  - JavaFX `Application` with a `FileChooser` (`Browse...`), `Spinner<Integer>` for byte group size `n` (`1–8`), **Compress** and **Decompress** buttons, `ProgressIndicator`, and a read-only `TextArea` for status and compression stats.
  - Executes compression/decompression inside a daemon `javafx.concurrent.Task<String>` so the UI remains responsive on large files.

- **[`Encode.java`](huffmanCode/Encode.java)**
  - Uses a 64 KB (`64 * 1024`) `BufferedInputStream` / `BufferedOutputStream`.
  - `countNByteFreq()`: Reads the input file in `BYTE_GROUP_SIZE` chunks into a `Map<ByteSequence, Long>`, padding any trailing partial chunk with `0` bytes, and tracks total `nOfBytes` and unique `nOfSymbols`.
  - `compress(Map<ByteSequence, Code> mp, Node root)`: Writes the `.hc` header, serializes the Huffman tree, streams each `n`-byte chunk's variable-length bit code via `BitOutPutStream`, and computes compression ratio `cr = outBytes / inBytes`.

- **[`Decode.java`](huffmanCode/Decode.java)**
  - `decompress()`: Reads the `.hc` header (`ByteGroupSize`, `nOfSymbols`, `nOfBytes`), reconstructs the Huffman tree with `TreeSerializer`, handles single-symbol (single-leaf) files directly, and traverses the tree bit-by-bit (`0` = left, `1` = right) until `nOfBytes` original bytes are written.

- **[`HuffmanCoding.java`](huffmanCode/HuffmanCoding.java)**
  - `buildHuffmanTree(Map<ByteSequence, Long> mp)`: Builds the Huffman tree using a `PriorityQueue<Node>` ordered by `NodeComparator`.
  - `encode()`: Traverses the tree via DFS to produce `Map<ByteSequence, Code>` (packing prefix bits into `byte[]` inside the `Code(int len, byte[] bits)` record) and accumulates total encoded bit count.

- **[`Node.java`](huffmanCode/Node.java) & [`ByteSequence.java`](huffmanCode/ByteSequence.java)**
  - `Node` stores `ByteSequence val`, `long freq`, and `l`/`r` child pointers; `NodeComparator` compares frequencies via `Long.compare`.
  - `ByteSequence` wraps `byte[]` with `Arrays.equals` and a precomputed `Arrays.hashCode` for fast `HashMap` lookups.

- **[`TreeSerializer.java`](huffmanCode/TreeSerializer.java)**
  - `writeTree(Node node, int nOfBytes)` / `readTree(int nOfBytes)`: Encodes/decodes the Huffman tree in pre-order (`1` bit followed by `nOfBytes * 8` raw symbol bits for a leaf; `0` bit followed by left and right subtrees for an internal node).

- **[`BitOutPutStream.java`](huffmanCode/BitOutPutStream.java) & [`BitInputStream.java`](huffmanCode/BitInputStream.java)**
  - `BitOutPutStream`: Accumulates bits into an 8-bit buffer, flushes full bytes to the underlying `OutputStream`, pads the final partial byte with trailing `0` bits on `close()`, and tracks written bit/byte counts.
  - `BitInputStream`: Reads individual bits MSB-first from an `InputStream` and supports raw `readNBytes(int n)` for header fields.

### `.hc` Binary File Format

| Offset / Order | Field | Size | Description |
| :--- | :--- | :--- | :--- |
| 1 | `BYTE_GROUP_SIZE` | 4 bytes (`int`) | Number of bytes per symbol (`n`) |
| 2 | `nOfSymbols` | 4 bytes (`int`) | Count of unique leaf symbols in the tree |
| 3 | `nOfBytes` | 8 bytes (`long`) | Exact original uncompressed file size in bytes |
| 4 | Serialized Tree | Variable (bits) | Pre-order bit-stream (`1` + symbol bits for leaf, `0` for internal) |
| 5 | Encoded Payload | Variable (bits) | Concatenated Huffman bit codes (last byte zero-padded) |

### 2. Build Configuration (`pom.xml`, `mvnw.cmd`)

- Configured Maven (`com.huffman:huffman-ui:1.0.0`) with `<maven.compiler.release>25</maven.compiler.release>`, `org.openjfx:javafx-controls:25`, `<sourceDirectory>huffmanCode</sourceDirectory>`, and `javafx-maven-plugin` (`mainClass` = `Main`).
- Added Maven Wrapper (`mvnw.cmd` + `.mvn/wrapper/maven-wrapper.properties`) so the project builds and runs without a global Maven or JavaFX SDK installation.

---

## Standalone Algorithm (`p1/`)

- **[`p1/Main.java`](p1/Main.java)** — Weighted Job Scheduling solution:
  - `Solution.sortArraysWithEndTime(...)`: Sorts `startTime`, `endTime`, and `profit` together by ascending `endTime` (tie-breaking by `startTime`).
  - `Solution.floorIndex(int[] arr, int target)`: Binary search returning the latest non-overlapping job index (`arr[mid] <= target`).
  - `Solution.jobScheduling(...)`: 1D dynamic programming (`dp[i] = Math.max(dp[i - 1], profit[i - 1] + dp[prv + 1])`).
  - **Complexity:** `O(n log n)` time (sorting + `n` binary searches), `O(n)` space.
