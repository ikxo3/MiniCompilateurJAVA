package src.gui;

import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.io.*;
import java.nio.file.Files;

public class EditorPanel extends JPanel {
    private JTextArea textArea;
    private JLabel statusLabel;
    private File currentFile;
    
    public EditorPanel() {
        setLayout(new BorderLayout());
        
        textArea = new JTextArea();
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        textArea.setTabSize(4);
        
        // Line numbers
        JTextArea lineNumbers = new JTextArea("1");
        lineNumbers.setBackground(Color.LIGHT_GRAY);
        lineNumbers.setEditable(false);
        lineNumbers.setFont(new Font("Monospaced", Font.PLAIN, 14));
        
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            private void updateLineNumbers() {
                int lines = textArea.getLineCount();
                StringBuilder numbers = new StringBuilder();
                for (int i = 1; i <= lines; i++) {
                    numbers.append(i).append("\n");
                }
                lineNumbers.setText(numbers.toString());
            }
            
            @Override
            public void insertUpdate(DocumentEvent e) { updateLineNumbers(); }
            @Override
            public void removeUpdate(DocumentEvent e) { updateLineNumbers(); }
            @Override
            public void changedUpdate(DocumentEvent e) { updateLineNumbers(); }
        });
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setRowHeaderView(lineNumbers);
        
        statusLabel = new JLabel("Ready");
        
        add(scrollPane, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }
    
    public String getCode() {
        return textArea.getText();
    }
    
    public void newFile() {
        textArea.setText("");
        currentFile = null;
        statusLabel.setText("New file created");
    }
    
    public void openFile(File file) {
        try {
            String content = new String(Files.readAllBytes(file.toPath()));
            textArea.setText(content);
            currentFile = file;
            statusLabel.setText("Opened: " + file.getName());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error opening file: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void saveFile(File file) {
        try {
            Files.write(file.toPath(), textArea.getText().getBytes());
            currentFile = file;
            statusLabel.setText("Saved: " + file.getName());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void cut() {
        textArea.cut();
    }
    
    public void copy() {
        textArea.copy();
    }
    
    public void paste() {
        textArea.paste();
    }
}