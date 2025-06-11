package org.example.View;

import java.util.*;

public interface ViewController {
    void displayMessage(String message);
    void displayError(String error);
    String getUserInput(String prompt);
    int selectFromOptions(String prompt, List<String> options);
    int getIntInput(String prompt);
}