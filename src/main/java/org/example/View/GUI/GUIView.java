package org.example.View.GUI;

import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;

public class GUIView {
    //private final ShipGUIView shipView;
    private final Game game;
    private final Player player;

    public GUIView(Game game, Player player) {
        this.game = game;
        this.player = player;
        Ship ship = player.getShip();
        //this.shipView = new ShipGUIView(ship);
        //ship.addPropertyChangeListener(shipView);
    }

    public void renderGame() {
    }


}
