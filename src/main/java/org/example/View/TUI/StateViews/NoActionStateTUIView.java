package org.example.View.TUI.StateViews;

public class NoActionStateTUIView {
    public String renderInstructions() {
        return "No Action State!";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                """;
    }
}
