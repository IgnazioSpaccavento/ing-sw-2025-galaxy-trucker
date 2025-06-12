package org.example.View.TUI;

import org.example.Game;
import org.example.Player;
import org.example.View.ViewController;

import java.beans.PropertyChangeEvent;
import java.util.List;
import java.util.Scanner;

public class TUIController implements ViewController {
    private final Scanner scanner;
    private TUIView tuiView;
    private Game game;
    private Player player;

    public TUIController() {
        scanner = new Scanner(System.in);
    }

    @Override
    public void setGameContext(Object game, Object player) {
        this.game = (Game) game;
        this.player = (Player) player;
        this.tuiView = new TUIView(this.game, this.player);

        if (this.game != null) {
            this.game.addPropertyChangeListener(this);
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        updateGameView();
    }

    @Override
    public void updateGameView() {
        if (tuiView != null) {
            tuiView.renderGame();
        }
    }

    @Override
    public void displayMessage(String message) {
        System.out.println(message);
    }

    @Override
    public void displayError(String error) {
        System.err.println("Error: " + error);
    }

    @Override
    public String getUserInput(String prompt) {
        if (!prompt.isEmpty()) {
            System.out.print(prompt);
        }
        return scanner.nextLine().trim();
    }

    @Override
    public int selectFromOptions(String prompt, List<String> options) {
        System.out.println(prompt);
        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + " -> " + options.get(i));
        }
        int choice;
        do {
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
                if (choice >= 1 && choice <= options.size()) {
                    return choice - 1;
                }
                System.err.println("Invalid choice. Please select a number between 1 and " + options.size());
            } catch (NumberFormatException e) {
                System.err.println("Invalid input. Please enter a number.");
            }
        } while (true);
    }

    @Override
    public int getIntInput(String prompt) {
        int result;
        do {
            try {
                String input = getUserInput(prompt);
                result = Integer.parseInt(input);
                return result;
            } catch (NumberFormatException e) {
                displayError("Invalid input. Please enter a number.");
            }
        } while (true);
    }
}