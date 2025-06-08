package org.example.View.TUI;

import org.example.Game;
import org.example.Player;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class TUIController implements PropertyChangeListener {
    private final TUIView tuiView;

    public TUIController(Game game, Player player) {
        this.tuiView = new TUIView(game, player);
        game.addPropertyChangeListener(this);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        tuiView.renderGame();
    }
}
