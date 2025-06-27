package org.example.Ship;

import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.Empty;
import org.example.Components.NotPlaceble;
import org.example.Components.SingleCannon;
import org.example.Components.SingleEngine;
import org.example.Components.VitalSupport;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import static org.example.EnumerationType.ConnectionType.FUNCTION;
import static org.example.EnumerationType.ConnectionType.SMOOTH;
import org.example.EnumerationType.Direction;

/**
 * Abstract base class representing a ship in the Galaxy Trucker game.
 *
 * This class manages the ship's component matrix, handles component placement and removal,
 * tracks lost components, manages booked components, and provides various utility methods
 * for ship operations. It uses the Observer pattern to notify listeners of ship changes.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public abstract class Ship{
    /** Property change support for observer pattern notifications */
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    /** Maps component types to lists of component-position pairs for efficient lookup */
    private final Map<Class<? extends Component>, List<MutablePair<Component, Point>>> componentTypeLists;
    /** List of components that have been lost/destroyed during the game */
    private final List<Component> lostComponents;
    /** Number of components that can still be booked */
    private int bookableComponent;
    /** Component currently being held by the player */
    private Component tookComponent;
    /** List of components that have been booked for later use */
    private final List<Component> bookedComponents;
    /** 12x12 matrix representing the ship's component layout */
    protected Component[][] shipMatrix;
    /** Adjacency list for tracking component connections */
    private final Map<Point, List<Point>> adjacencyList;

    /**
     * Constructs a new Ship with default initialization.
     * Sets up empty component lists, initializes the ship matrix, and sets bookable components to 2.
     */
    public Ship() {
        this.lostComponents = new ArrayList<>();
        this.bookableComponent = 2;
        this.shipMatrix = new Component[12][12];
        this.componentTypeLists = new HashMap<>();
        this.adjacencyList = new HashMap<>();

        bookedComponents = new ArrayList<>(Collections.nCopies(2, null));

    }

    /**
     * Adds a property change listener to receive notifications when the ship changes.
     *
     * @param pcl the property change listener to add
     */
    public void addPropertyChangeListener(PropertyChangeListener pcl) {
        support.addPropertyChangeListener(pcl);
    }

    // Ship initialization:
    /**
     * Sets a rectangular area of the ship matrix as not placeable.
     *
     * @param startX the starting x-coordinate (inclusive)
     * @param endX the ending x-coordinate (inclusive)
     * @param startY the starting y-coordinate (inclusive)
     * @param endY the ending y-coordinate (inclusive)
     */
    public void setNotPlaceableInRange(int startX, int endX, int startY, int endY) {
        for (int i = startX; i <= endX; i++)
            for (int j = startY; j <= endY; j++)
                shipMatrix[i][j] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);
        support.firePropertyChange("shipChanged", null, this);
    }

    /**
     * Sets specific columns in a row as not placeable.
     *
     * @param row the row number
     * @param columns array of column indices to set as not placeable
     */
    public void setNotPlaceableInRow(int row, int[] columns) {
        for (int col : columns)
            shipMatrix[row][col] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);
        support.firePropertyChange("shipChanged", null, this);
    }

    /**
     * Sets a rectangular area of the ship matrix as empty (placeable).
     *
     * @param startX the starting x-coordinate (inclusive)
     * @param endX the ending x-coordinate (inclusive)
     * @param startY the starting y-coordinate (inclusive)
     * @param endY the ending y-coordinate (inclusive)
     */
    public void setEmptyInRange(int startX, int endX, int startY, int endY){
        for(int i = startX; i <= endX; i++)
            for(int j = startY; j <= endY; j++)
                shipMatrix[i][j] = new Empty(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-2);
        support.firePropertyChange("shipChanged", null, this);
    }

    /**
     * Sets specific columns in a row as empty (placeable).
     *
     * @param row the row number
     * @param columns array of column indices to set as empty
     */
    public void setEmptyInRow(int row, int[] columns) {
        for (int col : columns)
            shipMatrix[row][col] = new Empty(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-2);
        support.firePropertyChange("shipChanged", null, this);
    }

    // Ship making:
    /**
     * Returns the number of components that can still be booked.
     *
     * @return the number of bookable components remaining
     */
    public int getBookableComponent(){return bookableComponent;}

    /**
     * Books a component for later use.
     *
     * @param component the component to book
     */
    public void bookComponent(Component component){
        if (bookedComponents.getFirst() == null) {
            bookedComponents.set(0, component);
        } else {
            bookedComponents.set(1, component);
        }
        bookableComponent--;
        support.firePropertyChange("shipChanged", null, this);
    }

    /**
     * Returns the list of booked components.
     *
     * @return the list of booked components
     */
    public List<Component> getBookedComponents(){return bookedComponents;}

    /**
     * Returns a specific booked component by index.
     *
     * @param i the index of the booked component
     * @return the booked component at the specified index
     */
    public Component getBookedComponent(int i){
        return bookedComponents.get(i);
    }

    /**
     * Uses a booked component, making it available for booking again.
     *
     * @param component the component to use
     */
    public void useBookedComponent(Component component){
        bookableComponent++;
        if (bookedComponents.getFirst() == component) {
            bookedComponents.set(0, null);
        } else {
            bookedComponents.set(1, null);
        }
        support.firePropertyChange("shipChanged", null, this);
    }

    /**
     * Takes a component to be held by the player.
     *
     * @param component the component to take
     */
    public void takeComponent(Component component){
        tookComponent = component;
        support.firePropertyChange("shipChanged", null, this);
    }

    /**
     * Leaves the currently held component and returns it.
     *
     * @return the component that was being held
     */
    public Component leaveComponent(){
        Component temp = tookComponent;
        tookComponent = null;
        support.firePropertyChange("shipChanged", null, this);
        return temp;
    }
    
    /**
     * Returns the component currently being held.
     *
     * @return the component being held, or null if none
     */
    public Component getTookComponent(){
        return tookComponent;
    }

    // Getters:

    /**
     * Returns the ship's component matrix.
     *
     * @return the 12x12 component matrix
     */
    public Component[][] getShipMatrix() {
        return this.shipMatrix;
    }

    /**
     * Calculates and returns the total number of astronauts on the ship.
     *
     * @return the total number of astronauts
     */
    public int getNumAstronaut(){
        List<MutablePair<Component, Point>> listCabins = this.getComponentType(Cabine.class);
        int numAstro = 0;
        for (MutablePair<Component, Point> cabin : listCabins) {
            Cabine cabine = (Cabine) cabin.getKey();
            numAstro += cabine.getNumAstronauts();
        }
        return numAstro;
    }

    /**
     * Returns the component at the specified coordinates.
     *
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @return the component at the specified position
     */
    public Component getComponent(int x, int y) {
        return this.shipMatrix[x][y];
    }

    /**
     * Returns the list of lost components.
     *
     * @return the list of components that have been lost
     */
    public List<Component> getLostComponents() {
        return this.lostComponents;
    }

    /**
     * Returns a list of components of the specified type with their positions.
     *
     * @param type the class of components to retrieve
     * @return a list of component-position pairs
     */
    public List<MutablePair<Component, Point>> getComponentType(Class<? extends Component> type) {
        return componentTypeLists.getOrDefault(type, Collections.emptyList());
    }

    /**
     * Adds a component to the lost components list.
     *
     * @param component the component to add to lost components
     */
    public void addLostComponent(Component component) {
        this.lostComponents.add(component);
    }

    // Setters:

    /**
     * Checks if a component of the specified type exists at the given point.
     *
     * @param type the component type to check for
     * @param point the point to check
     * @return true if a component of the specified type exists at the point
     */
    public boolean isCorrectComponent(Class<? extends Component> type, Point point) {
        List<MutablePair<Component, Point>> componentPairs = getComponentType(type);
        for (MutablePair<Component, Point> pair : componentPairs)
            if (pair.getValue().equals(point))
                return true;
        return false;
    }

    /**
     * Removes a component from the ship and handles related effects.
     * If the removed component is a VitalSupport, it may affect adjacent cabins.
     *
     * @param x the x-coordinate of the component to remove
     * @param y the y-coordinate of the component to remove
     * @return a list of component groups that may be affected
     */
    public List<List<Point>> loseComponent(int x, int y) {

        List<MutablePair<Component, Point>> vitalSupports = getComponentType(VitalSupport.class);
        List<MutablePair<Component, Point>> cabins = getComponentType(Cabine.class);

        for (MutablePair<Component, Point> pair : vitalSupports) {
            if (pair.getKey().equals(shipMatrix[x][y])) {
                for (MutablePair<Component, Point> pair2 : cabins) {
                    if (x != 11 && pair2.getKey().equals(shipMatrix[x+1][y])) {
                        Cabine cabin = (Cabine) shipMatrix[x+1][y];
                        cabin.removeAlien();
                    }
                    if (x != 0 && pair2.getKey().equals(shipMatrix[x][y-1])) {
                        Cabine cabin = (Cabine) shipMatrix[x][y-1];
                        cabin.removeAlien();
                    }
                    if (y != 11 && pair2.getKey().equals(shipMatrix[x][y+1])) {
                        Cabine cabin = (Cabine) shipMatrix[x][y+1];
                        cabin.removeAlien();
                    }
                    if (y != 0 && pair2.getKey().equals(shipMatrix[x][y-1])) {
                        Cabine cabin = (Cabine) shipMatrix[x][y-1];
                        cabin.removeAlien();
                    }
                }
            }
        }

        lostComponents.add(shipMatrix[x][y]);
        componentTypeLists.remove(shipMatrix[x][y].getClass());
        shipMatrix[x][y] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -2);


        Point removedPoint = new Point(x, y);
        adjacencyList.remove(removedPoint);

        for (List<Point> adjacentPoints : adjacencyList.values()) {
            adjacentPoints.remove(removedPoint);
        }

        List<Point> reachableFromCabins = findAllComponentsReachableFromCabins();

        removeUnreachableComponents(reachableFromCabins);

        List<List<Point>> separatedGroups = findSeparatedGroups();

        List<List<Point>> result = filterLostParts(separatedGroups);
        support.firePropertyChange("shipChanged", null, this);
        return result;
    }

    /**
     * Finds all components reachable from all cabins using breadth-first search.
     *
     * @return a list of all points that are reachable from any cabin
     */
    private List<Point> findAllComponentsReachableFromCabins() {
        List<MutablePair<Component, Point>> cabins = getComponentType(Cabine.class);
        List<Point> allReachable = new ArrayList<>();

        for (MutablePair<Component, Point> cabinPair : cabins) {
            Point cabinPoint = cabinPair.getValue();

            if (isComponent(cabinPoint.x, cabinPoint.y)) {
                List<Point> reachableFromThisCabin = chainLoss(cabinPoint);

                for (Point point : reachableFromThisCabin) {
                    if (!allReachable.contains(point)) {
                        allReachable.add(point);
                    }
                }
            }
        }

        return allReachable;
    }

    /**
     * Removes all components that are not reachable from any cabin.
     *
     * @param reachablePoints the list of points that are reachable from cabins
     */
    private void removeUnreachableComponents(List<Point> reachablePoints) {
        for (int i = 0; i < shipMatrix.length; i++) {
            for (int j = 0; j < shipMatrix[i].length; j++) {
                Point currentPoint = new Point(i, j);

                if (isComponent(i, j) && !reachablePoints.contains(currentPoint)) {
                    Component component = shipMatrix[i][j];

                    if (component != null && component.getId() != -1 && component.getId() != -2) {
                        List<MutablePair<Component, Point>> componentList = componentTypeLists.get(component.getClass());
                        if (componentList != null) {
                            componentList.removeIf(pair ->
                                    pair.getKey().equals(component) && pair.getValue().equals(currentPoint));

                            if (componentList.isEmpty()) {
                                componentTypeLists.remove(component.getClass());
                            }
                        }
                    }

                    lostComponents.add(component);
                    shipMatrix[i][j] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -2);

                    adjacencyList.remove(currentPoint);

                    for (List<Point> adjacentPoints : adjacencyList.values()) {
                        adjacentPoints.remove(currentPoint);
                    }
                }
            }
        }
    }

    /**
     * Finds groups of separated components that are not connected to each other.
     *
     * @return a list of component groups, where each group is a list of points
     */
    private List<List<Point>> findSeparatedGroups() {
        List<List<Point>> groups = new ArrayList<>();
        List<Point> processed = new ArrayList<>();

        for (int i = 0; i < shipMatrix.length; i++) {
            for (int j = 0; j < shipMatrix[i].length; j++) {
                Point currentPoint = new Point(i, j);
                if (isComponent(i, j) && !processed.contains(currentPoint) ) {
                    List<Point> group = chainLoss(currentPoint);
                    groups.add(group);
                    processed.addAll(group);
                }
            }
        }

        return groups;
    }

    /**
     * Checks if a point is already part of any group.
     *
     * @param groups the list of component groups
     * @param point the point to check
     * @return true if the point is in any group
     */
    private boolean isInGroup(List<List<Point>> groups, Point point) {
        for(List<Point> g : groups){
            if(g.contains(point)){
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if the specified coordinates contain a valid component.
     *
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @return true if the coordinates contain a valid component
     */
    private boolean isComponent(int x, int y) {
        Component component = shipMatrix[x][y];
        if (component == null) {
            return false;
        }
        int id = component.getId();
        return id != -1 && id != -2;
    }

    /**
     * Filters the lost parts to determine which groups should be removed.
     * Groups without cabins with astronauts are automatically lost.
     *
     * @param parts the list of component groups to filter
     * @return the filtered list of groups that should be lost, or null if only one group exists
     */
    public List<List<Point>> filterLostParts(List<List<Point>> parts) {

        List<List<Point>> survivingParts = new ArrayList<>();

        if (parts.size() == 1) { // un solo gruppo
            return null;
        }

        List<MutablePair<Component, Point>> allCabins = getComponentType(Cabine.class);

        for (int partIndex = 0; partIndex < parts.size(); partIndex++) {
            List<Point> part = parts.get(partIndex);
            boolean hasCabinWithAstronauts = false;

            for (MutablePair<Component, Point> pair : allCabins) {
                Point cabinPoint = pair.getValue();
                if (part.contains(cabinPoint)) {
                    Cabine cab = (Cabine) pair.getKey();
                    if (cab.getNumAstronauts() > 0) {
                        hasCabinWithAstronauts = true;
                        break;
                    }
                }
            }

            if (hasCabinWithAstronauts) {
                survivingParts.add(part);
            } else {
                for (Point p : part) {
                    Component componentAtPoint = shipMatrix[p.x][p.y];
                    if (componentAtPoint != null) {
                        lostComponents.add(componentAtPoint);
                    }
                    shipMatrix[p.x][p.y] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -2);
                }
            }
        }
        
        return survivingParts;
    }

    /**
     * Places a component at the specified coordinates and updates the component type lists.
     *
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param component the component to place
     */
    public void putComponent(int x, int y, Component component){
        shipMatrix[x][y] = component;
        MutablePair<Component, Point> addedComponent = new MutablePair<>(component, new Point(x, y));
        componentTypeLists.computeIfAbsent(component.getClass(), _ -> new ArrayList<>()).add(addedComponent);
        addAdjacency(new Point(x, y));
        support.firePropertyChange("shipChanged", null, this);
    }

    /**
     * Adds adjacency information for a component at the specified point.
     * Checks compatibility with adjacent components in all four directions.
     *
     * @param p the point where the component is located
     */
    public void addAdjacency(Point p){
        Component component = getComponent(p.x, p.y);

        Component topComponent = (p.x-1 >= 0) ? getComponent(p.x-1, p.y) : null;
        Component leftComponent = (p.y-1 >= 0) ? getComponent(p.x, p.y-1) : null;
        Component bottomComponent = (p.x+1 < shipMatrix.length) ? getComponent(p.x+1, p.y) : null;
        Component rightComponent = (p.y+1 < shipMatrix[0].length) ? getComponent(p.x, p.y+1) : null;

        adjacencyList.computeIfAbsent(p, _ -> new ArrayList<>());

        if(topComponent != null && topComponent.getId() != -2  && topComponent.getId() != -1 && component.getFront().checkCompatibility(topComponent.getBack()))
            adjacencyList.get(p).add(new Point(p.x-1, p.y));

        if(bottomComponent != null && bottomComponent.getId() != -2 && bottomComponent.getId() != -1 && component.getBack().checkCompatibility(bottomComponent.getFront()))
            adjacencyList.get(p).add(new Point(p.x+1, p.y));

        if(leftComponent != null && leftComponent.getId() != -2 && leftComponent.getId() != -1 && component.getLeft().checkCompatibility(leftComponent.getRight()))
            adjacencyList.get(p).add(new Point(p.x, p.y-1));

        if(rightComponent != null && rightComponent.getId() != -2 && rightComponent.getId() != -1 && component.getRight().checkCompatibility(rightComponent.getLeft()))
            adjacencyList.get(p).add(new Point(p.x, p.y+1));
    }

    /**
     * Performs a breadth-first search to find all components reachable from a central cabin.
     *
     * @param centralCabin the starting point for the search
     * @return a list of all points reachable from the central cabin
     */
    public List<Point> chainLoss(Point centralCabin) {
        List<Point> visited = new ArrayList<>();
        Queue<Point> queue = new ArrayDeque<>();

        queue.add(centralCabin);

        while (!queue.isEmpty()) {
            Point current = queue.remove();

            if (!visited.contains(current)) {
                visited.add(current);

                List<Point> adjacentPoints = adjacencyList.get(current);
                if (adjacentPoints != null) {
                    for (Point adjacent : adjacentPoints) {
                        if (!visited.contains(adjacent)) {
                            queue.add(adjacent);
                        }
                    }
                }
            }
        }

        return visited;
    }

    /**
     * Calculates the total strength of all single cannons on the ship.
     * Cannons with FUNCTION front connection provide 1.0 strength, others provide 0.5.
     *
     * @return the total cannon strength
     */
    public double getSingleCannonStrength() {
        double result = 0.0;
        List<MutablePair<Component, Point>> listCannons = getComponentType(SingleCannon.class);
        for(MutablePair<Component, Point> pair : listCannons){
            if (pair.getKey().getFront().equals(FUNCTION)) {
                result += 1.0;
            } else {
                result += 0.5;
            }
        }

        return result;
    }

    /**
     * Calculates the total strength of all single engines on the ship.
     * Each single engine provides 1 strength point.
     *
     * @return the total engine strength
     */
    public int getSingleEngineStrength(){
        int result = 0;
        List<MutablePair<Component, Point>> listEngines = getComponentType(SingleEngine.class);
        result += listEngines.size();
        return result;
    }

    /**
     * Counts the total availability of all battery components on the ship.
     *
     * @return the total battery availability
     */
    public int getNumBatteries() {
        int result = 0;
        List<MutablePair<Component, Point>> listBatteriesComponent = getComponentType(BatteryComponent.class);
        for(MutablePair<Component, Point> pair : listBatteriesComponent){
            BatteryComponent batteryComponent = (BatteryComponent) pair.getKey();
            result += batteryComponent.getAvailability();
        }
        return result;
    }

    /**
     * Determines which cargo to remove based on the specified number.
     * Prioritizes cargo by color according to game rules (red, yellow, green, blue).
     *
     * @param num the number of cargo pieces to remove
     * @return a list of cargo colors to remove
     */
    public List<Color> getCargoToRemove(int num) {
        HashMap<Color, Integer> cargo = getCargoHashMap();
        List<Color> result = new ArrayList<>();

        List<Color> colorsByValue = Arrays.asList(Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE);

        for (Color color : colorsByValue) {
            if (cargo.containsKey(color)) {
                int count = cargo.get(color);
                for (int i = 0; i < count && result.size() < num; i++) {
                    result.add(color);
                }
                if (result.size() >= num) {
                    break;
                }
            }
        }
        return result;
    }

    /**
     * Creates a hash map of cargo colors and their counts.
     *
     * @return a map of cargo colors to their quantities
     */
    private HashMap<Color, Integer> getCargoHashMap() {
        HashMap<Color, Integer> cargo = new HashMap<>();
        List<MutablePair<Component, Point>> cargoHold = getComponentType(CargoHold.class);
        for (MutablePair<Component, Point> pair : cargoHold) {
            CargoHold c = (CargoHold) pair.getKey();
            for (Color color : c.getCargo()) {
                cargo.put(color, cargo.getOrDefault(color, 0) + 1);
            }
        }
        return cargo;
    }

    /**
     * Finds a vulnerable component based on dice roll and direction.
     * Used for external attacks like meteor swarms.
     *
     * @param dices the number of dice rolled
     * @param direction the direction of the attack
     * @return the point of the vulnerable component, or null if none found
     */
    public Point getVulnerableComponent(int dices, Direction direction) {

        switch (direction) {
            case FRONT:
                for (int row = 0; row < shipMatrix.length; row++) {
                    if (dices >= 0 && dices < shipMatrix[row].length) {
                        Point currentPoint = new Point(row, dices);
                        if (shipMatrix[row][dices] != null && shipMatrix[row][dices].getId() != -2 && shipMatrix[row][dices].getId() != -1) {
                            return currentPoint;
                        }
                    }
                }
                break;

            case BACK:
                for (int row = shipMatrix.length - 1; row >= 0; row--) {
                    if (dices >= 0 && dices < shipMatrix[row].length) {
                        Point currentPoint = new Point(row, dices);
                        System.out.println (currentPoint.x + " " + currentPoint.y);
                        if (shipMatrix[row][dices] != null && shipMatrix[row][dices].getId() != -2 && shipMatrix[row][dices].getId() != -1) {
                            return currentPoint;
                        }
                    }
                }
                break;

            case LEFT:
                if (dices >= 0 && dices < shipMatrix.length) {
                    for (int col = 0; col < shipMatrix[dices].length; col++) {
                        Point currentPoint = new Point(dices, col);
                        if (shipMatrix[dices][col] != null && shipMatrix[dices][col].getId() != -2 && shipMatrix[dices][col].getId() != -1) {
                            return currentPoint;
                        }
                    }
                }
                break;

            case RIGHT:
                if (dices >= 0 && dices < shipMatrix.length) {
                    for (int col = shipMatrix[dices].length - 1; col >= 0; col--) {
                        Point currentPoint = new Point(dices, col);
                        if (shipMatrix[dices][col] != null && shipMatrix[dices][col].getId() != -2 && shipMatrix[dices][col].getId() != -1) {
                            return currentPoint;
                        }
                    }
                }
                break;
        }
        return null;
    }

    /**
     * Checks if there is a cabin at the specified coordinates.
     *
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @return true if there is a cabin at the specified coordinates
     */
    public boolean isCabine(int x, int y){
        List<MutablePair<Component, Point>> cabines = this.getComponentType(Cabine.class);
        for(MutablePair<Component, Point> p : cabines)
            if(p.getValue().x == x && p.getValue().y == y)
                return true;
        return false;
    }

    /**
     * Counts the number of exposed connectors on the ship.
     * A connector is exposed if it has a non-smooth, non-function connection type
     * and is adjacent to an empty or not placeable space.
     *
     * @return the number of exposed connectors
     */
    public int getExposedConnectors() {
        int numExposed = 0;
        for (int i = 0; i < 11; i++) {
            for (int j = 0; j < 11; j++) {
                Component currentComponent = shipMatrix[i][j];
                if (currentComponent == null || currentComponent.getId() == -1 || currentComponent.getId() == -2) {
                    continue;
                }
                
                if(currentComponent.getRight() != ConnectionType.SMOOTH && currentComponent.getRight() != FUNCTION && (shipMatrix[i][j + 1].getId() == -2 || shipMatrix[i][j + 1].getId() == -1)) {
                    numExposed++;
                }

                if(currentComponent.getLeft() != ConnectionType.SMOOTH && currentComponent.getLeft() != FUNCTION && (shipMatrix[i][j - 1].getId() == -2 || shipMatrix[i][j - 1].getId() == -1)) {
                    numExposed++;
                }

                if(currentComponent.getBack() != ConnectionType.SMOOTH  && currentComponent.getBack() != FUNCTION && currentComponent.getRight() != FUNCTION&& (shipMatrix[i + 1][j].getId() == -2 || shipMatrix[i + 1][j].getId() == -1)) {
                    numExposed++;
                }

                if(currentComponent.getFront() != ConnectionType.SMOOTH  && currentComponent.getFront() != FUNCTION&& (shipMatrix[i - 1][j].getId() == -2 || shipMatrix[i - 1][j].getId() == -1)) {
                    numExposed++;
                }
            }
        }
        return numExposed;
    }

    /**
     * Returns all cargo colors from all cargo holds on the ship.
     *
     * @return a list of all cargo colors
     */
    public List<Color> getCargo() {
        List<Color> cargos = new ArrayList<>();
        List<MutablePair<Component, Point>> listCargo = getComponentType(CargoHold.class);
        for(MutablePair<Component, Point> pair : listCargo){
            CargoHold cargoHold = (CargoHold) pair.getKey();
            cargos.addAll(cargoHold.getCargo());
        }
        return cargos;
    }

    /**
     * Counts the total number of brown aliens on the ship.
     * Each brown alien provides 2 points.
     *
     * @return the total brown alien points
     */
    public int getBrownAlien() {
        int brownAlien = 0;
        List<MutablePair<Component, Point>> vs = getComponentType(Cabine.class);
        for(MutablePair<Component, Point> p : vs){
            Cabine c = (Cabine) p.getKey();
            if(c.hasBrownAlien()){
                brownAlien += 2;
            }
        }
        return brownAlien;
    }

    /**
     * Counts the total number of purple aliens on the ship.
     * Each purple alien provides 2 points.
     *
     * @return the total purple alien points
     */
    public int getPurpleAlien() {
        int purpleAlien = 0;
        List<MutablePair<Component, Point>> vs = getComponentType(Cabine.class);
        for(MutablePair<Component, Point> p : vs){
            Cabine c = (Cabine) p.getKey();
            if(c.hasPurpleAlien()){
                purpleAlien += 2;
            }
        }
        return purpleAlien;
    }

    /**
     * Forces the placement of a component at the specified coordinates without validation.
     *
     * @param row the row coordinate
     * @param col the column coordinate
     * @param component the component to place
     */
    public void forceSetComponent(int row, int col, Component component) {
        if (row >= 0 && row < shipMatrix.length && col >= 0 && col < shipMatrix[0].length) {
            this.shipMatrix[row][col] = component;
            support.firePropertyChange("shipChanged", null, this);
        }
    }

    /**
     * Removes all components except those in the specified points list.
     * Components not in the list are added to lost components.
     *
     * @param points the list of points to preserve
     */
    public void choosePart(List<Point> points) {
        List<Component> components = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 11; j++) {
                if (shipMatrix[i][j] != null && shipMatrix[i][j].getId() != -1 &&!points.contains(new Point(i, j))) {
                    components.add(shipMatrix[i][j]);
                    shipMatrix[i][j] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -2);
                     componentTypeLists.remove(shipMatrix[i][j].getClass());
                }
            }
        }

        lostComponents.addAll(components);
        support.firePropertyChange("shipChanged", null, this);
    }

    /**
     * Removes a component from the specified coordinates and updates all related data structures.
     *
     * @param x the x-coordinate
     * @param y the y-coordinate
     */
    public void removeComponent(int x, int y) {
        Component component = shipMatrix[x][y];

        if (component != null && component.getId() != -1 && component.getId() != -2) {
            Point componentPosition = new Point(x, y);
            List<MutablePair<Component, Point>> componentList = componentTypeLists.get(component.getClass());
            if (componentList != null) {
                componentList.removeIf(pair ->
                        pair.getKey().equals(component) && pair.getValue().equals(componentPosition));

                if (componentList.isEmpty()) {
                    componentTypeLists.remove(component.getClass());
                }
            }

            adjacencyList.remove(componentPosition);

            for (List<Point> adjacentPoints : adjacencyList.values()) {
                adjacentPoints.remove(componentPosition);
            }
        }

        shipMatrix[x][y] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -2);

        if (component != null) {
            lostComponents.add(component);
        }
        support.firePropertyChange("shipChanged", null, this);
    }

    /**
     * Returns the (x, y) position of the given component in the shipMatrix, or null if not found.
     *
     * @param comp the component to find
     * @return the position of the component, or null if not found
     */
    public Point getComponentPosition(Component comp) {
        for (int i = 0; i < shipMatrix.length; i++) {
            for (int j = 0; j < shipMatrix[i].length; j++) {
                if (shipMatrix[i][j] == comp) {
                    return new Point(i, j);
                }
            }
        }
        return null;
    }
}

