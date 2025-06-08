package org.example.View.TUI.StateViews;

public class DefeatSmugglersStateTUIView {

    public String renderInstructions() {
        return "DefeatSmugglersState State";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  remove cargo
                  add cargo
                  ready
                  add battery
                  remove battery
                """;
    }
}
