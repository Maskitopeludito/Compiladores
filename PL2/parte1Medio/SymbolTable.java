import java.util.*;

public class SymbolTable {
    public enum Kind { VAR, ARRAY, FUNC, PARAM }
    public enum Type { INT, VOID, CHAR, BOOL, ERROR }

    public static class ParamInfo {
        public final String name;
        public final Type type;
        public final boolean isArray;
        public final int line;

        public ParamInfo(String name, Type type, boolean isArray, int line) {
            this.name = name;
            this.type = type;
            this.isArray = isArray;
            this.line = line;
        }
    }

    public static class SymbolEntry {
        public final String name;
        public final Kind kind;
        public final Type type;
        public final boolean isArray;
        public final int arraySize; // Numero de elementos (0 si escalar o parametro array)
        public final int line;
        public final boolean predefined;
        public final Type returnType;
        public final List<ParamInfo> params = new ArrayList<>();
        public final List<SymbolEntry> paramEntries = new ArrayList<>(); // Entradas locales de parametros
        public final boolean isGlobal;
        public final int stackOffset;
        public int frameSize = 0; // Tamano total del marco alineado a 16 bytes (solo para FUNC)

        public SymbolEntry(String name, Kind kind, Type type, boolean isArray, int line,
                           boolean predefined, Type returnType, boolean isGlobal, int stackOffset) {
            this(name, kind, type, isArray, 0, line, predefined, returnType, isGlobal, stackOffset);
        }

        public SymbolEntry(String name, Kind kind, Type type, boolean isArray, int arraySize, int line,
                           boolean predefined, Type returnType, boolean isGlobal, int stackOffset) {
            this.name = name;
            this.kind = kind;
            this.type = type;
            this.isArray = isArray;
            this.arraySize = arraySize;
            this.line = line;
            this.predefined = predefined;
            this.returnType = returnType;
            this.isGlobal = isGlobal;
            this.stackOffset = stackOffset;
        }
    }

    public static class Scope {
        public final String scopeName;
        public final Scope parent;
        public final Map<String, SymbolEntry> symbols = new LinkedHashMap<>();

        public Scope(String scopeName, Scope parent) {
            this.scopeName = scopeName;
            this.parent = parent;
        }

        public boolean declareInCurrent(SymbolEntry entry) {
            if (symbols.containsKey(entry.name)) {
                return false;
            }
            symbols.put(entry.name, entry);
            return true;
        }

        public SymbolEntry lookupInCurrent(String name) {
            return symbols.get(name);
        }

        public SymbolEntry lookup(String name) {
            Scope cur = this;
            while (cur != null) {
                SymbolEntry found = cur.symbols.get(name);
                if (found != null) return found;
                cur = cur.parent;
            }
            return null;
        }
    }

    private final Scope globalScope;
    private Scope currentScope;

    public SymbolTable() {
        this.globalScope = new Scope("global", null);
        this.currentScope = this.globalScope;
        initPredefined();
    }

    private void initPredefined() {
        // int input(void)
        SymbolEntry inputFn = new SymbolEntry(
                "input", Kind.FUNC, Type.INT, false, 0, true, Type.INT, true, 0
        );
        globalScope.declareInCurrent(inputFn);

        // void output(int)
        SymbolEntry outputFn = new SymbolEntry(
                "output", Kind.FUNC, Type.VOID, false, 0, true, Type.VOID, true, 0
        );
        outputFn.params.add(new ParamInfo("x", Type.INT, false, 0));
        globalScope.declareInCurrent(outputFn);
    }

    public Scope getGlobalScope() {
        return globalScope;
    }

    public Scope getCurrentScope() {
        return currentScope;
    }

    public boolean isGlobalScope() {
        return currentScope == globalScope;
    }

    public void enterScope(String name) {
        currentScope = new Scope(name, currentScope);
    }

    public void exitScope() {
        if (currentScope.parent != null) {
            currentScope = currentScope.parent;
        }
    }

    public boolean declare(SymbolEntry entry) {
        return currentScope.declareInCurrent(entry);
    }

    public SymbolEntry lookup(String name) {
        return currentScope.lookup(name);
    }

    public SymbolEntry lookupInCurrent(String name) {
        return currentScope.lookupInCurrent(name);
    }

    public SymbolEntry lookupGlobal(String name) {
        return globalScope.lookupInCurrent(name);
    }
}
