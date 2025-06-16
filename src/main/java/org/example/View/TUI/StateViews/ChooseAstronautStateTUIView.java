package org.example.View.TUI.StateViews;

public class ChooseAstronautStateTUIView {

    public String renderInstructions() {
        return "ChooseAstronautState State";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  choose cabin
                  ready
                """;
    }
}
