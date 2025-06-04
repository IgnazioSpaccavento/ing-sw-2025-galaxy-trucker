package org.example.View.TUI;

import org.example.Game;
import org.example.Player;

public class TUIController {

    public static void printShipBuilding(Game game) {
        System.out.println("\n--- SHIP BUILDING PHASE ---");
        for (Player player : game.getConnectedPlayersList()) {
            System.out.println("Player: " + player.getNickname());
            System.out.println("Ship layout:");
            System.out.println(player.getShip().toString());
        }
    }
}
