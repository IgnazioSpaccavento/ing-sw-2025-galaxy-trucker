package org.example.View.TUI.StateViews;

public class DefendSmallMeteorTUIView {

    public String renderInstructions() {
        return "DefendSmallMeteor State";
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
