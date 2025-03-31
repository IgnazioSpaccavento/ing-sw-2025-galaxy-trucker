package org.example;

import java.awt.Color;
import java.awt.Point;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.Ship.Ship;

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

    ///// SHIP BUILDING STATE///////////////////////////////////////////////////////////////////////////////////////////
    public boolean checkLinkagesCompatibility(Player p, int x, int y, Component component) {
        Ship ship = p.getShip();

        int frontComponentLink = ship.getComponent(x, y - 1).getBack().getLinkages();
        int rightComponentLink = ship.getComponent(x + 1, y).getLeft().getLinkages();
        int backComponentLink = ship.getComponent(x, y + 1).getFront().getLinkages();
        int leftComponentLink = ship.getComponent(x - 1, y).getRight().getLinkages();

        int front = component.getFront().getLinkages();
        int right = component.getRight().getLinkages();
        int back = component.getBack().getLinkages();
        int left = component.getLeft().getLinkages();
        switch (front) {
            case 0:
                if (frontComponentLink != 0 && frontComponentLink != -1)
                    return false;
            case 1:
                if (frontComponentLink != 1 && frontComponentLink != 3)
                    return false;
            case 2:
                if (frontComponentLink != 2 && frontComponentLink != 3)
                    return false;
        }
        switch (right) {
            case 0:
                if (rightComponentLink != 0 && rightComponentLink != -1)
                    return false;
            case 1:
                if (rightComponentLink != 1 && rightComponentLink != 3)
                    return false;
            case 2:
                if (rightComponentLink != 2 && rightComponentLink != 3)
                    return false;
        }
        switch (back) {
            case 0:
                if (backComponentLink != 0 && backComponentLink != -1)
                    return false;
            case 1:
                if (backComponentLink != 1 && backComponentLink != 3)
                    return false;
            case 2:
                if (backComponentLink != 2 && backComponentLink != 3)
                    return false;
        }
        switch (left) {
            case 0:
                if (leftComponentLink != 0 && leftComponentLink != -1)
                    return false;
            case 1:
                if (leftComponentLink != 1 && leftComponentLink != 3)
                    return false;
            case 2:
                if (leftComponentLink != 2 && leftComponentLink != 3)
                    return false;
        }

        return true;
    }
    public boolean checkIfInFrontOfCannonEngine(Player p, int x, int y) {
        Ship ship = p.getShip();
        int frontComponent = ship.getComponent(x, y - 1).getBack().getLinkages();
        int rightComponent = ship.getComponent(x + 1, y).getLeft().getLinkages();
        int backComponent = ship.getComponent(x, y + 1).getFront().getLinkages();
        int leftComponent = ship.getComponent(x - 1, y).getRight().getLinkages();


    // @ returns true if the player who performed the action is respecting his turn of choice
        // Returns true if the component is placed in front of a cannon shooter
        if (frontComponent == -1 || rightComponent == -1 || backComponent == -1 || leftComponent == -1)
            return false;

        return true;
    }
    public boolean checkPutableComponent(Player p, int x, int y, Component component){
        Ship ship = p.getShip();
        if((component instanceof SingleEngine || component instanceof DoubleEngine) && component.getBack().getLinkages() != -1)
            return false;

        if(component instanceof SingleCannon || component instanceof DoubleCannon){
            int front = component.getFront().getLinkages();
            int right = component.getRight().getLinkages();
            int back = component.getBack().getLinkages();
            int left = component.getLeft().getLinkages();

            if(front == -1){
                Component frontComponent = ship.getComponent(x, y-1);
                return (frontComponent instanceof Empty || frontComponent instanceof NotPlaceble);
            }
            if(right == -1){
                Component rightComponent = ship.getComponent(x+1, y);
                return (rightComponent instanceof Empty || rightComponent instanceof NotPlaceble);
            }
            if(back == -1){
                Component backComponent = ship.getComponent(x, y+1);
                return (backComponent instanceof Empty || backComponent instanceof NotPlaceble);
            }
            if(left == -1){
                Component leftComponent = ship.getComponent(x-1, y);
                return (leftComponent instanceof Empty || leftComponent instanceof NotPlaceble);
            }
        }

        return false;
    }

    public boolean bookable(Player player){
        return player.getShip().getBookableComponent() > 0;
    }

    // Open Space State:
    public boolean checkBattery(BatteryComponent battery) {
        return battery.getAvailability() > 0;
    }


    ///// ABANDONED STATION STATE ///////////////////////////////////////////////////////////

    public boolean checkEnoughAstronauts(Player p, int needed){
        Ship ship = p.getShip();
        return ship.getNumAstronaut() >= needed;
    }
    public boolean checkAstronaut(Player p, Cabine cabine, int chosenAstros) {return cabine.getNumAstronauts() >= chosenAstros;}
    public boolean checkCargoMatch(Color chosenCargo, List<Color> available){return available.contains(chosenCargo);}
    public boolean checkAddCargo(Player p, Color color, CargoHold cargoHold) {
        if (color == Color.RED && !cargoHold.getSpecial()) {
            return false;
        }
        if (cargoHold.getCargo().size() == cargoHold.getSize()) {
            return false;
        }
        return true;
    }
    public boolean checkCargoPresent(Color cargo, CargoHold cargoHold){return cargoHold.getCargo().contains(cargo);}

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
        return true;
    }
}