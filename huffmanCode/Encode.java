import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class Encode {

    private final int BUFFER_SIZE = 64 * 1024;
    private final int BYTE_GROUP_SIZE;
    private final String inPath;
    private final String outPath;
    private byte[] buffer = new byte[BUFFER_SIZE];
    private long nOfBytes = 0L;
    private double cr;
    private int nOfSymbols = 0;

    // private static final long[] BYTE_MASKS = {
    //         0L,
    //         0xFFL,
    //         0xFFFFL,
    //         0xFFFFFFL,
    //         0xFFFFFFFFL,
    //         0xFFFFFFFFFFL,
    //         0xFFFFFFFFFFFFL,
    //         0xFFFFFFFFFFFFFFL,
    //         0xFFFFFFFFFFFFFFFFL
    // };

    public Encode(String inPath, String outPath) {
        this.inPath = inPath;
        this.outPath = outPath;
        this.BYTE_GROUP_SIZE = 1;
    }

    public Encode(String inPath, String outPath, int ByteGroupSize) {
        this.inPath = inPath;
        this.outPath = outPath;
        this.BYTE_GROUP_SIZE = ByteGroupSize;
    }

    public int[] countByteFreq() throws FileNotFoundException, IOException {
        BufferedInputStream in = new BufferedInputStream(new FileInputStream(inPath), BUFFER_SIZE);

        int[] byteFreq = new int[256];
        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
            this.nOfBytes += bytesRead;
            for (int i = 0; i < bytesRead; i++) {
                byteFreq[buffer[i] & 0xFF]++;
            }
        }

        in.close();
        return byteFreq;
    }

    public Map<ByteSequence, Long> countNByteFreq() throws FileNotFoundException, IOException {
        BufferedInputStream in = new BufferedInputStream(new FileInputStream(inPath), BUFFER_SIZE);

        Map<ByteSequence, Long> freq = new HashMap<>();
        byte[] chunk = new byte[BYTE_GROUP_SIZE];
        int byteCount = 0;

        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
            this.nOfBytes += bytesRead;
            for (int i = 0; i < bytesRead; i++) {
                chunk[byteCount++] = buffer[i];
                if (byteCount == BYTE_GROUP_SIZE) {
                    ByteSequence key = new ByteSequence(Arrays.copyOf(chunk, BYTE_GROUP_SIZE));
                    freq.merge(key, 1L, Long::sum);
                    byteCount = 0;
                }
            }
        }

        if (byteCount != 0) {
            Arrays.fill(chunk, byteCount, BYTE_GROUP_SIZE, (byte) 0);
            ByteSequence key = new ByteSequence(Arrays.copyOf(chunk, BYTE_GROUP_SIZE));
            freq.merge(key, 1L, Long::sum);
        }

        this.nOfSymbols = freq.size();

        in.close();
        return freq;
    }

    public void compress(Map<ByteSequence, Code> mp, Node root) throws FileNotFoundException, IOException {

        BufferedInputStream in = new BufferedInputStream(new FileInputStream(inPath), BUFFER_SIZE);
        BitOutPutStream out = new BitOutPutStream(new BufferedOutputStream(new FileOutputStream(outPath), BUFFER_SIZE));

        // 1. Write BYTE_GROUP_SIZE
        out.writeBytes(ByteBuffer.allocate(4).putInt(BYTE_GROUP_SIZE).array());

        // 2. write symbols count
        out.writeBytes(ByteBuffer.allocate(4).putInt(nOfSymbols).array());

        // 3. write bytes count
        out.writeBytes(ByteBuffer.allocate(8).putLong(nOfBytes).array());

        // 4. serialze tree
        TreeSerializer ts = new TreeSerializer(null, out, nOfSymbols);
        ts.writeTree(root, BYTE_GROUP_SIZE);

        int byteCount = 0;
        byte[] chunk = new byte[BYTE_GROUP_SIZE];
        
        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
            for (int i = 0; i < bytesRead; i++) {
                chunk[byteCount++] = buffer[i];
                if (byteCount == BYTE_GROUP_SIZE) {
                    writeCode(out, mp.get(new ByteSequence(chunk)));
                    byteCount = 0;
                }
            }
        }

        if (byteCount != 0) {
            Arrays.fill(chunk, byteCount, BYTE_GROUP_SIZE, (byte) 0);
            writeCode(out, mp.get(new ByteSequence(chunk)));
        }

        this.cr = (this.nOfBytes == 0) ? 0.0 : (out.getBytesCount() * 1.0 / this.nOfBytes);

        in.close();
        out.close();

    }

    private void writeCode(BitOutPutStream out, Code code) throws IOException {
        for (int j = 0; j < code.getLen(); j++) {
            out.writeBit(code.getBit(j));
        }
    }

    public double getCR() {
        return this.cr;
    }

}