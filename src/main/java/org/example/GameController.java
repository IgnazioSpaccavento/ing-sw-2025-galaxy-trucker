package org.example;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Ship.Ship;
import org.example.States.WaitingCardState;

import java.awt.*;
import java.util.*;
import java.util.List;

public class GameController {
    public static Game game;
    private GameState gameState;

    public GameController(Game game){
        this.game = game;
    }

    // Checks if the components are all Engines and return the number of Double Engines
    public int checkIfAllEngines(Player player, List<Point> engines){
        Ship currentShip = player.getShip();
        int size = engines.size();
        int countDoubleEngine = 0;
        for(int i = 0; i < size; i++){
            Point currentPoint = engines.get(i);
            int x = (int) currentPoint.getX();
            int y = (int) currentPoint.getY();
            Component currentComponent = currentShip.getComponent(x, y);
            if(!(currentComponent instanceof Cabine) && !(currentComponent instanceof SingleEngine) && !(currentComponent instanceof DoubleEngine))
                return -1;
            if (currentComponent instanceof Cabine && !((Cabine) currentComponent).hasBrownAlien())
                return -1;
            if(currentComponent instanceof DoubleEngine)
                countDoubleEngine++;
        }
        return countDoubleEngine;
    }

    public int checkIfAllBatteries(Player player, List<MutablePair<Point, Integer>> batteries){
        Ship currentShip = player.getShip();
        int size = batteries.size();
        for(int i = 0; i < size; i++){
            Point currentPoint = batteries.get(i).getKey();
            int x = (int) currentPoint.getX();
            int y = (int) currentPoint.getY();
            Component currentComponent = currentShip.getComponent(x, y);
            if(!(currentComponent instanceof BatteryComponent))
                return -1;
            int availableBatteries = ((BatteryComponent) currentComponent).getAvailability();
            if(availableBatteries < batteries.get(i).getValue())
                return 0;
        }
        // passes parameters to Model (Ship)
        currentShip.removeBatteries(batteries);
        return 1;
    }

}