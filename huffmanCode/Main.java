import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

public class Main {
    public static void main(String[] args) {

        // if (args[0].equals("c")) {
        // Path inPath = Paths.get(args[1]);
        // int n = Integer.parseInt(args[2]);

        // String id = "23010300";
        // String outName = id + "." + n + "." + inPath.getFileName() + ".hc";
        // Path outPath = inPath.resolveSibling(outName);

        // try {
        // Encode e = new Encode(inPath.toString(), outPath.toString(), n);
        // HuffmanCoding hc = new HuffmanCoding();

        // long start = System.nanoTime();

        // Map<ByteSequence, Long> freq = e.countNByteFreq();
        // Node root = hc.buildHuffmanTree(freq);
        // Map<ByteSequence, Code> mp = hc.encode();
        // e.compress(mp, root);

        // long end = System.nanoTime();
        // long elapsedMs = (end - start) / 1_000_000;
        // System.out.println("encode: " + elapsedMs + " ms");

        // System.out.println("comp ratio:" + e.getCR());

        // } catch (Exception eeeeee) {
        // System.out.println("Error: " + eeeeee.getMessage());
        // }
        // }

        // if (args[0].equals("d")) {
        // String inPathStr = args[1];

        // Path inPath = Paths.get(inPathStr);
        // String fileName = inPath.getFileName().toString();
        // String baseName = fileName.endsWith(".hc") ? fileName.substring(0,
        // fileName.length() - 3) : fileName;
        // Path outPath = inPath.resolveSibling("extracted." + baseName);

        // try {
        // Decode d = new Decode(inPath.toString(), outPath.toString());
        // long start = System.nanoTime();
        // d.decompress();
        // long end = System.nanoTime();
        // long elapsedMs = (end - start) / 1_000_000;
        // System.out.println("decode: " + elapsedMs + " ms");
        // } catch (Exception eeeeee) {
        // System.out.println("Error: " + eeeeee.getMessage());
        // }

        // }

        
        for (int i = 1; i < 6; i++) {

            System.out.println("size of byte group:" + i);
            Encode e = new Encode("Algorithms - Lectures 7 (Greedy algorithms).pdf", "Algorithms - Lectures 7 (Greedy algorithms).pdf.hc", i);
            Decode d = new Decode("Algorithms - Lectures 7 (Greedy algorithms).pdf.hc", "res.pdf");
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
}
