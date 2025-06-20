package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.TUIView;

public class CargoStationTUIView implements StateTUIView {

    public CargoStationTUIView() {
    }

    public String renderInstructions() {
        return "CargoStation State";
    }

    @Override
    public void render(TUIScreenBuffer buffer, Game game, Player player, int startY, int maxHeight) {

    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  ready
                  add cargo
                  remove cargo
                """;
    }

    @Override
    public String getStateTitle() {
        return "";
    }
}
