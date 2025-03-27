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


    // @ returns true if the player ho performed the action is respecting his turn of choice

    public boolean allowedToChoose(Player player, int allowedIndex){
        Player allowedPlayer = game.getRanking().get(allowedIndex).getKey();
        return(player.equals(allowedPlayer));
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

    /*
    @ checks if the indicated Points are all battery components
    @ checks if the indicated amount of used battery for each component is
    @ available in the battery component
     */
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
            int available = ((BatteryComponent) currentComponent).getAvailability();
            if(available < batteries.get(i).getValue())
                return 0;
        }
        // passes parameters to Model (Ship)
        currentShip.removeBatteries(batteries);
        return 1;
    }

    /*
    @ checks if the indicated Points are all Cabine
    @ checks if the indicated amount of used astronauts for each component is available
    @ returns true if the number of total selected astros == needed astros
     */
    public boolean checkIfAllCabines(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros, int neededAstro){
        Ship currentShip = player.getShip();
        int size = chosenCabAndAstros.size();
        int playerAstro = 0;
        for(int i = 0; i < size; i++){
            Point currentPoint = chosenCabAndAstros.get(i).getKey();
            int x = (int) currentPoint.getX();
            int y = (int) currentPoint.getY();
            Component currentComponent = currentShip.getComponent(x, y);
            if(!(currentComponent instanceof Cabine))
                return false;
            int available = ((Cabine) currentComponent).getNumAstronauts();
            if(available < chosenCabAndAstros.get(i).getValue())
                return false;

            playerAstro += chosenCabAndAstros.get(i).getValue();
        }
        if(playerAstro == neededAstro)
            return true;
        else return false;
    }

    public boolean checkCargoAvailability(Player player, List<MutablePair<Point, Color>> addedCargo){

    }

    // @ returns true if the indicated cargos are available in the card
    public boolean checkCargoMatch(Color chosenCargo, List<Color> available){
        int size = available.size();
        for(int i = 0; i < size; i++)
            if(available.get(i).equals(chosenCargo))
                return true;
        return false;
    }

    /*
    @ checks if the indicated Points are all Cargo Holds
     */
    public boolean checkIfAllCargoHolds(Player player, List<Point> cargoHolds){
        Ship currentShip = player.getShip();
        int size = cargoHolds.size();
        for(int i = 0; i < size; i++){
            Point currentPoint = cargoHolds.get(i);
            int x = (int) currentPoint.getX();
            int y = (int) currentPoint.getY();
            Component component = currentShip.getComponent(x, y);
            if(!((component instanceof CargoHold) || (component instanceof SpecialCargoHold)))
                return false;
        }
        return true;
    }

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

}