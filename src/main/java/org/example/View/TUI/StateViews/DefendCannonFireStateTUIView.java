package org.example.View.TUI.StateViews;

public class DefendCannonFireStateTUIView {

    public String renderInstructions() {
        return "DefendCannonFireState State";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  activate
                  throw dices
                """;
    }
}
