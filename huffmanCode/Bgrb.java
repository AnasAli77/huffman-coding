import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.ByteBuffer;
import java.util.Map;

public class Bgrb {
    private final int BUFFER_SIZE = 64 * 1024;
    // private final int BYTE_GROUP_SIZE = 1;
    private final String inPath = "gbbct10_old.seq";
    private final String outPath = "gbbct10_old.seq.hc";
    // private byte[] buffer = new byte[BUFFER_SIZE];
    private long nOfBytes = 0L;

    private double cr;

    // private long bitsCountHelper;

    public Bgrb() {
    }

    // public compress(int ByteGroupSize, String path) {
    // // this.path = path;
    // this.BYTE_GROUP_SIZE = ByteGroupSize;
    // }

    private int[] countByteFreq() throws FileNotFoundException, IOException {
        BufferedInputStream in = new BufferedInputStream(new FileInputStream(inPath), BUFFER_SIZE);
        byte[] buffer = new byte[BUFFER_SIZE];
        int[] byteFreq = new int[256];
        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
            this.nOfBytes += bytesRead;
            for (int i = 0; i < bytesRead; i++) {
                // System.out.println(buffer[i]);
                byteFreq[buffer[i] & 0xFF]++;
            }
        }

        in.close();
        return byteFreq;
    }

    private void encode(Map<Byte, Code> mp, Node root, int bitsCount) throws FileNotFoundException, IOException {

        BufferedInputStream in = new BufferedInputStream(new FileInputStream(inPath), BUFFER_SIZE);

        BitOutPutStream out = new BitOutPutStream(new BufferedOutputStream(new FileOutputStream(outPath), BUFFER_SIZE));

        byte[] huffmanTree = objectToBytes(root);

        // 1. Write object size as 4 bytes
        out.writeBytes(ByteBuffer.allocate(4).putInt(huffmanTree.length).array());

        // 2. Write object bytes
        out.writeBytes(huffmanTree);

        // 2. Write bits count
        out.writeBytes(ByteBuffer.allocate(4).putInt(bitsCount).array());

        byte[] buffer = new byte[BUFFER_SIZE];

        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
            // this.nOfBytes += bytesRead;

            for (int i = 0; i < bytesRead; i++) {

                Code code = mp.get(buffer[i]);

                for (int j = code.getLen(); j > 0; j--) {
                    // System.out.print((code.getCode() >> (j - 1)) & 1);
                    out.writeBit((code.getCode() >> (j - 1)) & 1);
                }

            }
        }

        // System.out.println();
        this.cr = (huffmanTree.length + 4 + out.getBytesCount()) * 1.0 / this.nOfBytes;

        in.close();
        out.close();
    }

    private void decode() throws FileNotFoundException, IOException, ClassNotFoundException {

        BitInputStream in = new BitInputStream(new BufferedInputStream(new FileInputStream(outPath), BUFFER_SIZE));
        BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream("result.seq"), BUFFER_SIZE);

        byte[] sizeBytes = in.readNBytes(4);
        int huffmanTreeSize = ByteBuffer.wrap(sizeBytes).getInt();

        // 2. Read the exact object bytes
        byte[] loadedhuffmanTree = in.readNBytes(huffmanTreeSize);

        Node huffmanTree = (Node) bytesToObject(loadedhuffmanTree);

        sizeBytes = in.readNBytes(8);
        long bitsCount = ByteBuffer.wrap(sizeBytes).getLong();

        int bit;

        while ((bitsCount > 0) && (bit = in.readBit()) != -1) {
            bitsCount--;
            if (bit == 0) {
                search(huffmanTree.getLeftChild(), in, out, bitsCount);
            } else if (bit == 1) {
                search(huffmanTree.getRightChild(), in, out, bitsCount);
            }
        }

        in.close();
        out.close();
    }

    private void search(Node node, BitInputStream in, BufferedOutputStream out, long bitsCount) throws IOException {

        if (node.isLeaFNode()) {
            out.write(node.getValue());
            return;
        }
        int bit = in.readBit();
        bitsCount--;
        if (bit == 0) {
            search(node.getLeftChild(), in, out, bitsCount);
            return;
        } else if (bit == 1) {
            search(node.getRightChild(), in, out, bitsCount);
            return;
        }
    }

    private long nOfBytes() {
        return this.nOfBytes;
    }

    private double getCR() {
        return this.cr;
    }

    static byte[] objectToBytes(Object obj) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
        }
        return baos.toByteArray();
    }

    static Object bytesToObject(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return ois.readObject();
        }
    }

    public static void main(String[] args) {
        Bgrb com = new Bgrb();
        HuffmanCoding hc = new HuffmanCoding();
        try {

            long start = System.nanoTime();

            int[] freq = com.countByteFreq();
            Node root = hc.buildHuffmanTree(freq);
            // System.out.println(com.nOfBytes());
            Map<Byte, Code> mp = hc.encode();
            com.encode(mp, root, hc.getBitsCount());

            long end = System.nanoTime();
            long elapsedMs = (end - start) / 1_000_000;
            System.out.println("encode: " + elapsedMs + " ms");

            start = System.nanoTime();
            com.decode();
            end = System.nanoTime();
            elapsedMs = (end - start) / 1_000_000;
            System.out.println("decode: " + elapsedMs + " ms");

            System.out.println("comp ratio:" + com.getCR());

        } catch (Exception e) {
        }
    }
}
