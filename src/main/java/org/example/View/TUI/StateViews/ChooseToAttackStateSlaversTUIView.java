package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.TUIView;

public class ChooseToAttackStateSlaversTUIView implements StateTUIView {

    public String renderInstructions() {
        return "ChooseToAttackStateSlavers State";
    }

    @Override
    public void render(TUIScreenBuffer buffer, Game game, Player player, int startY, int maxHeight) {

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
        return "";
    }
}
