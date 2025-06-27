package org.example.View.TUI;

import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;

public class TUIView {
    private final ShipTUIView shipView;
    private final Game game;
    private final Player player;

    public TUIView(Game game, Player player) {
        this.game = game;
        this.player = player;
        Ship ship = player.getShip();
        this.shipView = new ShipTUIView(ship);
        ship.addPropertyChangeListener(shipView);
    }

    
    public String renderGame() {
        StringBuilder sb = new StringBuilder();
        try {
            if (shipView != null) {
                sb.append(shipView.renderShip()).append("\n");
            }
        } catch (Exception e) {
            sb.append("Error rendering game: ").append(e.getMessage()).append("\n");
            sb.append("Unable to render game view due to an error.\n");
        }
        return sb.toString();
    }

}
