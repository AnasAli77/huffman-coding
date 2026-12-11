import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.ByteBuffer;

public class Decode {

    private final int BUFFER_SIZE = 64 * 1024;
    private int ByteGroupSize;
    private final String inPath;
    private final String outPath;
    private int nOfSymbols = 0;
    // private byte[] buffer = new byte[BUFFER_SIZE];
    private long nOfBytes = 0L;

    private double cr;

    // private long bitsCountHelper;

    public Decode(String inPath, String outPath) {
        this.inPath = inPath;
        this.outPath = outPath;
    }

    public void decompress() throws FileNotFoundException, IOException, ClassNotFoundException {

        BitInputStream in = new BitInputStream(new BufferedInputStream(new FileInputStream(inPath), BUFFER_SIZE));
        BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(outPath), BUFFER_SIZE);
        
        // 1. read BYTE_GROUP_SIZE
        byte[] sizeBytes = in.readNBytes(4);
        ByteGroupSize = ByteBuffer.wrap(sizeBytes).getInt();
        
        // 2. write symbols count
        sizeBytes = in.readNBytes(4);
        nOfSymbols = ByteBuffer.wrap(sizeBytes).getInt();
        
        // 3. read bytes count
        sizeBytes = in.readNBytes(8);
        nOfBytes = ByteBuffer.wrap(sizeBytes).getLong();
        
        // 4. deserialze tree
        TreeSerializer ts = new TreeSerializer(in, null, nOfSymbols);
        Node huffmanTree = ts.readTree(ByteGroupSize);

        int bit;

        while ((nOfBytes > 0) && (bit = in.readBit()) != -1) {
            if (bit == 0) {
                search(huffmanTree.getLeftChild(), in, out);
            } else if (bit == 1) {
                search(huffmanTree.getRightChild(), in, out);
            }
        }

        in.close();
        out.close();
    }

    public void search(Node node, BitInputStream in, BufferedOutputStream out) throws IOException {

        if (node.isLeaFNode()) {

            for(int i = ByteGroupSize; i > 0; i--){
                out.write((byte) (node.getValue() >> ((i-1) * 8)) & 0xFF);
                nOfBytes--;
            }
            return;
        }
        int bit = in.readBit();
        if (bit == 0) {
            search(node.getLeftChild(), in, out);
            return;
        } else if (bit == 1) {
            search(node.getRightChild(), in, out);
            return;
        }
    }

}