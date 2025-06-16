package org.example.View.TUI.StateViews;

public class BigCannonFireStateTUIView {

    public String renderInstructions() {
        return "BigCannonFireState State";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  throw dices
                """;
    }
}
