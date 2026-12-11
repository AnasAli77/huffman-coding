import java.io.IOException;
import java.io.OutputStream;

public class BitOutPutStream implements AutoCloseable {

    private final OutputStream out;
    private int curByte = 0;
    private int nOfBitsFilled = 0;
    private long bitsCount = 0L;
    private int byteCount = 0;

    public BitOutPutStream(OutputStream out) {
        this.out = out;
    }

    public void writeBit(int bit) throws IOException {

        curByte = (curByte << 1) | bit;
        nOfBitsFilled++;

        if (nOfBitsFilled == 8) {
            out.write(curByte);
            curByte = 0;
            nOfBitsFilled = 0;

            bitsCount += 8;
            byteCount++;

        }

    }

    public void writeByte(byte b) throws IOException {
        byteCount++;
        out.write(b);
    }
    
    public void writeBytes(byte[] b) throws IOException {
        byteCount += b.length;
        out.write(b);
    }

    @Override
    public void close() throws IOException {
        if (nOfBitsFilled != 0) {

            bitsCount += nOfBitsFilled;
            byteCount++;

            curByte = curByte << (8 - nOfBitsFilled);
            out.write(curByte);
        }

        out.close();
    }

    public long getBitsCount() {
        return this.bitsCount;
    }

    public int getBytesCount() {
        return this.byteCount;
    }

}
