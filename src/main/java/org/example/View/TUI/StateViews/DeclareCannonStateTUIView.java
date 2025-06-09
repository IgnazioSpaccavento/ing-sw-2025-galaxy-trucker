package org.example.View.TUI.StateViews;

public class DeclareCannonStateTUIView {

    public String renderInstructions() {
        return "DeclareCannonState State";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  add battery
                  declare double cannon
                  ready
                """;
    }
}
