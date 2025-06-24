package org.example.View.TUI.StateViews;

import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;

public class EndGameStateTUIView implements StateTUIView {
    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {

    }

    @Override
    public String renderAvailableCommands() {
        return "";
    }

    @Override
    public String getStateTitle() {
        return "";
    }
}
