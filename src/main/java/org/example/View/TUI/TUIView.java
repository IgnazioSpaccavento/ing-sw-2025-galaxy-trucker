package org.example.View.TUI;

import org.example.Game;

public class TUIView {

    public TUIView(Game game) {
        game.addPropertyChangeListener(new GameStateTUI(game));
    }
}
