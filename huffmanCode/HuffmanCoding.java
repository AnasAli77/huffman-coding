import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class HuffmanCoding {

    Node root;
    int bitsCount = 0;

    public HuffmanCoding() {
    }

    public Node buildHuffmanTree(int[] byteFreq) {
        PriorityQueue<Node> pq = new PriorityQueue<>(new NodeComparator());

        for (int i = 0; i < byteFreq.length; i++) {
            if (byteFreq[i] > 0) {
                pq.add(new Node((byte) i, byteFreq[i], null, null));
            }
        }

        while (pq.size() > 1) {
            Node n1 = pq.poll();
            Node n2 = pq.poll();
            pq.add(new Node((byte) 0, n1.getFreq() + n2.getFreq(), n1, n2));
        }

        this.root = pq.poll();
        return this.root;
    }

    public Map<Byte, Code> encode() {

        Map<Byte, Code> mp = new HashMap<>();

        dfs(this.root, mp, 0, 0);

        return mp;
    }

    private void dfs(Node root, Map<Byte, Code> map, int n, int b) {
        if (root == null) {
            return;
        }
        if (root.isLeaFNode()) {

            // System.out.println((char) root.getValue() + " " + b + " len:" + n);
            bitsCount += n * root.getFreq();
            Code code = new Code(n, b);
            map.put(root.getValue(), code);
            return;
        }
        Node c = root.getLeftChild();
        if (c != null) {
            dfs(c, map, n + 1, b << 1);
        }
        c = root.getRightChild();
        if (c != null) {
            dfs(c, map, n + 1, (b << 1) | 1);
        }
    }

    public int getBitsCount() {
        return bitsCount;
    }

}

record Code(
        int n,
        int b) {

    public int getLen() {
        return n;
    }

    public int getCode() {
        return b;
    }
}
