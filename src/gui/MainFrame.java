package src.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.filechooser.FileNameExtensionFilter;

public class MainFrame extends JFrame {
    private EditorPanel editorPanel;
    private ResultsPanel resultsPanel;
    private JTabbedPane tabbedPane;
    
    public MainFrame() {
        setTitle("Java Lexical-Syntactic Analyzer - TP01");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        initMenuBar();
        initComponents();
    }
    
    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // File Menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem newItem = new JMenuItem("New");
        JMenuItem openItem = new JMenuItem("Open");
        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        newItem.addActionListener(e -> editorPanel.newFile());
        openItem.addActionListener(e -> openFile());
        saveItem.addActionListener(e -> saveFile());
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(newItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        // Edit Menu
        JMenu editMenu = new JMenu("Edit");
        JMenuItem cutItem = new JMenuItem("Cut");
        JMenuItem copyItem = new JMenuItem("Copy");
        JMenuItem pasteItem = new JMenuItem("Paste");
        
        cutItem.addActionListener(e -> editorPanel.cut());
        copyItem.addActionListener(e -> editorPanel.copy());
        pasteItem.addActionListener(e -> editorPanel.paste());
        
        editMenu.add(cutItem);
        editMenu.add(copyItem);
        editMenu.add(pasteItem);
        
        // Analyze Menu
        JMenu analyzeMenu = new JMenu("Analyze");
        JMenuItem analyzeItem = new JMenuItem("Analyze Code");
        analyzeItem.addActionListener(e -> analyzeCode());
        analyzeMenu.add(analyzeItem);
        
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(analyzeMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void initComponents() {
        editorPanel = new EditorPanel();
        resultsPanel = new ResultsPanel();
        
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Editor", editorPanel);
        tabbedPane.addTab("Analysis Results", resultsPanel);
        
        add(tabbedPane);
    }
    
    private void openFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Java Files", "java"));
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            editorPanel.openFile(fileChooser.getSelectedFile());
        }
    }
    
    private void saveFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Java Files", "java"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            editorPanel.saveFile(fileChooser.getSelectedFile());
        }
    }
    
    private void analyzeCode() {
        String code = editorPanel.getCode();
        resultsPanel.analyzeCode(code);
        tabbedPane.setSelectedIndex(1); // Switch to results tab
    }
}