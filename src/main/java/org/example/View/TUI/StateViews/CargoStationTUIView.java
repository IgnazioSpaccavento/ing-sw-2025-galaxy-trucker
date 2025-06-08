package org.example.View.TUI.StateViews;

public class CargoStationTUIView {

    public CargoStationTUIView() {
    }

    public String renderInstructions() {
        return "CargoStation State";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  ready
                  add cargo
                  remove cargo
                """;
    }
}
