package src.analyzer;

import java.util.*;
import java.util.regex.*;

public class LexicalAnalyzer {
    // Token types
    public enum TokenType {
        KEYWORD, IDENTIFIER, OPERATOR, DELIMITER, 
        NUMBER, STRING, COMMENT, WHITESPACE, ERROR
    }
    
    // Token class
    public static class Token {
        public TokenType type;
        public String value;
        public int line;
        public int column;
        
        public Token(TokenType type, String value, int line, int column) {
            this.type = type;
            this.value = value;
            this.line = line;
            this.column = column;
        }
        
        @Override
        public String toString() {
            return String.format("Line %3d, Col %3d: %-15s %s", 
                line, column, type, value);
        }
    }
    
    // Java keywords (limited to TP requirements)
    private static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList(
        "class", "public", "static", "void", "main", 
        "int", "char", "float", "double", "boolean",
        "if", "else", "while", "for", "return",
        "Scanner", "System", "out", "println",
        "nextInt", "nextFloat", "nextLine", "new",
        "true", "false", "null"
    ));
    
    // Patterns for tokens
    private static final Pattern PATTERNS = Pattern.compile(
        // Comments
        "(//.*)|(/\\*.*?\\*/)|" +
        // Strings
        "(\".*?\")|" +
        // Numbers
        "\\b\\d+\\.?\\d*\\b|" +
        // Operators
        "[=+\\-*/<>!&|]+|" +
        // Delimiters
        "[;,\\.{}\\[\\]()]|" +
        // Identifiers
        "\\b[a-zA-Z_][a-zA-Z0-9_]*\\b|" +
        // Whitespace
        "\\s+"
    );
    
    private List<Token> tokens;
    private List<String> errors;
    
    public LexicalAnalyzer() {
        tokens = new ArrayList<>();
        errors = new ArrayList<>();
    }
    
    public List<Token> analyze(String sourceCode) {
        tokens.clear();
        errors.clear();
        
        String[] lines = sourceCode.split("\n");
        
        for (int lineNum = 0; lineNum < lines.length; lineNum++) {
            String line = lines[lineNum];
            int col = 0;
            
            Matcher matcher = PATTERNS.matcher(line);
            
            while (matcher.find()) {
                String token = matcher.group();
                int start = matcher.start();
                
                // Skip empty matches
                if (token.isEmpty()) continue;
                
                // Classify token
                TokenType type = classifyToken(token);
                
                // Skip whitespace in the token list for display
                if (type != TokenType.WHITESPACE) {
                    tokens.add(new Token(type, token, lineNum + 1, start + 1));
                }
                
                // Update column
                col = start + token.length();
            }
            
            // Check for unrecognized characters
            if (col < line.length()) {
                errors.add("Line " + (lineNum + 1) + ": Unrecognized character(s): " + 
                    line.substring(col));
            }
        }
        
        return tokens;
    }
    
    private TokenType classifyToken(String token) {
        if (KEYWORDS.contains(token)) {
            return TokenType.KEYWORD;
        } else if (token.matches("\\b[a-zA-Z_][a-zA-Z0-9_]*\\b")) {
            return TokenType.IDENTIFIER;
        } else if (token.matches("[=+\\-*/<>!&|]+")) {
            return TokenType.OPERATOR;
        } else if (token.matches("[;,\\.{}\\[\\]()]")) {
            return TokenType.DELIMITER;
        } else if (token.matches("\\b\\d+\\.?\\d*\\b")) {
            return TokenType.NUMBER;
        } else if (token.startsWith("\"") && token.endsWith("\"")) {
            return TokenType.STRING;
        } else if (token.startsWith("//") || (token.startsWith("/*") && token.endsWith("*/"))) {
            return TokenType.COMMENT;
        } else if (token.matches("\\s+")) {
            return TokenType.WHITESPACE;
        } else {
            return TokenType.ERROR;
        }
    }
    
    public List<Token> getTokens() {
        return tokens;
    }
    
    public List<String> getErrors() {
        return errors;
    }
    
    public Map<String, List<Token>> getTokenTables() {
        Map<String, List<Token>> tables = new HashMap<>();
        
        for (Token token : tokens) {
            if (token.type != TokenType.WHITESPACE && token.type != TokenType.COMMENT) {
                String key = token.type.toString();
                if (!tables.containsKey(key)) {
                    tables.put(key, new ArrayList<>());
                }
                tables.get(key).add(token);
            }
        }
        
        return tables;
    }
}