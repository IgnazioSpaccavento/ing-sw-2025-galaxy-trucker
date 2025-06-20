package org.example.View;

import java.beans.PropertyChangeListener;
import java.util.*;

public interface ViewController extends PropertyChangeListener {
    void displayMessage(String message);
    void displayError(String error);
    String getUserInput(String prompt);
    int selectFromOptions(String prompt, List<String> options);
    int getIntInput(String prompt);

    void updateGameView();
    void setGameContext(Object game, Object player);


}