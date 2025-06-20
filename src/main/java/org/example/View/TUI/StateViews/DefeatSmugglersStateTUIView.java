package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;

public class DefeatSmugglersStateTUIView implements StateTUIView {

    public String renderInstructions() {
        return "DefeatSmugglersState State";
    }

    @Override
    public void render(TUIScreenBuffer buffer, Game game, Player player, int startY, int maxHeight) {

    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  remove cargo
                  add cargo
                  ready
                  add battery
                  remove battery
                """;
    }

    @Override
    public String getStateTitle() {
        return "";
    }
}
