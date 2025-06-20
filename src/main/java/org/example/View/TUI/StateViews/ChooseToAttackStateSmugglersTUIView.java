package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;

public class ChooseToAttackStateSmugglersTUIView implements StateTUIView {

    public String renderInstructions() {
        return "ChooseToAttackStateSmugglers State";
    }

    @Override
    public void render(TUIScreenBuffer buffer, Game game, Player player, int startY, int maxHeight) {
        //DA IMPLEMENTARE
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  pass
                  ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "Choose To Attack State Smugglers";
    }
}
