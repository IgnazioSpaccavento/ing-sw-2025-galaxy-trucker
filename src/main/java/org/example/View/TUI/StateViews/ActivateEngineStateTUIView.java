package org.example.View.TUI.StateViews;

public class ActivateEngineStateTUIView {


    public String renderInstructions() {
        return "ActivateEngineState State";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  choose double engine + battery
                  deselect double engine + battery
                  ready
                """;
    }
}
