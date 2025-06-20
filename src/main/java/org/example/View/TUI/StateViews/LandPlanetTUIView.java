package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.TUIView;

public class LandPlanetTUIView implements StateTUIView {

    public String renderInstructions() {
        return "LandPlanet State";
    }

    @Override
    public void render(TUIScreenBuffer buffer, Game game, Player player, int startY, int maxHeight) {

    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  choose planet {integer}
                  ready
                  pass
                """;
    }

    @Override
    public String getStateTitle() {
        return "";
    }
}
