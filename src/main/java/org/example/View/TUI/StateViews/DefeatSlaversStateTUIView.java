package org.example.View.TUI.StateViews;

public class DefeatSlaversStateTUIView {

    public String renderInstructions() {
        return "DefeatSlaversState State";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  add astronaut
                  remove astronaut
                  ready
                """;
    }
}
