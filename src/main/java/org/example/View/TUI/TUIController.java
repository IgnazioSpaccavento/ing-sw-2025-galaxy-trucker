package org.example.View.TUI;

import org.example.Game;
import org.example.Player;
import java.util.HashMap;
import java.util.Map;
import org.example.Ship.Ship;

public class TUIController {
    private static final Map<Ship, ShipTUIView> shipViews = new HashMap<>();

    public static void registerShipViews(Game game) {
        for (Player player : game.getConnectedPlayersList()) {
            Ship ship = player.getShip();
            if (!shipViews.containsKey(ship)) {
                ShipTUIView view = new ShipTUIView(ship);
                ship.addPropertyChangeListener(view);
                shipViews.put(ship, view);
            }
        }
    }

    public static void printShipBuilding(Game game) {
        System.out.println("\n--- SHIP BUILDING PHASE ---");
        for (Player player : game.getConnectedPlayersList()) {
            Ship ship = player.getShip();
            ShipTUIView view = shipViews.get(ship);
            System.out.println("Player: " + player.getNickname());
            System.out.println("Ship layout:");
            if (view != null) {
                System.out.println(view.render());
            } else {
                System.out.println("(Nessuna view registrata per questa nave)");
            }
        }
    }

}
