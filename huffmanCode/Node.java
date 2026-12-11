import java.util.Comparator;

public class Node {

    private long val = 0; // true value
    private long freq = 0L; // transient
    private Node l;
    private Node r;

    public Node(long val, long freq, Node l, Node r) {
        this.val = val;
        this.freq = freq;
        this.l = l;
        this.r = r;
    }

    public long getValue() {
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