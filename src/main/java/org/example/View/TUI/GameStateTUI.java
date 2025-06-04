package org.example.View.TUI;

import org.example.Game;
import org.example.States.ShipBuildingState;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class GameStateTUI implements PropertyChangeListener {

    private final Game game;

    public GameStateTUI(Game game) {
        this.game = game;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if ("gameState".equals(evt.getPropertyName())) {
            if (evt.getNewValue() instanceof ShipBuildingState) {
                TUIController.printShipBuilding(game);
            }
        }
    }
}
