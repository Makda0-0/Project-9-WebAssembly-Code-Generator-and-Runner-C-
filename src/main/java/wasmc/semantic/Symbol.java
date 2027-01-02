package wasmc.semantic;

import wasmc.ast.Ast;
import java.util.ArrayList;
import java.util.List;

public class Symbol {

    public enum Kind {
        VARIABLE,
        FUNCTION,
        PARAMETER,
        BUILTIN_FUNCTION
    }

    public enum Storage {
        GLOBAL,
        LOCAL,
        PARAMETER,
        NONE
    }

    private final String name;
    private final Kind kind;
    private final Ast.Type type;
    private final Storage storage;

    private final boolean array;
    private final Integer arraySize;

    private final List<Ast.Type> parameterTypes;
    private final List<Boolean> parameterArrays;

    private final int line;
    private final int column;

    private Integer memoryAddress;

    public Symbol(String name, Kind kind, Ast.Type type,
                  Storage storage, boolean array, Integer arraySize,
                  List<Ast.Type> parameterTypes,
                  List<Boolean> parameterArrays,
                  int line, int column) {

        this.name = name;
        this.kind = kind;
        this.type = type;
        this.storage = storage;
        this.array = array;
        this.arraySize = arraySize;

        this.parameterTypes = new ArrayList<>(parameterTypes);
        this.parameterArrays = new ArrayList<>(parameterArrays);

        this.line = line;
        this.column = column;

        this.memoryAddress = null;
    }

    public String getName() {
        return name;
    }

    public Kind getKind() {
        return kind;
    }

    public Ast.Type getType() {
        return type;
    }

    public Storage getStorage() {
        return storage;
    }

    public boolean isArray() {
        return array;
    }

    public Integer getArraySize() {
        return arraySize;
    }

    public List<Ast.Type> getParameterTypes() {
        return new ArrayList<>(parameterTypes);
    }

    public List<Boolean> getParameterArrays() {
        return new ArrayList<>(parameterArrays);
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    public Integer getMemoryAddress() {
        return memoryAddress;
    }

    public void setMemoryAddress(int memoryAddress) {
        this.memoryAddress = memoryAddress;
    }

    public boolean isFunction() {
        return kind == Kind.FUNCTION ||
                kind == Kind.BUILTIN_FUNCTION;
    }

    public boolean isVariable() {
        return kind == Kind.VARIABLE ||
                kind == Kind.PARAMETER;
    }
}