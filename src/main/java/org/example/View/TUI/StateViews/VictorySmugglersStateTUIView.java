package org.example.View.TUI.StateViews;

public class VictorySmugglersStateTUIView {

    public String renderInstructions() {
        return "VictorySmugglersState State";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  add cargo
                  remove cargo
                  ready
                """;
    }
}
