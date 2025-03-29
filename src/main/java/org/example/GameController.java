package org.example;

import org.example.Components.*;
import org.example.DataStructures.MutablePair;

import java.awt.*;
import java.util.List;

public class GameController {
    public static Game game;
    private GameState currentState;

    public GameController(Game game) {
        this.game = game;
    }

    public boolean checkAstronaut(Player p, List<MutablePair<Point, Integer>> cabineRemoved) {
        for (MutablePair<Point, Integer> cabine : cabineRemoved) {
            Integer x = cabine.getKey().x;
            Integer y = cabine.getKey().y;
            Cabine c = (Cabine) p.getShip().getComponent(x, y);
            if (c.getNumAstronauts() < cabine.getValue()) {
               throw new IllegalStateException("You have not selected enough astronauts");
            }
        }
        return true;
    }

    public boolean checkAddCargo(Player p, Color color, CargoHold cargoHold) {
        if(color == Color.RED && !cargoHold.getSpecial()){
            return false;
        }
        if(cargoHold.getCargo().size() == cargoHold.getSize()){
            return false;
        }
        return true;
    }

    public boolean checkRemovedCargo(Player p, Color color, CargoHold cargoHold) {
        if (!cargoHold.getCargo().contains(color)) {
            return false;
        }
        return true;
    }

    public boolean checkBattery(Player p, BatteryComponent battery) {
        if (battery.getAvailability() == 0) {
            return false;
        }
        return true;
    }

}