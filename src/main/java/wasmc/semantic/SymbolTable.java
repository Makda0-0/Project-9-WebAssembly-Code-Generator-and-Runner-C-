package wasmc.semantic;

public class SymbolTable {

    private final Scope globalScope;
    private Scope currentScope;

    public SymbolTable() {
        globalScope = new Scope("global", null);
        currentScope = globalScope;
    }

    public Scope getGlobalScope() {
        return globalScope;
    }

    public Scope getCurrentScope() {
        return currentScope;
    }

    public void enterScope(String name) {
        currentScope = new Scope(name, currentScope);
    }

    public void exitScope() {
        if (currentScope.getParent() == null) {
            throw new IllegalStateException(
                    "Cannot exit the global scope."
            );
        }

        currentScope = currentScope.getParent();
    }

    public boolean define(Symbol symbol) {
        return currentScope.define(symbol);
    }

    public Symbol lookup(String name) {
        return currentScope.lookup(name);
    }

    public Symbol lookupCurrent(String name) {
        return currentScope.lookupLocal(name);
    }

    public Symbol lookupGlobal(String name) {
        return globalScope.lookupLocal(name);
    }

    public boolean isDeclared(String name) {
        return lookup(name) != null;
    }

    public boolean isDeclaredInCurrentScope(String name) {
        return currentScope.containsLocal(name);
    }
}