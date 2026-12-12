import java.io.IOException;

public class TreeSerializer {

    private final BitInputStream in;
    private final BitOutPutStream out;
    private int nOfSymbols = 0;

    public TreeSerializer(BitInputStream in, BitOutPutStream out, int nOfSymbols) {
        this.in = in;
        this.out = out;
        this.nOfSymbols = nOfSymbols;
    }

    public void writeTree(Node node, int nOfBytes) throws IOException {
        if (node.isLeaFNode()) {

            out.writeBit(1);

            byte[] val = node.getValue().getBytes();
            for (int i = 0; i < nOfBytes; i++) {
                int b = val[i] & 0xFF;
                for (int bit = 7; bit >= 0; bit--) {
                    out.writeBit((b >>> bit) & 1);
                }
            }
        } else {
            out.writeBit(0);
            writeTree(node.getLeftChild(), nOfBytes);
            writeTree(node.getRightChild(), nOfBytes);
        }
    }

    public Node readTree(int nOfBytes) throws IOException {
        int bit = in.readBit();
        if (bit == 1 && nOfSymbols > 0) {
            byte[] val = new byte[nOfBytes];
            for (int i = 0; i < nOfBytes; i++) {
                int b = 0;
                for (int j = 0; j < 8; j++) {
                    int read = in.readBit();
                    b = (b << 1) | read;
                }
                val[i] = (byte) b;
            }
            nOfSymbols--;
            return new Node(new ByteSequence(val), 0, null, null);
        } else if (bit == 0) {
            Node l = readTree(nOfBytes);
            Node r = readTree(nOfBytes);
            return new Node(null, 0, l, r);
        } else {
            throw new IOException("Invalid bit value: " + bit);
        }
    }
}