package src.analyzer;

import src.analyzer.LexicalAnalyzer.Token;
import src.analyzer.LexicalAnalyzer.TokenType;
import java.util.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
public class SyntaxAnalyzer {
    private List<Token> tokens;
    private List<String> errors;
    private SymbolTable symbolTable;
    private int currentTokenIndex;
    
    public SyntaxAnalyzer() {
        errors = new ArrayList<>();
        symbolTable = new SymbolTable();
    }
    
    public boolean analyze(List<Token> tokens) {
        this.tokens = tokens;
        this.currentTokenIndex = 0;
        this.errors.clear();
        this.symbolTable = new SymbolTable();
        
        try {
            parseProgram();
            return errors.isEmpty();
        } catch (Exception e) {
            errors.add("Parsing error: " + e.getMessage());
            return false;
        }
    }
    
    private void parseProgram() {
        // Parse class declaration
        if (match("class")) {
            nextToken();
            if (currentToken().type == TokenType.IDENTIFIER) {
                String className = currentToken().value;
                nextToken();
                if (match("{")) {
                    nextToken();
                    symbolTable.enterScope(); // Class scope
                    parseClassBody();
                    if (match("}")) {
                        nextToken();
                        symbolTable.exitScope();
                    } else {
                        error("Expected '}' at end of class");
                    }
                } else {
                    error("Expected '{' after class name");
                }
            } else {
                error("Expected class name");
            }
        } else {
            error("Expected 'class' keyword");
        }
    }
    
    private void parseClassBody() {
        while (!match("}") && currentTokenIndex < tokens.size()) {
            if (match("public") || match("static") || match("void")) {
                parseMethod();
            } else if (isType()) {
                parseVariableDeclaration();
            } else {
                error("Unexpected token in class body: " + currentToken().value);
                nextToken();
            }
        }
    }
    
    private void parseVariableDeclaration() {
        String type = currentToken().value;
        nextToken();
        
        if (currentToken().type == TokenType.IDENTIFIER) {
            String varName = currentToken().value;
            nextToken();
            
            symbolTable.addSymbol(varName, type, null, currentToken().line);
            
            if (match("=")) {
                nextToken();
                parseExpression();
            }
            
            if (match(";")) {
                nextToken();
            } else {
                error("Expected ';' after variable declaration");
            }
        } else {
            error("Expected variable name");
        }
    }
    
    private void parseMethod() {
        // Check for main method
        if (match("public")) {
            nextToken();
            if (match("static")) {
                nextToken();
                if (match("void")) {
                    nextToken();
                    if (match("main")) {
                        nextToken();
                        if (match("(")) {
                            nextToken();
                            if (match("String") && peekNextToken().value.equals("[")) {
                                // Skip String[] args
                                nextToken(); // String
                                nextToken(); // [
                                nextToken(); // ]
                                if (currentToken().type == TokenType.IDENTIFIER) {
                                    nextToken(); // args
                                }
                            }
                            if (match(")")) {
                                nextToken();
                                if (match("{")) {
                                    nextToken();
                                    symbolTable.enterScope(); // Method scope
                                    parseMethodBody();
                                    if (match("}")) {
                                        nextToken();
                                        symbolTable.exitScope();
                                    } else {
                                        error("Expected '}' at end of main method");
                                    }
                                } else {
                                    error("Expected '{' after main method declaration");
                                }
                            } else {
                                error("Expected ')' in main method declaration");
                            }
                        }
                    }
                }
            }
        }
    }
    
    private void parseMethodBody() {
        while (!match("}") && currentTokenIndex < tokens.size()) {
            if (isType()) {
                parseVariableDeclaration();
            } else if (currentToken().type == TokenType.IDENTIFIER) {
                parseStatement();
            } else if (match("if")) {
                parseIfStatement();
            } else if (match("System")) {
                parsePrintStatement();
            } else if (match("Scanner")) {
                parseScannerStatement();
            } else {
                error("Unexpected statement: " + currentToken().value);
                nextToken();
            }
        }
    }
    
    private void parseIfStatement() {
        nextToken(); // Skip 'if'
        if (match("(")) {
            nextToken();
            parseExpression();
            if (match(")")) {
                nextToken();
                if (match("{")) {
                    nextToken();
                    parseMethodBody();
                    if (match("}")) {
                        nextToken();
                        if (match("else")) {
                            nextToken();
                            if (match("{")) {
                                nextToken();
                                parseMethodBody();
                                if (match("}")) {
                                    nextToken();
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    private void parsePrintStatement() {
        // System.out.println(...);
        nextToken(); // System
        if (match(".")) {
            nextToken();
            if (match("out")) {
                nextToken();
                if (match(".")) {
                    nextToken();
                    if (match("println")) {
                        nextToken();
                        if (match("(")) {
                            nextToken();
                            parseExpression();
                            if (match(")")) {
                                nextToken();
                                if (match(";")) {
                                    nextToken();
                                } else {
                                    error("Expected ';' after println");
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    private void parseExpression() {
        // Simple expression parsing
        while (!match(")") && !match(";") && !match("}") && 
               currentTokenIndex < tokens.size()) {
            nextToken();
        }
    }
    
    private void parseStatement() {
        // Assignment or method call
        String identifier = currentToken().value;
        nextToken();
        
        if (match("=")) {
            nextToken();
            parseExpression();
            if (match(";")) {
                nextToken();
            }
        } else if (match("(")) {
            // Method call
            nextToken();
            parseExpression();
            if (match(")")) {
                nextToken();
                if (match(";")) {
                    nextToken();
                }
            }
        }
    }
    
    private void parseScannerStatement() {
        nextToken(); // Scanner
        if (currentToken().type == TokenType.IDENTIFIER) {
            nextToken(); // scanner name
            if (match("=")) {
                nextToken();
                if (match("new")) {
                    nextToken();
                    if (match("Scanner")) {
                        nextToken();
                        if (match("(")) {
                            nextToken();
                            if (match("System")) {
                                nextToken();
                                if (match(".")) {
                                    nextToken();
                                    if (match("in")) {
                                        nextToken();
                                        if (match(")")) {
                                            nextToken();
                                            if (match(";")) {
                                                nextToken();
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    private boolean isType() {
        String[] types = {"int", "char", "float", "double", "boolean", "String"};
        String token = currentToken().value;
        for (String type : types) {
            if (token.equals(type)) return true;
        }
        return false;
    }
    
    private Token currentToken() {
        if (currentTokenIndex < tokens.size()) {
            return tokens.get(currentTokenIndex);
        }
        return null;
    }
    
    private Token nextToken() {
        Token token = currentToken();
        if (currentTokenIndex < tokens.size()) {
            currentTokenIndex++;
        }
        return token;
    }
    
    private Token peekNextToken() {
        if (currentTokenIndex + 1 < tokens.size()) {
            return tokens.get(currentTokenIndex + 1);
        }
        return null;
    }
    
    private boolean match(String expected) {
        Token token = currentToken();
        return token != null && token.value.equals(expected);
    }
    
    private void error(String message) {
        int line = (currentToken() != null) ? currentToken().line : 0;
        errors.add("Syntax Error at line " + line + ": " + message);
    }
    
    public List<String> getErrors() {
        return errors;
    }
    
    public SymbolTable getSymbolTable() {
        return symbolTable;
    }
}