package org.example.View.TUI.StateViews;

public class RemoveCargoStateTUIView {

    public String renderInstructions() {
        return "RemoveCargoState State";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  add cargo
                  remove cargo
                  remove battery
                  ready
                """;
    }
}
