package org.example.Ship;

import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import org.example.Player;
import java.awt.*;
import java.util.*;
import java.util.List;

public abstract class Ship {
    private int numLostComponent;
    private int numBatteries;
    private int numAstronaut;
    private int bookableComponent;
    private List<Integer> bookedComponents;
    protected Component shipMatrix[][];

    public Ship() {
        this.numLostComponent = 0;
        this.numBatteries = 0;
        this.numAstronaut = 0;
        this.bookableComponent = 2;
        bookedComponents = new ArrayList<>();
        this.shipMatrix = new Component[11][12];
    }

    // Ship initialization:
    public void setNotPlaceableInRange(int startX, int endX, int startY, int endY) {
        for (int i = startX; i <= endX; i++)
            for (int j = startY; j <= endY; j++)
                shipMatrix[i][j] = new NotPlaceble("Not Placeble");
    }
    public void setNotPlaceableInRow(int row, int[] columns) {
        for (int col : columns)
            shipMatrix[row][col] = new NotPlaceble("Not Placeble");

    }
    public void setEmptyInRange(int startX, int endX, int startY, int endY){
        for(int i = startX; i <= endX; i++)
            for(int j = startY; j <= endY; j++)
                shipMatrix[i][j] = new Empty("Empty");
    }
    public void setEmptyInRow(int row, int[] columns) {
        for (int col : columns)
            shipMatrix[row][col] = new Empty("Empty");
    }

    // Ship making:
    public void putComponent(int row, int col, Component component){shipMatrix[row][col] = component;}
    public void bookComponent(int id){
        bookedComponents.add(id);
        bookableComponent--;
    }

    // Getters:
    public int getBookableComponent(){return this.bookableComponent;}
    public int getNumAstronaut(){return this.numAstronaut;}
    public int getNumLostComponent(){return this.numLostComponent;}
    public int getNumBatteries(){return this.numBatteries;}
    public Component[][] getShipMatrix(){return this.shipMatrix;}
    public Component getComponent(int row, int col) {return this.shipMatrix[row][col];}

    //Setters:
    public void setNumAstronaut(int numAstronaut){
        this.numAstronaut = numAstronaut;
    }

    // Other utilities:
    public List<Point> findComponentByType(Component targetType) {
        List<Point> targetComponent = new ArrayList<>();
        String type = targetType.getType();
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 7; j++) {
                if (shipMatrix[i][j].getType() == type)
                    targetComponent.add(new Point(i, j));
            }
        }
        return targetComponent;
    }

    /**
     * Removes the component in position (x, y) and increases numLostComponent
     * @param x the x coordinate
     * @param y the x coordinate
     */
    public void loseComponent(int x, int y) {
        numLostComponent++;
        shipMatrix[x][y] = new Empty("Empty");
        chainLoss(x, y);
    }

    /**
     * Manages the chain loss caused by the removals of one component from the ship
     * @param x
     * @param y
     */
    public void chainLoss(int x, int y){


    }

}

