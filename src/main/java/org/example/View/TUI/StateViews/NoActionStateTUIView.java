package org.example.View.TUI.StateViews;

public class NoActionStateTUIView {
    public String renderInstructions() {
        return "No Action State!";
    }

    public String renderAvailableCommands() {
        return """
                ═══ GAME READY ═══
                All players connected - waiting for game to start
                
                Available commands:
                  start game            - Start the game (only first player)
                  state                 - Shows the current game status
                  -chat <message>       - Send a message to the chat
                  quit                  - Exit the game
                """;
    }
}