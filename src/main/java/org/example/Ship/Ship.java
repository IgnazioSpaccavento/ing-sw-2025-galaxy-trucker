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
import static org.example.EnumerationType.ConnectionType.DOUBLE;
import static org.example.EnumerationType.ConnectionType.FUNCTION;
import static org.example.EnumerationType.ConnectionType.SINGLE;
import static org.example.EnumerationType.ConnectionType.SMOOTH;
import static org.example.EnumerationType.ConnectionType.UNIVERSAL;
import org.example.EnumerationType.Direction;

public abstract class Ship{
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final Map<Class<? extends Component>, List<MutablePair<Component, Point>>> componentTypeLists;
    private final List<Component> lostComponents;
    private int bookableComponent;
    private Component tookComponent;
    private final List<Component> bookedComponents;
    protected Component[][] shipMatrix;
    private final Map<Point, List<Point>> adjacencyList;

    public Ship() {
        this.lostComponents = new ArrayList<>();
        this.bookableComponent = 2;
        this.shipMatrix = new Component[12][12];
        this.componentTypeLists = new HashMap<>();
        this.adjacencyList = new HashMap<>();

        bookedComponents = new ArrayList<>(Collections.nCopies(2, null));

    }

    public void addPropertyChangeListener(PropertyChangeListener pcl) {
        support.addPropertyChangeListener(pcl);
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
    public int getBookableComponent(){return bookableComponent;}

    public void bookComponent(Component component){
        if (bookedComponents.getFirst() == null) {
            bookedComponents.set(0, component);
        } else {
            bookedComponents.set(1, component);
        }
        bookableComponent--;
    }

    public List<Component> getBookedComponents(){return bookedComponents;}

    public Component getBookedComponent(int i){
        return bookedComponents.get(i);
    }

    public void useBookedComponent(Component component){
        bookableComponent++;
        if (bookedComponents.getFirst() == component) {
            bookedComponents.set(0, null);
        } else {
            bookedComponents.set(1, null);
        }
    }

    public void takeComponent(Component component){
        tookComponent = component;
    }

    public Component leaveComponent(){
        Component temp = tookComponent;
        tookComponent = null;
        return temp;
    }
    public Component getTookComponent(){
        return tookComponent;
    }

    // Getters:

    public Component[][] getShipMatrix() {
        return this.shipMatrix;
    }

    public int getNumAstronaut(){
        List<MutablePair<Component, Point>> listCabins = this.getComponentType(Cabine.class);
        int numAstro = 0;
        for (MutablePair<Component, Point> cabin : listCabins) {
            Cabine cabine = (Cabine) cabin.getKey();
            numAstro += cabine.getNumAstronauts();
        }
        return numAstro;
    }

    public Component getComponent(int x, int y) {
        return this.shipMatrix[x][y];
    }

    public List<Component> getLostComponents() {
        return this.lostComponents;
    }

    public List<MutablePair<Component, Point>> getComponentType(Class<? extends Component> type) {
        return componentTypeLists.getOrDefault(type, Collections.emptyList());
    }

    public void addLostComponent(Component component) {
        this.lostComponents.add(component);
    }

    //Setters:

    public boolean isCorrectComponent(Class<? extends Component> type, Point point) {
        List<MutablePair<Component, Point>> componentPairs = getComponentType(type);
        for (MutablePair<Component, Point> pair : componentPairs)
            if (pair.getValue().equals(point))
                return true;
        return false;
    }

    public List<List<Point>> loseComponent(int x, int y) {

        List<MutablePair<Component, Point>> vitalSupports = getComponentType(VitalSupport.class);
        List<MutablePair<Component, Point>> cabins = getComponentType(Cabine.class);

        // Gestione rimozione alieni dalle cabine adiacenti ai VitalSupport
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

        // Rimuovi il componente danneggiato
        lostComponents.add(shipMatrix[x][y]);
        
        shipMatrix[x][y] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -2);

        // Rimuovi dalla adjacency list
        Point removedPoint = new Point(x, y);
        adjacencyList.remove(removedPoint);
        // Rimuovi questo punto dalle adjacency list di altri componenti
        for (List<Point> adjacentPoints : adjacencyList.values()) {
            adjacentPoints.remove(removedPoint);
        }

        // Trova tutti i componenti raggiungibili da tutte le cabine
        List<Point> reachableFromCabins = findAllComponentsReachableFromCabins();

        // Rimuovi tutti i componenti non raggiungibili da nessuna cabina
        removeUnreachableComponents(reachableFromCabins);

        // Trova i gruppi separati (per compatibilità con il codice esistente)
        List<List<Point>> separatedGroups = findSeparatedGroups();

        List<List<Point>> result = filterLostParts(separatedGroups);
        
        return result;
    }

    /**
     * Trova tutti i componenti raggiungibili partendo da tutte le cabine
     */
    private List<Point> findAllComponentsReachableFromCabins() {
        List<MutablePair<Component, Point>> cabins = getComponentType(Cabine.class);
        List<Point> allReachable = new ArrayList<>();

        for (MutablePair<Component, Point> cabinPair : cabins) {
            Point cabinPoint = cabinPair.getValue();

            // Verifica che la cabina sia ancora presente nella matrice
            if (isComponent(cabinPoint.x, cabinPoint.y)) {
                List<Point> reachableFromThisCabin = chainLoss(cabinPoint);

                // Aggiungi tutti i punti raggiungibili da questa cabina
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
     * Rimuove tutti i componenti non raggiungibili da nessuna cabina
     */
    private void removeUnreachableComponents(List<Point> reachablePoints) {
        for (int i = 0; i < shipMatrix.length; i++) {
            for (int j = 0; j < shipMatrix[i].length; j++) {
                Point currentPoint = new Point(i, j);

                // Se è un componente valido ma non è raggiungibile da nessuna cabina
                if (isComponent(i, j) && !reachablePoints.contains(currentPoint)) {
                    Component component = shipMatrix[i][j];

                    // Rimuovi il componente dalla mappa dei tipi
                    if (component != null && component.getId() != -1 && component.getId() != -2) {
                        List<MutablePair<Component, Point>> componentList = componentTypeLists.get(component.getClass());
                        if (componentList != null) {
                            componentList.removeIf(pair ->
                                    pair.getKey().equals(component) && pair.getValue().equals(currentPoint));

                            // Se la lista diventa vuota, rimuovila dalla mappa
                            if (componentList.isEmpty()) {
                                componentTypeLists.remove(component.getClass());
                            }
                        }
                    }

                    // Aggiungi ai componenti persi e sostituisci con Empty
                    lostComponents.add(component);
                    shipMatrix[i][j] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -2);

                    // Rimuovi dalla adjacency list
                    adjacencyList.remove(currentPoint);

                    // Rimuovi questo punto dalle adjacency list di altri componenti
                    for (List<Point> adjacentPoints : adjacencyList.values()) {
                        adjacentPoints.remove(currentPoint);
                    }
                }
            }
        }
    }

    /**
     * Trova tutti i gruppi di componenti separati dopo la rimozione
     */
    private List<List<Point>> findSeparatedGroups() {
        List<List<Point>> groups = new ArrayList<>();
        List<Point> processed = new ArrayList<>();

        for (int i = 0; i < shipMatrix.length; i++) {
            for (int j = 0; j < shipMatrix[i].length; j++) {
                Point currentPoint = new Point(i, j);

                if (isComponent(i, j) && !processed.contains(currentPoint)) {
                    List<Point> group = chainLoss(currentPoint);
                    groups.add(group);
                    processed.addAll(group);
                }
            }
        }

        return groups;
    }

    private boolean isComponent(int x, int y) {
        Component component = shipMatrix[x][y];
        if (component == null) {
            return false;
        }
        int id = component.getId();
        return id != -1 && id != -2;
    }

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


    public void putComponent(int x, int y, Component component){
        shipMatrix[x][y] = component;
        MutablePair<Component, Point> addedComponent = new MutablePair<>(component, new Point(x, y));
        componentTypeLists.computeIfAbsent(component.getClass(), _ -> new ArrayList<>()).add(addedComponent);
        addAdjacency(new Point(x, y));
    }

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

    public int getSingleEngineStrength(){
        int result = 0;
        List<MutablePair<Component, Point>> listEngines = getComponentType(SingleEngine.class);
        result += listEngines.size();
        return result;
    }

    public int getNumBatteries() {
        int result = 0;
        List<MutablePair<Component, Point>> listBatteriesComponent = getComponentType(BatteryComponent.class);
        for(MutablePair<Component, Point> pair : listBatteriesComponent){
            BatteryComponent batteryComponent = (BatteryComponent) pair.getKey();
            result += batteryComponent.getAvailability();
        }
        return result;
    }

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

    public Point getVulnerableComponent(int dices, Direction direction) {

        List<MutablePair<Component, Point>> notPlaceableList = this.getComponentType(NotPlaceble.class);
        List<MutablePair<Component, Point>> emptyList = this.getComponentType(Empty.class);

        switch (direction) {
            case FRONT:
                for (int row = 0; row < shipMatrix.length; row++) {
                    if (dices >= 0 && dices < shipMatrix[row].length) {
                        Point currentPoint = new Point(row, dices);
                        boolean isAComponent = isEmptyOrIsNotPlaceable(currentPoint, notPlaceableList, emptyList);
                        if (!isAComponent) {
                            return currentPoint;
                        }
                    }
                }
                break;

            case BACK:
                for (int row = shipMatrix.length - 1; row >= 0; row--) {
                    if (dices >= 0 && dices < shipMatrix[row].length) {
                        Point currentPoint = new Point(row, dices);
                        boolean isAComponent = isEmptyOrIsNotPlaceable(currentPoint, notPlaceableList, emptyList);
                        if (!isAComponent) {
                            return currentPoint;
                        }
                    }
                }
                break;

            case LEFT:
                if (dices >= 0 && dices < shipMatrix.length) {
                    for (int col = 0; col < shipMatrix[dices].length; col++) {
                        Point currentPoint = new Point(dices, col);
                        boolean isAComponent = isEmptyOrIsNotPlaceable(currentPoint, notPlaceableList, emptyList);
                        if (!isAComponent) {
                            return currentPoint;
                        }
                    }
                }
                break;

            case RIGHT:
                if (dices >= 0 && dices < shipMatrix.length) {
                    for (int col = shipMatrix[dices].length - 1; col >= 0; col--) {
                        Point currentPoint = new Point(dices, col);
                        boolean isAComponent = isEmptyOrIsNotPlaceable(currentPoint, notPlaceableList, emptyList);
                        if (!isAComponent) {
                            return currentPoint;
                        }
                    }
                }
                break;
        }
        return null;
    }

    private boolean isEmptyOrIsNotPlaceable(Point currentPoint, List<MutablePair<Component, Point>> notPlaceableList, List<MutablePair<Component, Point>> emptyList) {
        boolean isAComponent = false;
        Component component = this.getComponent(currentPoint.x, currentPoint.y);
        if (component == null) {
            return false;
        }

        for (MutablePair<Component, Point> pair : notPlaceableList) {
            if (pair.getValue().equals(currentPoint)) {
                isAComponent = true;
                break;
            }
        }

        if (!isAComponent) {
            for (MutablePair<Component, Point> pair : emptyList) {
                if (pair.getValue().equals(currentPoint)) {
                    isAComponent = true;
                    break;
                }
            }
        }
        return isAComponent;
    }

    public boolean isCabine(int x, int y){
        List<MutablePair<Component, Point>> cabines = this.getComponentType(Cabine.class);
        for(MutablePair<Component, Point> p : cabines)
            if(p.getValue().x == x && p.getValue().y == y)
                return true;
        return false;
    }

    public int getExposedConnectors() {
        int numExposed = 0;
        for (int i = 0; i < 11; i++) {
            for (int j = 0; j < 11; j++) {
                Component currentComponent = shipMatrix[i][j];
                if (currentComponent == null) {
                    continue; // Salta se il componente corrente è null
                }
                
                if (i != 10) {
                    Component adjacentComponent = shipMatrix[i + 1][j];
                    if (adjacentComponent != null && 
                        ((adjacentComponent.getId() == -1) || (adjacentComponent.getId() == -2)) &&
                        (currentComponent.getRight().equals(UNIVERSAL) || currentComponent.getRight().equals(SINGLE) || currentComponent.getRight().equals(DOUBLE))) {
                        numExposed++;
                    }
                }
                if (i != 0) {
                    Component adjacentComponent = shipMatrix[i - 1][j];
                    if (adjacentComponent != null && 
                        ((adjacentComponent.getId() == -1) || (adjacentComponent.getId() == -2)) &&
                        (currentComponent.getLeft().equals(UNIVERSAL) || currentComponent.getLeft().equals(SINGLE) || currentComponent.getLeft().equals(DOUBLE))) {
                        numExposed++;
                    }
                }
                if (j != 10) {
                    Component adjacentComponent = shipMatrix[i][j + 1];
                    if (adjacentComponent != null && 
                        ((adjacentComponent.getId() == -1) || (adjacentComponent.getId() == -2)) &&
                        (currentComponent.getFront().equals(UNIVERSAL) || currentComponent.getFront().equals(SINGLE) || currentComponent.getFront().equals(DOUBLE))) {
                        numExposed++;
                    }
                }
                if (j != 0) {
                    Component adjacentComponent = shipMatrix[i][j - 1];
                    if (adjacentComponent != null && 
                        ((adjacentComponent.getId() == -1) || (adjacentComponent.getId() == -2)) &&
                        (currentComponent.getBack().equals(UNIVERSAL) || currentComponent.getBack().equals(SINGLE) || currentComponent.getBack().equals(DOUBLE))) {
                        numExposed++;
                    }
                }
            }
        }
        return numExposed;
    }

    public List<Color> getCargo() {
        List<Color> cargos = new ArrayList<>();
        List<MutablePair<Component, Point>> listCargo = getComponentType(CargoHold.class);
        for(MutablePair<Component, Point> pair : listCargo){
            CargoHold cargoHold = (CargoHold) pair.getKey();
            cargos.addAll(cargoHold.getCargo());
        }
        return cargos;
    }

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

    public void forceSetComponent(int row, int col, Component component) {
        if (row >= 0 && row < shipMatrix.length && col >= 0 && col < shipMatrix[0].length) {
            this.shipMatrix[row][col] = component;
        }
    }

    public void choosePart(List<Point> points) {
        List<Component> components = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 11; j++) {
                if (shipMatrix[i][j] != null && shipMatrix[i][j].getId() != -1 &&!points.contains(new Point(i, j))) {
                    components.add(shipMatrix[i][j]);
                    shipMatrix[i][j] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -2);
                }
            }
        }

        lostComponents.addAll(components);
    }

    public void removeComponent(int x, int y) {
        Component component = shipMatrix[x][y];

        // Rimuovi il componente dalla mappa dei tipi
        if (component != null && component.getId() != -1 && component.getId() != -2) {
            Point componentPosition = new Point(x, y);
            List<MutablePair<Component, Point>> componentList = componentTypeLists.get(component.getClass());
            if (componentList != null) {
                componentList.removeIf(pair ->
                        pair.getKey().equals(component) && pair.getValue().equals(componentPosition));

                // Se la lista diventa vuota, rimuovila dalla mappa
                if (componentList.isEmpty()) {
                    componentTypeLists.remove(component.getClass());
                }
            }

            // Rimuovi dalla adjacency list
            adjacencyList.remove(componentPosition);

            // Rimuovi questo punto dalle adjacency list di altri componenti
            for (List<Point> adjacentPoints : adjacencyList.values()) {
                adjacentPoints.remove(componentPosition);
            }
        }

        // Sostituisci il componente nella matrice con Empty
        shipMatrix[x][y] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -2);

        // Aggiungi ai componenti persi
        if (component != null) {
            lostComponents.add(component);
        }
    }
}

