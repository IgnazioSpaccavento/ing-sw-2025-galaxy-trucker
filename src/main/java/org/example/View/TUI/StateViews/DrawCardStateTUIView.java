package org.example.View.TUI.StateViews;

public class DrawCardStateTUIView {

    public String renderInstructions() {
        return "Draw Card State!";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  draw card       - Take a card from the deck
                """;
    }
}
