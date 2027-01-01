package wasmc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Command-line entry point. For now it prints a source file with line numbers. */
public class Main {

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java -jar target/wasmc.jar <file.cpp>");
            System.exit(2);
        }
        try {
            String source = Files.readString(Path.of(args[0]));
            System.out.print(numberLines(source));
        } catch (IOException e) {
            System.err.println("Cannot read file: " + args[0]);
            System.exit(1);
        }
    }

    /** Puts a 1-based line number in front of every line. */
    static String numberLines(String source) {
        StringBuilder out = new StringBuilder();
        int[] line = {1};
        source.lines().forEach(text ->
                out.append(String.format("%4d | %s%n", line[0]++, text)));
        return out.toString();
    }
}
