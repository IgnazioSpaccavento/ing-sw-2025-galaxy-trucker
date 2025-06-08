package org.example.View.TUI.StateViews;

public class DeclareEnginePowerStateTUIView {

    public String renderInstructions() {
        return "DeclareEnginePowerState State";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  add battery
                  ready
                  choose double engine
                """;
    }
}
