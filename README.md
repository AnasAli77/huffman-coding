# Huffman & Algorithms Workspace Summary

This document describes the work currently implemented in this folder (`huffman`).

---

## Directory Structure

```text
huffman/
├── huffmanCode/
│   ├── Compress.java
│   ├── HuffmanCoding.java
│   ├── Node.java
│   ├── abc.txt
│   └── tempCodeRunnerFile.java
└── p1/
    └── Main.java
```

*(Also contains `.idea/` IDE configuration and `.github/modernize/` runtime hook files.)*

---

## 1. `huffmanCode/` — Huffman Coding (Work in Progress)

An in-progress Java implementation of Huffman file compression, currently covering byte frequency counting and Huffman tree construction.

### Components

- **[`Node.java`](huffmanCode/Node.java)**
  - `Node`: Represents a node in the Huffman tree with fields for the byte value (`val`), frequency (`freq`), and child pointers (`l`, `r`). Provides `getValue()`, `getFreq()`, `getLeftChild()`, `getRightChild()`, and `isLeaFNode()`.
  - `NodeComparator`: Package-private `Comparator<Node>` that orders nodes by ascending frequency (`Long.compare`).

- **[`HuffmanCoding.java`](huffmanCode/HuffmanCoding.java)**
  - `buildHuffmanTree(int[] byteFreq)`: Builds the Huffman tree from a 256-entry byte frequency table. Adds a leaf `Node` for every byte with `byteFreq[i] > 0` into a `PriorityQueue<Node>`, then repeatedly polls the two lowest-frequency nodes and merges them into a new parent node until one root remains.

- **[`HuffmanUI.java`](huffmanCode/HuffmanUI.java)**
  - Minimal JavaFX single-window UI with a file picker (`FileChooser`), byte group size (`n`) `Spinner`, **Compress** / **Decompress** buttons, background `Task` execution with a `ProgressIndicator`, and a status/stats `TextArea`.
- **[`Main.java`](huffmanCode/Main.java)**
  - Entry point: launches `HuffmanUI` when run with no arguments, or runs CLI mode (`c <file> <n>` / `d <file.hc>`) when arguments are provided.
- **[`Compress.java`](huffmanCode/Compress.java)** / **[`Encode.java`](huffmanCode/Encode.java)** / **[`Decode.java`](huffmanCode/Decode.java)**
  - Reads an input file (currently hardcoded to `"abc.txt"`) using a `BufferedInputStream` with a 64 KB (`64 * 1024`) buffer.
  - `countByteFreq()`: Counts occurrences of each unsigned byte (`buffer[i] & 0xFF`) into an `int[256]` array and tracks the total byte count in `nOfBytes`.
  - `main(String[] args)`: Currently instantiates `Compress`, prints `5`, and runs `countByteFreq()`.

- **[`abc.txt`](huffmanCode/abc.txt)**
  - Sample 3-byte test input containing `abc`.

- **[`tempCodeRunnerFile.java`](huffmanCode/tempCodeRunnerFile.java)**
  - Empty (0-byte) scratch file.

### Current Status & Remaining Work

- **Implemented:** Byte frequency counting (`Compress.countByteFreq`) and Huffman tree construction (`HuffmanCoding.buildHuffmanTree`).
- **Not yet implemented:** Wiring `Compress` to `HuffmanCoding`, generating prefix bit-codes by traversing the tree, writing the header/compressed bitstream to an output file, and decompression.

---

## 2. `p1/` — Weighted Job Scheduling

- **[`Main.java`](p1/Main.java)**
  - A standalone Java solution for the **Weighted Job Scheduling** problem (selecting non-overlapping jobs to maximize total profit).
  - `Solution.sortArraysWithEndTime(...)`: Sorts `startTime`, `endTime`, and `profit` together in ascending order of `endTime` (breaking ties by `startTime`).
  - `Solution.floorIndex(int[] arr, int target)`: Binary search returning the largest index where `arr[mid] <= target` (or `-1` if none).
  - `Solution.jobScheduling(...)`: Computes the maximum profit using 1D dynamic programming (`dp[i] = Math.max(dp[i - 1], profit[i - 1] + dp[prv + 1])`).
  - `Main.main(...)`: Reads `n` followed by `n` lines of `startTime endTime profit` from standard input and prints the maximum profit.

### Complexity (`Main.java`)

- **Time Complexity:** `O(n log n)` — sorting `n` jobs by end time takes `O(n log n)`, and the DP loop runs `n` iterations with an `O(log n)` binary search (`floorIndex`) per iteration.
- **Space Complexity:** `O(n)` — for the input arrays (`startTime`, `endTime`, `profit`), temporary sorting arrays (`order`, `st`, `et`, `p`), and the `dp` array of size `n + 1`.

