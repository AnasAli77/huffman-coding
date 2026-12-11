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

            long val = node.getValue();
            for (int i = nOfBytes * 8; i > 0; i--) {
                out.writeBit((int) (val >>> (i - 1)) & 1);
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
            long val = 0L;
            for (int i = 0; i < nOfBytes * 8; i++) {
                val = (val << 1) | in.readBit();
            }
            nOfSymbols--;
            return new Node(val, 0, null, null);
        } else if (bit == 0) {
            Node l = readTree(nOfBytes);
            Node r = readTree(nOfBytes);
            return new Node(0, 0, l, r);
        } else {
            throw new IOException("Invalid bit value: " + bit);
        }
    }
}