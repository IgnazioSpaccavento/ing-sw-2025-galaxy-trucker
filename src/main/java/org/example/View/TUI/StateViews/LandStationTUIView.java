package org.example.View.TUI.StateViews;

public class LandStationTUIView {

    public String renderInstructions() {
        return "LandStation State";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  print ship             - Display a visualization of your ship
                  print ship legend      - Show components legend
                  ready
                  pass
                """;
    }
}
