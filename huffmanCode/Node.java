import java.io.Serializable;
import java.util.Comparator;

public class Node implements Serializable{

    private static final long serialVersionUID = 1L;

    private byte val = 0; // true value
    private long freq = 0L;
    private Node l;
    private Node r;

    public Node(byte val, long freq, Node l, Node r) {
        this.val = val;
        this.freq = freq;
        this.l = l;
        this.r = r;
    }

    public byte getValue() {
        return this.val;
    }

    public boolean isLeaFNode() {
        return this.l == null && this.r == null;
    }

    public long getFreq() {
        return this.freq;
    }

    public Node getRightChild() {
        return this.r;
    }

    public Node getLeftChild() {
        return this.l;
    }
}

class NodeComparator implements Comparator<Node> {
    @Override
    public int compare(Node x, Node y) {
        return Long.compare(x.getFreq(), y.getFreq());
    }
}