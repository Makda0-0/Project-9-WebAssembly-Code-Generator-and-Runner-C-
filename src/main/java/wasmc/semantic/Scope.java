package wasmc.semantic;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Scope {

    private final String name;
    private final Scope parent;
    private final Map<String, Symbol> symbols;

    public Scope(String name, Scope parent) {
        this.name = name;
        this.parent = parent;
        this.symbols = new LinkedHashMap<>();
    }

    public String getName() {
        return name;
    }

    public Scope getParent() {
        return parent;
    }

    public boolean define(Symbol symbol) {
        if (symbols.containsKey(symbol.getName())) {
            return false;
        }

        symbols.put(symbol.getName(), symbol);
        return true;
    }

    public Symbol lookupLocal(String name) {
        return symbols.get(name);
    }

    public Symbol lookup(String name) {
        Symbol symbol = symbols.get(name);

        if (symbol != null) {
            return symbol;
        }

        if (parent != null) {
            return parent.lookup(name);
        }

        return null;
    }

    public boolean containsLocal(String name) {
        return symbols.containsKey(name);
    }

    public Map<String, Symbol> getSymbols() {
        return Collections.unmodifiableMap(symbols);
    }
}