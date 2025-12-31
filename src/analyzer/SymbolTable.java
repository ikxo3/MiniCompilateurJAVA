package src.analyzer;

import java.util.*;

public class SymbolTable {
    public static class Symbol {
        public String name;
        public String type;
        public String value;
        public int line;
        public int scope;
        
        public Symbol(String name, String type, String value, int line, int scope) {
            this.name = name;
            this.type = type;
            this.value = value;
            this.line = line;
            this.scope = scope;
        }
        
        @Override
        public String toString() {
            return String.format("%-15s %-10s %-15s %-10d %-5d", 
                name, type, value, line, scope);
        }
    }
    
    private List<Symbol> symbols;
    private int currentScope;
    
    public SymbolTable() {
        symbols = new ArrayList<>();
        currentScope = 0;
    }
    
    public void enterScope() {
        currentScope++;
    }
    
    public void exitScope() {
        currentScope--;
    }
    
    public void addSymbol(String name, String type, String value, int line) {
        symbols.add(new Symbol(name, type, value, line, currentScope));
    }
    
    public List<Symbol> getSymbols() {
        return symbols;
    }
    
    public Symbol lookup(String name) {
        for (int i = symbols.size() - 1; i >= 0; i--) {
            Symbol s = symbols.get(i);
            if (s.name.equals(name)) {
                return s;
            }
        }
        return null;
    }
}