import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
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

    private static final long[] BYTE_MASKS = {
        0L,
        0xFFL,
        0xFFFFL,
        0xFFFFFFL,
        0xFFFFFFFFL,
        0xFFFFFFFFFFL,
        0xFFFFFFFFFFFFL,
        0xFFFFFFFFFFFFFFL,
        0xFFFFFFFFFFFFFFFFL
    };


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

    public Map<Long, Long> countNByteFreq() throws FileNotFoundException, IOException {
        BufferedInputStream in = new BufferedInputStream(new FileInputStream(inPath), BUFFER_SIZE);

        Map<Long, Long> freq = new HashMap<>();
        Long curNByte = 0L;
        int byteCount = 0;

        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
            this.nOfBytes += bytesRead;
            for (int i = 0; i < bytesRead; i++) {
                curNByte |= buffer[i];
                byteCount++;
                if(byteCount == BYTE_GROUP_SIZE){
                    
                    curNByte &= BYTE_MASKS[BYTE_GROUP_SIZE];
                    if(freq.containsKey(curNByte)){
                        freq.put(curNByte ,freq.get(curNByte) + 1);
                    }
                    else {
                        freq.put(curNByte, 1L);
                    }
                    
                    byteCount = 0;
                    curNByte = 0L;
                }
                curNByte <<= 8;
            }
        }

        if(byteCount != 0){
            curNByte <<= ((BYTE_GROUP_SIZE - byteCount) * 8);
            curNByte &= BYTE_MASKS[BYTE_GROUP_SIZE];
            if(freq.containsKey(curNByte)){
                freq.put(curNByte ,freq.get(curNByte) + 1);
            }
            else {
                freq.put(curNByte, 1L);
            }
        }

        nOfSymbols = freq.size();

        in.close();
        return freq;
    }

    public void compress(Map<Long, Code> mp, Node root) throws FileNotFoundException, IOException {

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

        Long curNByte = 0L;
        int byteCount = 0;
        Code code;

        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {

            for (int i = 0; i < bytesRead; i++) {

                curNByte |= buffer[i];
                byteCount++;
                if(byteCount == BYTE_GROUP_SIZE){
                    
                    curNByte &= BYTE_MASKS[BYTE_GROUP_SIZE];
                    
                    code = mp.get(curNByte);
                    for (int j = code.getLen(); j > 0; j--) {
                        // System.out.print((code.getCode() >> (j - 1)) & 1);
                        // System.out.print("kkkkkkkkkkk");
                        
                        out.writeBit((int) (code.getCode() >> (j - 1)) & 1);
                    }
                    
                    
                    byteCount = 0;
                    curNByte = 0L;
                }
                curNByte <<= 8;


            }
        }

        // System.out.print("kkkkkkkkkkk");

        if(byteCount != 0){
            curNByte <<= ((BYTE_GROUP_SIZE - byteCount) * 8);
            curNByte &= BYTE_MASKS[BYTE_GROUP_SIZE];
            code = mp.get(curNByte);
            for (int j = code.getLen(); j > 0; j--) {
                    // System.out.print((code.getCode() >> (j - 1)) & 1);
                out.writeBit((int) (code.getCode() >> (j - 1)) & 1);
            }
        }

        this.cr = (out.getBytesCount()) * 1.0 / this.nOfBytes;

        in.close();
        out.close();
    }

    public double getCR() {
        return this.cr;
    }

}