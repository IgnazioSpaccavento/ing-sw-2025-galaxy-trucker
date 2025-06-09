package org.example.View.TUI.StateViews;

public class LandPlanetTUIView {

    public String renderInstructions() {
        return "LandPlanet State";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  print ship             - Display a visualization of your ship
                  print ship legend      - Show components legend
                  choose planet {integer}
                  ready
                  pass
                """;
    }
}
