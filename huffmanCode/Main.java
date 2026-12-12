import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Encode e = new Encode("abc.txt", "abc.txt.hc", 20);
        Decode d = new Decode("abc.txt.hc", "res.txt");
        HuffmanCoding hc = new HuffmanCoding();

        try {

            long start = System.nanoTime();

            Map<ByteSequence, Long> freq = e.countNByteFreq();
            Node root = hc.buildHuffmanTree(freq);
            Map<ByteSequence, Code> mp = hc.encode();
            e.compress(mp, root);

            long end = System.nanoTime();
            long elapsedMs = (end - start) / 1_000_000;
            System.out.println("encode: " + elapsedMs + " ms");

            start = System.nanoTime();
            d.decompress();
            end = System.nanoTime();
            elapsedMs = (end - start) / 1_000_000;
            System.out.println("decode: " + elapsedMs + " ms");

            System.out.println("comp ratio:" + e.getCR());

        } catch (Exception eeeeee) {
            System.out.println("Error: " + eeeeee.getMessage());
        }
    }
}
