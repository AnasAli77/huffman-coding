import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Map;

public class Compress {

    private final int BUFFER_SIZE = 64 * 1024;
    // private final int BYTE_GROUP_SIZE = 1;
    private final String inPath = "abc.txt";
    private final String outPath = "abc.txt.hc";
    // private byte[] buffer = new byte[BUFFER_SIZE];
    private long nOfBytes = 0L;

    private long bitsCountHelper;

    public Compress() {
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

    private void encode(Map<Byte, Code> mp) throws FileNotFoundException, IOException {
        BufferedInputStream in = new BufferedInputStream(new FileInputStream(inPath), BUFFER_SIZE);
        BitOutPutStream out = new BitOutPutStream(new BufferedOutputStream(new FileOutputStream(outPath), BUFFER_SIZE));

        byte[] buffer = new byte[BUFFER_SIZE];

        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
            // this.nOfBytes += bytesRead;

            for (int i = 0; i < bytesRead; i++) {

                Code code = mp.get(buffer[i]);

                for (int j = code.getLen(); j > 0; j--) {
                    System.out.print((code.getCode() >> (j - 1)) & 1);
                    out.writeBit((code.getCode() >> (j - 1)) & 1);
                }

            }
        }

        System.out.println();
        System.out.println("comp ratio:" + (out.getBytesCount() * 1.0 / this.nOfBytes));

        bitsCountHelper = out.getBitsCount();

        in.close();
        out.close();
    }

    private void decode(Node huffmanTree) throws FileNotFoundException, IOException {
        BitInputStream in = new BitInputStream(new BufferedInputStream(new FileInputStream(outPath), BUFFER_SIZE));
        BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream("res.txt"), BUFFER_SIZE);

        int bit;
        while ((this.bitsCountHelper > 0) && (bit = in.readBit()) != -1) {
            bitsCountHelper--;
            if (bit == 0) {
                search(huffmanTree.getLeftChild(), in, out);
            } else if (bit == 1) {
                search(huffmanTree.getRightChild(), in, out);
            }
        }

        in.close();
        out.close();
    }

    private void search(Node node, BitInputStream in, BufferedOutputStream out) throws IOException {

        if (node.isLeaFNode()) {
            out.write(node.getValue());
            return;
        }
        int bit = in.readBit();
        bitsCountHelper--;
        if (bit == 0) {
            search(node.getLeftChild(), in, out);
            return;
        } else if (bit == 1) {
            search(node.getRightChild(), in, out);
            return;
        }
    }

    private long nOfBytes() {
        return this.nOfBytes;
    }

    public static void main(String[] args) {
        Compress com = new Compress();
        HuffmanCoding hc = new HuffmanCoding();
        try {

            int[] freq = com.countByteFreq();
            Node root = hc.buildHuffmanTree(freq);
            // System.out.println(com.nOfBytes());
            Map<Byte, Code> mp = hc.encode();
            com.encode(mp);
            com.decode(root);

        } catch (Exception e) {
        }
    }
}