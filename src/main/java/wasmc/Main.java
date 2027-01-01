package wasmc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import wasmc.lexer.Lexer;
import wasmc.lexer.Token;

/** Command-line entry point. For now it prints the tokens of a source file. */
public class Main {

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java -jar target/wasmc.jar <file.cpp>");
            System.exit(2);
        }
        String source;
        try {
            source = Files.readString(Path.of(args[0]));
        } catch (IOException e) {
            System.err.println("Cannot read file: " + args[0]);
            System.exit(1);
            return;
        }
        Lexer lexer = new Lexer(source);
        for (Token t : lexer.tokenize()) {
            System.out.printf("%3d:%-3d %-12s %s%n", t.line(), t.column(), t.type(),
                    t.text().replace("\n", "\\n"));
        }
        lexer.errors().forEach(System.err::println);
        if (!lexer.errors().isEmpty()) {
            System.exit(1);
        }
    }
}
