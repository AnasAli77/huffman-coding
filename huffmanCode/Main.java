import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            javafx.application.Application.launch(HuffmanUI.class, args);
            return;
        }

        if (args[0].equals("c")) {
            Path inPath = Paths.get(args[1]);
            int n = Integer.parseInt(args[2]);
            try {
                System.out.println(compress(inPath, n));
            } catch (Exception eeeeee) {
                System.out.println("Error: " + eeeeee.getMessage());
            }
        }

        if (args[0].equals("d")) {
            Path inPath = Paths.get(args[1]);
            try {
                System.out.println(decompress(inPath));
            } catch (Exception eeeeee) {
                System.out.println("Error: " + eeeeee.getMessage());
            }
        }
    }

    /**
     * Compresses {@code inPath} using {@code n}-byte grouping and returns a status summary.
     */
    public static String compress(Path inPath, int n) throws Exception {
        String id = "23010300";
        String outName = id + "." + n + "." + inPath.getFileName() + ".hc";
        Path outPath = inPath.resolveSibling(outName);

        Encode e = new Encode(inPath.toString(), outPath.toString(), n);
        HuffmanCoding hc = new HuffmanCoding();

        long start = System.nanoTime();

        Map<ByteSequence, Long> freq = e.countNByteFreq();
        Node root = hc.buildHuffmanTree(freq);
        Map<ByteSequence, Code> mp = hc.encode();
        e.compress(mp, root);

        long end = System.nanoTime();
        long elapsedMs = (end - start) / 1_000_000;

        return "encode: " + elapsedMs + " ms\n"
                + "comp ratio:" + e.getCR() + "\n"
                + "output: " + outPath;
    }

    /**
     * Decompresses {@code inPath} into the sibling {@code extracted.*} file and returns a status summary.
     */
    public static String decompress(Path inPath) throws Exception {
        String fileName = inPath.getFileName().toString();
        String baseName = fileName.endsWith(".hc")
                ? fileName.substring(0, fileName.length() - 3)
                : fileName;
        Path outPath = inPath.resolveSibling("extracted." + baseName);

        Decode d = new Decode(inPath.toString(), outPath.toString());
        long start = System.nanoTime();
        d.decompress();
        long end = System.nanoTime();
        long elapsedMs = (end - start) / 1_000_000;

        return "decode: " + elapsedMs + " ms\n"
                + "output: " + outPath;
    }

        
        // for (int i = 1; i < 6; i++) {

        //     System.out.println("size of byte group:" + i);
        //     Encode e = new Encode("Algorithms - Lectures 7 (Greedy algorithms).pdf", "Algorithms - Lectures 7 (Greedy algorithms).pdf.hc", i);
        //     Decode d = new Decode("Algorithms - Lectures 7 (Greedy algorithms).pdf.hc", "res.pdf");
        //     HuffmanCoding hc = new HuffmanCoding();

        //     try {

        //         long start = System.nanoTime();

        //         Map<ByteSequence, Long> freq = e.countNByteFreq();
        //         Node root = hc.buildHuffmanTree(freq);
        //         Map<ByteSequence, Code> mp = hc.encode();
        //         e.compress(mp, root);

        //         long end = System.nanoTime();
        //         long elapsedMs = (end - start) / 1_000_000;
        //         System.out.println("encode: " + elapsedMs + " ms");

        //         start = System.nanoTime();
        //         d.decompress();
        //         end = System.nanoTime();
        //         elapsedMs = (end - start) / 1_000_000;
        //         System.out.println("decode: " + elapsedMs + " ms");

        //         System.out.println("comp ratio:" + e.getCR());

        //     } catch (Exception eeeeee) {
        //         System.out.println("Error: " + eeeeee.getMessage());
        //     }
        // }
}
