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

    public double checkCannonStrength(int indexOfPlayer, List<Point> cannons, List<MutablePair<Point, Integer>> batteries) {
        double cannonPower = 0.0;
        int neededBatteries = 0;
        for (Point coordinates : cannons) {
            Component component = ranking.get(indexOfPlayer).getKey().getShip().getComponent(coordinates.x, coordinates.y);
            if (component instanceof SingleCannon) {
                if (component.getFront() == ConnectionType.FUNCTION) {
                    cannonPower++;
                } else {
                    cannonPower += 0.5;
                }
            } else if (component instanceof DoubleCannon) {
                neededBatteries++;
                if (component.getFront() == ConnectionType.FUNCTION) {
                    cannonPower += 2;
                } else {
                    cannonPower++;
                }
            } else if (component instanceof Cabine cabine) {
                if (!cabine.hasPurpleAlien()) {
                    throw new IllegalArgumentException("Wrong cabine");
                }
                cannonPower += 2;
            } else {
                throw new IllegalArgumentException("Wrong component type");
            }
        }
        List<Point> cannons_ship = new ArrayList<>();
        for (int z = 0; z < 11; z++) {
            for (int y = 0; y < 12; y++) {
                Component c = ranking.get(indexOfPlayer).getKey().getShip().getShip()[z][y];
                if (c instanceof SingleCannon) {
                    cannons_ship.add(new Point(z, y));
                }
            }
        }
        for (Point point : cannons_ship) {
            if (!cannons.contains(point)) {
                throw new IllegalArgumentException("Missing a cannon");
            }
        }
        int usedBatteries = 0;
        for (int j = 0; j < batteries.size(); j++) {
            Point coordinates = batteries.get(j).getKey();
            int quantity = batteries.get(j).getValue();
            Component component = ranking.get(indexOfPlayer).getKey().getShip().getComponent(coordinates.x, coordinates.y);
            if (component instanceof BatteryComponent battery) {
                if (battery.getAvailability() < quantity) {
                    throw new IllegalArgumentException("Not enough batteries");
                } else {
                    usedBatteries++;
                }
            } else {
                throw new IllegalArgumentException("Wrong component type");
            }
        }
        if (usedBatteries != neededBatteries) {
            throw new IllegalArgumentException("Not enough batteries");
        }
        return cannonPower;
    }

}