package org.example.Ship;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.Components.Empty;
import org.example.Components.NotPlaceble;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;

import static org.example.EnumerationType.ConnectionType.FUNCTION;
import static org.example.EnumerationType.ConnectionType.SMOOTH;

public abstract class Ship {
    private Map<Class<? extends Component>, List<MutablePair<Component, Point>>>componentTypeLists;
    private Map<Integer, Integer> vulnerableFront;
    private Map<Integer, Integer> vulnerableRight;
    private Map<Integer, Integer> vulnerableBack;
    private Map<Integer, Integer> vulnerableLeft;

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
        this.componentTypeLists = new HashMap<>();
    }

    // Ship initialization:
    public void setNotPlaceableInRange(int startX, int endX, int startY, int endY) {
        for (int i = startX; i <= endX; i++)
            for (int j = startY; j <= endY; j++)
                shipMatrix[i][j] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);
    }
    public void setNotPlaceableInRow(int row, int[] columns) {
        for (int col : columns)
            shipMatrix[row][col] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);

    }
    public void setEmptyInRange(int startX, int endX, int startY, int endY){
        for(int i = startX; i <= endX; i++)
            for(int j = startY; j <= endY; j++)
                shipMatrix[i][j] = new Empty(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-2);
    }
    public void setEmptyInRow(int row, int[] columns) {
        for (int col : columns)
            shipMatrix[row][col] = new Empty(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-2);
    }

    // Ship making:
    public void putComponent(int row, int col, Component component){
        this.shipMatrix[row][col] = component;
        MutablePair<Component, Point> addedComponent = new MutablePair<>(component, new Point(row, col));
        componentTypeLists.computeIfAbsent(component.getClass(), k -> new ArrayList<>()).add(addedComponent);
    }

    public void bookComponent(int id){
        bookedComponents.add(id);
        bookableComponent--;
    }

    // Getters:
    public int getNumAstronaut(){return this.numAstronaut;}
    public int getNumBatteries(){
        return this.numBatteries;
    }
    public Component getComponent(Point p) {return this.shipMatrix[p.x][p.y];}
    public Component getComponent(int x, int y) {return this.shipMatrix[x][y];}

    public List<MutablePair<Component, Point>> getComponentType(Class<? extends Component> type) {
        return componentTypeLists.getOrDefault(type, Collections.emptyList());
    }
    public Component[][] getShipMatrix() {return this.shipMatrix;}

    //Setters:
    public void setNumAstronaut(int numAstronaut){
        this.numAstronaut = numAstronaut;
    }

    /**
     * Removes the component in position (x, y) and increases numLostComponent
     * @param x the x coordinate
     * @param y the x coordinate
     */
    public void loseComponent(int x, int y) {
        numLostComponent++;
        shipMatrix[x][y] = new Empty(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-2);
        chainLoss(x, y);
    }

    /**
     * Manages the chain loss caused by the removals of one component from the ship
     * @param x
     * @param y
     */
    public void chainLoss(int x, int y){
    }

    public double getCannonStrength() {
        double result = 0;
        List<MutablePair<Component, Point>> listCannons = getComponentType(SingleCannon.class);
        for(MutablePair<Component, Point> pair : listCannons){
            if (pair.getKey().getFront().equals(FUNCTION)) {
                result++;
            } else {
                result += 0.5;
            }
        }
        List<MutablePair<Component, Point>> listCabins = getComponentType(Cabine.class);
        for(MutablePair<Component, Point> pair : listCabins){
            Cabine cabin = (Cabine) pair.getKey();
            if (cabin.hasPurpleAlien()) {
                result += 2;
            }
        }
        return result;
    }

    public double getEngineStrength() {
        double result = 0;
        List<MutablePair<Component, Point>> listEngines = getComponentType(SingleEngine.class);
        result += listEngines.size();
        List<MutablePair<Component, Point>> listCabins = getComponentType(Cabine.class);
        for(MutablePair<Component, Point> pair : listCabins){
            Cabine cabin = (Cabine) pair.getKey();
            if (cabin.hasBrownAlien()) {
                result += 2;
            }
        }
        return result;
    }

    public List<Color> getCargoToRemove(int num) {
        List<Color> result = new ArrayList<>();
        result.add(Color.RED);
        return result;
    }

}

