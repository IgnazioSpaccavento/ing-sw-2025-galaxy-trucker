package org.example.View.TUI.StateViews;

public class DrawCardStateTUIView {

    public String renderInstructions() {
        return "Draw Card State!";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  draw card       - Take a card from the deck
                """;
    }
}
