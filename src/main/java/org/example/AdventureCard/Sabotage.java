package org.example.AdventureCard;

import org.example.Game;
import org.example.Player;

public class Sabotage extends AdventureCard {
    public Sabotage() {
    }

    public void playCard(Game game) {

    }

    public void playCard(Player player, int row, int col) {
        player.getShip().removeComponent(row, col);
    }
}

