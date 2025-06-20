package org.example.View.TUI.StateViews;

public class PopulateShipStateTUIView {

    public String renderInstructions() {
        return "Populate Ship State!";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  chooseCabine - Change from Astronaut to an alien
                  ready
                """;
    }
}
