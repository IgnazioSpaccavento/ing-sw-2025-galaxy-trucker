package org.example.View;

import java.beans.PropertyChangeListener;
import java.util.List;

/**
 * Interface for controllers that manage the interaction between the user interface and the game logic.
 * Extends PropertyChangeListener to support property change notifications from the model.
 * Provides methods for displaying messages, handling user input, and updating the game view context.
 */
public interface ViewController extends PropertyChangeListener {
    /**
     * Displays a general message to the user.
     *
     * @param message the message to display
     */
    void displayMessage(String message);

    /**
     * Displays an error message to the user.
     *
     * @param error the error message to display
     */
    void displayError(String error);

    /**
     * Prompts the user for input and returns the entered string.
     *
     * @param prompt the prompt message to display
     * @return the user's input as a string
     */
    String getUserInput(String prompt);

    /**
     * Prompts the user to select from a list of options.
     *
     * @param prompt  the prompt message to display
     * @param options the list of options to choose from
     * @return the index of the selected option
     */
    int selectFromOptions(String prompt, List<String> options);

    /**
     * Prompts the user for an integer input.
     *
     * @param prompt the prompt message to display
     * @return the integer value entered by the user
     */
    int getIntInput(String prompt);

    /**
     * Updates the game view to reflect the latest state.
     */
    void updateGameView();

    /**
     * Sets the game and player context for the view controller.
     *
     * @param game   the game context object
     * @param player the player context object
     */
    void setGameContext(Object game, Object player);

}