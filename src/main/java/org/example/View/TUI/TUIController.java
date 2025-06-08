package org.example.View.TUI;

import org.example.Game;
import org.example.Player;

public class TUIController {
    private final TUIView tuiView;

    public TUIController(Game game, Player player) {
        this.tuiView = new TUIView(game, player);
    }

    public void updateView() {
        tuiView.renderGame();
    }
}
