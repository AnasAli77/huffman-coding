import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;

public class BitInputStream implements Closeable {

    private final InputStream in;
    private int curByte = 0;
    private int nOfBitsRemaining = 0;

    public BitInputStream(InputStream in) {
        this.in = in;
    }

    public int readBit() throws IOException {
        if (nOfBitsRemaining == 0) {
            curByte = in.read();
            if (curByte == -1)
                return -1;
            nOfBitsRemaining = 8;
        }

        nOfBitsRemaining--;

        return (curByte >>> nOfBitsRemaining) & 1;
    }

    public byte[] readNBytes(int n) throws IOException {
        return in.readNBytes(n);
    }

    @Override
    public void close() throws IOException {

        in.close();
    }

}
