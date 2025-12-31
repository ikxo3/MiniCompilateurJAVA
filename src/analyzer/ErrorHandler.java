package src.analyzer;


import java.util.ArrayList;
import java.util.List;

public class ErrorHandler {
    private List<String> errors;
    
    public ErrorHandler() {
        errors = new ArrayList<>();
    }
    
    public void addError(String error, int line) {
        errors.add("Line " + line + ": " + error);
    }
    
    public void addError(String error) {
        errors.add(error);
    }
    
    public List<String> getErrors() {
        return errors;
    }
    
    public boolean hasErrors() {
        return !errors.isEmpty();
    }
    
    public void clearErrors() {
        errors.clear();
    }
}