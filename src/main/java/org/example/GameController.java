package org.example;

import java.awt.Color;
import java.awt.Point;
import java.util.List;

import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;

public class GameController {
    public static Game game;
    private GameState currentState;

    public GameController(Game game) {
        this.game = game;
    }

    public boolean checkAstronaut(Player p, Cabine cabine) {
        if (cabine.getNumAstronauts() == 0) {
            return false;
        }
        return true;
    }

    // @ returns true if the player who performed the action is respecting his turn of choice
    public boolean checkAddCargo(Player p, Color color, CargoHold cargoHold) {
        if (color == Color.RED && !cargoHold.getSpecial()) {
            return false;
        }
        if (cargoHold.getCargo().size() == cargoHold.getSize()) {
            return false;
        }
        return true;
    }

    // NON penso serva - Michele
    // @ returns true if the indicated cargos are available in the card
    public boolean checkCargoMatch(Color chosenCargo, List<Color> available){
        int size = available.size();
        for(int i = 0; i < size; i++)
            if(available.get(i).equals(chosenCargo))
                return true;
        return false;
    }
    /*
    VA MODIFICATA ----> NO INSTANCEOF
    // checks if all the selected points are cabines
    // checks if the selected cabines have an adiacent cabine
    // if it has an adiacent cabine, checks if that one has at least 1 astronaut
    public boolean checkInfectable(Player player, List<Point> cabines){
        Ship ship = player.getShip();
        int size = cabines.size();
        for(int i = 0; i < size; i++){
            Point point = cabines.get(i);
            int x = (int) point.getX();
            int y = (int) point.getY();
            Component component = ship.getComponent(x, y);
            if(!(component instanceof Cabine))
                return false;

            Component front = ship.getComponent(x, y-1);
            Component right = ship.getComponent(x+1, y);
            Component back = ship.getComponent(x, y+1);
            Component left = ship.getComponent(x-1, y);

            if((front instanceof Cabine && ((Cabine) front).getNumAstronauts() > 0)
            || (right instanceof Cabine && ((Cabine) right).getNumAstronauts() > 0)
            || (back instanceof Cabine && ((Cabine) back).getNumAstronauts() > 0)
            || (left instanceof Cabine && ((Cabine) left).getNumAstronauts() > 0)){

                return true;
            }
        }
        return false;
    }

     */

    // @ returns true if the player ho performed the action is respecting his turn of choice

    public boolean allowedToChoose(Player player, int allowedIndex){
        Player allowedPlayer = game.getRanking().get(allowedIndex).getKey();
        return(player.equals(allowedPlayer));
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

    public boolean checkInfectable(Player player, List<Point> infectedCabin) {
        return true;
    }
}