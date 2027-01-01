package wasmc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MainTest {

    @Test
    void numbersEachLine() {
        String nl = System.lineSeparator();
        // Windows (\r\n) and Unix (\n) line endings must both work.
        assertEquals("   1 | int x;" + nl + "   2 | x = 1;" + nl,
                Main.numberLines("int x;\r\nx = 1;\n"));
    }
}
