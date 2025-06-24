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

    public void renderGame() {
        try {

            if (shipView != null) {
                System.out.println(shipView.renderShip());
                renderEnemyShips();
            }

        } catch (Exception e) {
            System.err.println("Error rendering game: " + e.getMessage());
            System.out.println("Unable to render game view due to an error.");
        }
    }

    private void renderEnemyShips() {
        try {
            //shipView.renderEnemyShips(game.getConnectedPlayersList(), player.getNickname());
        } catch (Exception e) {
            System.err.println("Error rendering enemy ships: " + e.getMessage());
        }
    }
}