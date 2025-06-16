package org.example.View.TUI.StateViews;

public class DeclareCannonPowerStateSmugglersTUIView {
    public String renderInstructions() {
        return "Declare Cannon Power Smugglers";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  declare double cannon + battery
                  deselect double cannon + battery
                  ready
                """;
    }
}
