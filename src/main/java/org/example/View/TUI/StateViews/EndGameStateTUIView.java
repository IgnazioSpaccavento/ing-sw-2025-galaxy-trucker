package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;

public class EndGameStateTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;
    public EndGameStateTUIView(Game game){
        this.game = game;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {

    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot){
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public String renderAvailableCommands() {
        return "";
    }

    @Override
    public String getStateTitle() {
        return "GAME OVER";
    }
}
