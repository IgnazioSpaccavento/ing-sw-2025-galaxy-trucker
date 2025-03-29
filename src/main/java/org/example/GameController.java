package org.example;

import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Ship.Ship;

import java.awt.*;
import java.util.List;

public class GameController {
    public static Game game;
    private GameState currentState;

    public GameController(Game game) {
        this.game = game;
    }

    /**
     * @param p The player who performed the action
     * @return true if the player has already booked less than 2 components
     */
    public boolean bookable(Player p){return (p.getShip().getBookableComponent() > 0);}

    /**
     * Checks if the component's linkages are compatible with the adiacent components
     * @param p The player who performed the action
     * @param component the component that the player wants to put in the ship
     * @return true if the component's linkages are compatible with the adiacent components
     */
    public boolean checkLinkagesCompatibility(Player p, int x, int y, Component component){
        Ship ship = p.getShip();
        ConnectionType frontComponentLink = ship.getComponent(x, y-1).getBack();
        ConnectionType rightComponentLink = ship.getComponent(x+1, y).getLeft();
        ConnectionType backComponentLink = ship.getComponent(x, y+1).getFront();
        ConnectionType leftComponentLink = ship.getComponent(x-1, y).getRight();

        ConnectionType front = component.getFront();
        ConnectionType right = component.getRight();
        ConnectionType back = component.getBack();
        ConnectionType left = component.getLeft();

        switch (front){
            case SINGLE:
                if(frontComponentLink != ConnectionType.SINGLE && frontComponentLink != ConnectionType.UNIVERSAL)
                    return false;
            case DOUBLE:
                if(frontComponentLink != ConnectionType.DOUBLE && frontComponentLink != ConnectionType.UNIVERSAL)
                    return false;
            case SMOOTH:
                if(frontComponentLink != ConnectionType.SMOOTH)
                    return false;
        }
        switch (right){
            case SINGLE:
                if(rightComponentLink != ConnectionType.SINGLE && rightComponentLink != ConnectionType.UNIVERSAL)
                    return false;
            case DOUBLE:
                if(rightComponentLink != ConnectionType.DOUBLE && rightComponentLink != ConnectionType.UNIVERSAL)
                    return false;
            case SMOOTH:
                if(rightComponentLink != ConnectionType.SMOOTH)
                    return false;
        }
        switch (back){
            case SINGLE:
                if(backComponentLink != ConnectionType.SINGLE && backComponentLink != ConnectionType.UNIVERSAL)
                    return false;
            case DOUBLE:
                if(backComponentLink != ConnectionType.DOUBLE && backComponentLink != ConnectionType.UNIVERSAL)
                    return false;
            case SMOOTH:
                if(backComponentLink != ConnectionType.SMOOTH)
                    return false;
        }
        switch (left){
            case SINGLE:
                if(leftComponentLink != ConnectionType.SINGLE && leftComponentLink != ConnectionType.UNIVERSAL)
                    return false;
            case DOUBLE:
                if(leftComponentLink != ConnectionType.DOUBLE && leftComponentLink != ConnectionType.UNIVERSAL)
                    return false;
            case SMOOTH:
                if(leftComponentLink != ConnectionType.SMOOTH)
                    return false;
        }


        return true;
    }

    /**
     * Checks if the component is being placed in front of the cannon shooter or behind the engine
     * @param p
     * @param x
     * @param y
     * @return returns true if the component is being placed in front of the cannon shooter or behind the engine
     */
    public boolean checkIfInFrontOfCannonEngine(Player p, int x, int y){
        Ship ship = p.getShip();

        Component frontComponent = ship.getComponent(x, y-1);
        Component rightComponent = ship.getComponent(x+1, y);
        Component backComponent = ship.getComponent(x, y+1);
        Component leftComponent = ship.getComponent(x-1, y);

        // Returns true if the component is placed in front of a cannon shooter
        if(frontComponent.getBack() == ConnectionType.FUNCTION)
            return false;
        if(rightComponent.getLeft() == ConnectionType.FUNCTION)
            return false;
        if(backComponent.getFront() == ConnectionType.FUNCTION)
            return false;
        if(leftComponent.getRight() == ConnectionType.FUNCTION)
            return false;

        return true;
    }

    /**
     * Checks if the component is being placed correctly.
     * If the component is an engine, it checks whether the engine is oriented in the back
     * If the component is a cannon, it checks whether the cannon is aiming an empty point
     * @param p The player who performed the action
     * @param x x coordinate in the ship matrix
     * @param y y coordinate in the ship matrix
     * @param component the component to be put in the matrix
     * @return true if the component can be placed in those coordinates
     */
    public boolean checkPutableComponent(Player p, int x, int y, Component component){
        String type = component.getType();
        Ship ship = p.getShip();

        // If the component to be put is a Cannon
        if((type.equals("Single Engine") || type.equals("Double Engine")) && component.getBack().equals(ConnectionType.FUNCTION))
            return false;
        // If the component to be put is a Cannon
        if(type.equals("Single Cannon") || type.equals("Double Cannon")){
            ConnectionType front = component.getFront();
            ConnectionType right = component.getRight();
            ConnectionType back = component.getBack();
            ConnectionType left = component.getLeft();
            if(front == ConnectionType.FUNCTION){
                Component frontComponent = ship.getComponent(x, y-1);
                return (frontComponent.getType().equals("Not Placeble") || frontComponent.getType().equals("Empty"));
            }
            if(right == ConnectionType.FUNCTION){
                Component frontComponent = ship.getComponent(x+1, y);
                return (frontComponent.getType().equals("Not Placeble") || frontComponent.getType().equals("Empty"));
            }
            if(back == ConnectionType.FUNCTION){
                Component frontComponent = ship.getComponent(x, y+1);
                return (frontComponent.getType().equals("Not Placeble") || frontComponent.getType().equals("Empty"));
            }
            if(left == ConnectionType.FUNCTION){
                Component frontComponent = ship.getComponent(x-1, y);
                return (frontComponent.getType().equals("Not Placeble") || frontComponent.getType().equals("Empty"));
            }
        }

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

    // @ returns true if the player ho performed the action is respecting his turn of choice

    public boolean allowedToChoose(Player player, int allowedIndex){
        Player allowedPlayer = game.getRanking().get(allowedIndex).getKey();
        return(player.equals(allowedPlayer));
    }

    public boolean checkAddCargo(Player p, Color color, CargoHold cargoHold) {
        if (color == Color.RED && !cargoHold.getSpecial()) {
            return false;
        }
        if (cargoHold.getCargo().size() == cargoHold.getSize()) {
            return false;
        }
        return true;
    }

    // NON PENSO SERVA - michele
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

}