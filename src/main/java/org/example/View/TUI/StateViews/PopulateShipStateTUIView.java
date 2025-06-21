package org.example.View.TUI.StateViews;

import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;

public class PopulateShipStateTUIView implements StateTUIView{

    public String renderInstructions() {
        return "Populate Ship State!";
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {

    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  chooseCabine - Change from Astronaut to an alien
                  ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "";
    }
}
