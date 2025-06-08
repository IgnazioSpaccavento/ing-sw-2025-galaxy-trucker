package org.example.View.TUI.StateViews;

public class SmallCannonFireStateTUIView {

    public String renderInstructions() {
        return "SmallCannonFireState State";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  throw dices
                  pass
                  activate
                """;
    }
}
