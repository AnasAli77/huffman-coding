import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class HuffmanCoding {

    Node root;
    Long bitsCount = 0L;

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

    public Node buildHuffmanTree(Map<Long, Long> mp) {
        PriorityQueue<Node> pq = new PriorityQueue<>(new NodeComparator());

        for (Map.Entry<Long, Long> entry : mp.entrySet()) {
            pq.add(new Node(entry.getKey(), entry.getValue(), null, null));
            // System.out.println(entry.getKey() + " " + entry.getValue());
        }

        while (pq.size() > 1) {
            Node n1 = pq.poll();
            Node n2 = pq.poll();
            pq.add(new Node(0, n1.getFreq() + n2.getFreq(), n1, n2));
        }

        this.root = pq.poll();
        return this.root;
    }

    public Map<Long, Code> encode() {

        Map<Long, Code> mp = new HashMap<>();

        dfs(this.root, mp, 0, 0L);

        return mp;
    }

    private void dfs(Node root, Map<Long, Code> map, int n, Long b) {
        if (root == null) {
            return;
        }
        if (root.isLeaFNode()) {

            // System.out.println(root.getValue() + " " + b + " len:" + n);
            bitsCount += n * root.getFreq();
            Code code = new Code(n, b);
            map.put(root.getValue(), code);
            return;
        }
        Node c = root.getLeftChild();
        if (c != null) {
            dfs(c, map, n + 1, b << 1L);
        }
        c = root.getRightChild();
        if (c != null) {
            dfs(c, map, n + 1, (b << 1L) | 1L);
        }
    }

    public long getBitsCount() {
        return bitsCount;
    }

}

record Code(
        int n,
        Long b) {

    public int getLen() {
        return n;
    }

    public Long getCode() {
        return b;
    }
}
