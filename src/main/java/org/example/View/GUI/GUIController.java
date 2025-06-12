package org.example.View.GUI;

import org.example.Game;
import org.example.Player;
import org.example.View.ViewController;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.util.List;

public class GUIController implements ViewController {
    private JFrame mainFrame;
    private JTextArea messageArea;
    private JScrollPane scrollPane;
    private Game game;
    private Player player;

    public GUIController() {
        initializeGUI();
    }

    @Override
    public void setGameContext(Object game, Object player) {
        this.game = (Game) game;
        this.player = (Player) player;

        if (this.game != null) {
            this.game.addPropertyChangeListener(this);
        }

        if (this.player != null && mainFrame != null) {
            SwingUtilities.invokeLater(() -> {
                mainFrame.setTitle("Galaxy Trucker - " + this.player.getNickname());
            });
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        updateGameView();
    }

    @Override
    public void updateGameView() {
        if (game != null && player != null) {
            SwingUtilities.invokeLater(() -> {
                displayMessage("=== Game State Updated ===");
                displayMessage("Current State: " + game.getCurrState().stateToString());
                displayMessage("Player: " + player.getNickname());
                displayMessage("==========================");
            });
        }
    }

    private void initializeGUI() {
        SwingUtilities.invokeLater(() -> {
            mainFrame = new JFrame("Galaxy Trucker");
            mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            mainFrame.setSize(800, 600);
            mainFrame.setLocationRelativeTo(null);

            messageArea = new JTextArea();
            messageArea.setEditable(false);
            messageArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            messageArea.setBackground(Color.BLACK);
            messageArea.setForeground(Color.GREEN);

            scrollPane = new JScrollPane(messageArea);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

            mainFrame.add(scrollPane, BorderLayout.CENTER);
            mainFrame.setVisible(true);
        });
    }

    @Override
    public void displayMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            messageArea.append(message + "\n");
            messageArea.setCaretPosition(messageArea.getDocument().getLength());
        });
    }

    @Override
    public void displayError(String error) {
        SwingUtilities.invokeLater(() -> {
            messageArea.append("ERROR: " + error + "\n");
            messageArea.setCaretPosition(messageArea.getDocument().getLength());
        });
    }

    @Override
    public String getUserInput(String prompt) {
        String input = JOptionPane.showInputDialog(mainFrame, prompt);
        if (input == null) {
            return "";
        }
        displayMessage("> " + input);
        return input.trim();
    }

    @Override
    public int selectFromOptions(String prompt, List<String> options) {
        String[] optionsArray = options.toArray(new String[0]);
        int choice = JOptionPane.showOptionDialog(
                mainFrame,
                prompt,
                "Select Option",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                optionsArray,
                optionsArray[0]
        );

        if (choice != -1) {
            displayMessage("> Selected: " + options.get(choice));
        }

        return choice == -1 ? 0 : choice;
    }

    @Override
    public int getIntInput(String prompt) {
        String input;
        int result;
        do {
            input = getUserInput(prompt);
            if (input.isEmpty()) {
                return 0;
            }
            try {
                result = Integer.parseInt(input);
                return result;
            } catch (NumberFormatException e) {
                displayError("Invalid input. Please enter a number.");
            }
        } while (true);
    }
}