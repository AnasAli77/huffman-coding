import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class HuffmanCoding {

    Node root;
    Long bitsCount = 0L;

    public HuffmanCoding() {
    }

    // public Node buildHuffmanTree(int[] byteFreq) {
    //     PriorityQueue<Node> pq = new PriorityQueue<>(new NodeComparator());

    //     for (int i = 0; i < byteFreq.length; i++) {
    //         if (byteFreq[i] > 0) {
    //             pq.add(new Node((byte) i, byteFreq[i], null, null));
    //         }
    //     }

    //     while (pq.size() > 1) {
    //         Node n1 = pq.poll();
    //         Node n2 = pq.poll();
    //         pq.add(new Node((byte) 0, n1.getFreq() + n2.getFreq(), n1, n2));
    //     }

    //     this.root = pq.poll();
    //     return this.root;
    // }

    public Node buildHuffmanTree(Map<ByteSequence, Long> mp) {
        PriorityQueue<Node> pq = new PriorityQueue<>(new NodeComparator());

        for (Map.Entry<ByteSequence, Long> entry : mp.entrySet()) {
            pq.add(new Node(entry.getKey(), entry.getValue(), null, null));
            // System.out.println(entry.getKey() + " " + entry.getValue());
        }

        while (pq.size() > 1) {
            Node n1 = pq.poll();
            Node n2 = pq.poll();
            pq.add(new Node(null, n1.getFreq() + n2.getFreq(), n1, n2));
        }

        this.root = pq.poll();
        return this.root;
    }

    public Map<ByteSequence, Code> encode() {

        Map<ByteSequence, Code> mp = new HashMap<>();

        dfs(this.root, mp, 0, new byte[32]);

        return mp;
    }

    private void dfs(Node node, Map<ByteSequence, Code> map, int depth, byte[] buf) {
        if (node == null) {
            return;
        }
        if (node.isLeaFNode()) {
            bitsCount += (long) depth * node.getFreq();
            int usedBytes = (depth + 7) / 8;
            map.put(node.getValue(), new Code(depth, Arrays.copyOf(buf, usedBytes)));
            return;
        }

        int byteIdx = depth / 8;
        if (byteIdx >= buf.length) {
            buf = Arrays.copyOf(buf, buf.length * 2);
        }
        int bitPos = 7 - (depth % 8);

        Node left = node.getLeftChild();
        if (left != null) {
            buf[byteIdx] &= (byte) ~(1 << bitPos);
            dfs(left, map, depth + 1, buf);
        }

        Node right = node.getRightChild();
        if (right != null) {
            buf[byteIdx] |= (byte) (1 << bitPos);
            dfs(right, map, depth + 1, buf);
        }
    }

    public long getBitsCount() {
        return bitsCount;
    }

}

record Code(
        int len,
        byte[] bits) {

    public int getLen() {
        return len;
    }

    public int getBit(int index) {
        return ((bits[index / 8] & 0xFF) >>> (7 - (index % 8))) & 1;
    }
}
