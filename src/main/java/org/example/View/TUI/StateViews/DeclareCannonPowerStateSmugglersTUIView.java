package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.TUIView;

public class DeclareCannonPowerStateSmugglersTUIView implements StateTUIView {
    public String renderInstructions() {
        return "Declare Cannon Power Smugglers";
    }

    @Override
    public void render(TUIScreenBuffer buffer, Game game, Player player, int startY, int maxHeight) {

    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  declare double cannon + battery
                  deselect double cannon + battery
                  ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "";
    }
}
