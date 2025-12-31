package src.gui;

import src.analyzer.*;
import src.analyzer.LexicalAnalyzer.Token;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ResultsPanel extends JPanel {
    private JTabbedPane resultsTabs;
    private JTextArea errorArea;
    
    public ResultsPanel() {
        setLayout(new BorderLayout());
        
        resultsTabs = new JTabbedPane();
        
        // Error panel
        errorArea = new JTextArea();
        errorArea.setEditable(false);
        errorArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane errorScroll = new JScrollPane(errorArea);
        
        add(resultsTabs, BorderLayout.CENTER);
        add(errorScroll, BorderLayout.SOUTH);
    }
    
    public void analyzeCode(String code) {
        resultsTabs.removeAll();
        errorArea.setText("");
        
        // Lexical analysis
        LexicalAnalyzer lexer = new LexicalAnalyzer();
        List<Token> tokens = lexer.analyze(code);
        
        // Display tokens in a table
        displayTokens(tokens);
        
        // Display lexical errors
        for (String error : lexer.getErrors()) {
            errorArea.append("[LEXICAL] " + error + "\n");
        }
        
        // Display token tables
        Map<String, List<Token>> tokenTables = lexer.getTokenTables();
        displayTokenTables(tokenTables);
        
        // Syntax analysis
        SyntaxAnalyzer parser = new SyntaxAnalyzer();
        boolean syntaxOk = parser.analyze(tokens);
        
        // Display syntax errors
        for (String error : parser.getErrors()) {
            errorArea.append("[SYNTAX] " + error + "\n");
        }
        
        // Display symbol table
        if (syntaxOk) {
            displaySymbolTable(parser.getSymbolTable());
        }
    }
    
    private void displayTokens(List<Token> tokens) {
        String[] columnNames = {"Line", "Column", "Type", "Value"};
        Object[][] data = new Object[tokens.size()][4];
        
        for (int i = 0; i < tokens.size(); i++) {
            Token token = tokens.get(i);
            data[i][0] = token.line;
            data[i][1] = token.column;
            data[i][2] = token.type.toString();
            data[i][3] = token.value;
        }
        
        JTable table = new JTable(data, columnNames);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        
        resultsTabs.addTab("Tokens", scrollPane);
    }
    
    private void displayTokenTables(Map<String, List<Token>> tables) {
        for (Map.Entry<String, List<Token>> entry : tables.entrySet()) {
            String tableName = entry.getKey() + " Table";
            List<Token> tokenList = entry.getValue();
            
            String[] columnNames = {"Line", "Column", "Value"};
            Object[][] data = new Object[tokenList.size()][3];
            
            for (int i = 0; i < tokenList.size(); i++) {
                Token token = tokenList.get(i);
                data[i][0] = token.line;
                data[i][1] = token.column;
                data[i][2] = token.value;
            }
            
            JTable table = new JTable(data, columnNames);
            JScrollPane scrollPane = new JScrollPane(table);
            
            resultsTabs.addTab(tableName, scrollPane);
        }
    }
    
    private void displaySymbolTable(SymbolTable symbolTable) {
        String[] columnNames = {"Name", "Type", "Value", "Line", "Scope"};
        List<SymbolTable.Symbol> symbols = symbolTable.getSymbols();
        
        Object[][] data = new Object[symbols.size()][5];
        
        for (int i = 0; i < symbols.size(); i++) {
            SymbolTable.Symbol symbol = symbols.get(i);
            data[i][0] = symbol.name;
            data[i][1] = symbol.type;
            data[i][2] = symbol.value != null ? symbol.value : "";
            data[i][3] = symbol.line;
            data[i][4] = symbol.scope;
        }
        
        JTable table = new JTable(data, columnNames);
        JScrollPane scrollPane = new JScrollPane(table);
        
        resultsTabs.addTab("Symbol Table", scrollPane);
    }
}