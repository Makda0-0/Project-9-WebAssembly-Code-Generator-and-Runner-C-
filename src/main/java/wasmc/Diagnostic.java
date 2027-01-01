package wasmc;

/** One compile error with its position. Lines and columns start at 1. */
public record Diagnostic(int line, int column, String message) {

    @Override
    public String toString() {
        return "line " + line + ", column " + column + ": " + message;
    }
}
