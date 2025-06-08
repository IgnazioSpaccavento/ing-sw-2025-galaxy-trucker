package org.example.Ship;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.Empty;
import org.example.Components.NotPlaceble;
import org.example.Components.Shield;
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
    private int numAstronaut;
    private final int numBatteries;

    // Ship building state:
    private int bookableComponent;
    private Component tookComponent;
    private final List<Component> bookedComponents;
    protected Component[][] shipMatrix;

    Map<Point, List<Point>> adjacencyList;

    public Ship() {
        this.lostComponents = new ArrayList<>();
        this.numAstronaut = 0;
        this.bookableComponent = 2;
        this.shipMatrix = new Component[12][12];
        this.componentTypeLists = new HashMap<>();
        this.adjacencyList = new HashMap<>();
        this.numBatteries = 0;

        bookedComponents = new ArrayList<>();
    }

    public void addPropertyChangeListener(PropertyChangeListener pcl) {
        support.addPropertyChangeListener(pcl);
    }

    public void removePropertyChangeListener(PropertyChangeListener pcl) {
        support.removePropertyChangeListener(pcl);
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
        bookedComponents.add(component);
        bookableComponent--;
        support.firePropertyChange("componentBooked", null, component);
    }
    public List<Component> getBookedComponents(){return bookedComponents;}

    public Component getBookedComponent(int i){
        return bookedComponents.get(i);
    }

    public void useBookedComponent(Component component){
        bookableComponent++;
        bookedComponents.remove(component);
        support.firePropertyChange("bookedComponentUsed", component, null);
    }

    public void takeComponent(Component component){
        tookComponent = component;
        support.firePropertyChange("tookComponentChanged", null, component);
    }

    public Component leaveComponent(){
        Component temp = tookComponent;
        tookComponent = null;
        support.firePropertyChange("tookComponentChanged", temp, null);
        return temp;
    }
    public Component getTookComponent(){return tookComponent;}

    // Getters:

    public int getNumBatteries() {return this.numBatteries;}

    public Component[][] getShipMatrix() {return this.shipMatrix;}

    public int getNumAstronaut(){
        List<MutablePair<Component, Point>> listCabines = this.getComponentType(Cabine.class);
        int numAstro = 0;
        for(int i = 0; i < listCabines.size(); i++){
            Cabine cabine = (Cabine) listCabines.get(i).getKey();
            numAstro += cabine.getNumAstronauts();
        }
        return numAstro;
    }
    public Component getComponent(int x, int y) {return this.shipMatrix[x][y];}

    public List<Component> getLostComponents() {return this.lostComponents;}

    public List<MutablePair<Component, Point>> getComponentType(Class<? extends Component> type) {
        return componentTypeLists.getOrDefault(type, Collections.emptyList());
    }

    public boolean isCorrectComponent(Class<? extends Component> type, Point point) {
        List<MutablePair<Component, Point>> componentPairs = getComponentType(type);
        for (MutablePair<Component, Point> pair : componentPairs)
            if (pair.getValue().equals(point))
                return true;
        return false;
    }

    //Setters:
    public void setNumAstronaut(int numAstronaut){
        this.numAstronaut = numAstronaut;
    }

    public void loseComponent(int x, int y) {
        support.firePropertyChange("beginBatchRemoval", null, null);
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
        shipMatrix[x][y] = new Empty(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-2);
        support.firePropertyChange("componentRemoved", null, new Point(x, y));
        chainLoss();
        support.firePropertyChange("endBatchRemoval", null, null);
    }

    public void putComponent(int x, int y, Component component){
        shipMatrix[x][y] = component;
        MutablePair<Component, Point> addedComponent = new MutablePair<>(component, new Point(x, y));
        componentTypeLists.computeIfAbsent(component.getClass(), k -> new ArrayList<>()).add(addedComponent);
        addAdjacency(new Point(x, y));

        support.firePropertyChange("componentAdded", null, new Point(x, y));
    }

    public void addAdjacency(Point p){
        Component component = getComponent(p.x, p.y);

        Component topComponent = (p.x-1 >= 0) ? getComponent(p.x-1, p.y) : null;
        Component leftComponent = (p.y-1 >= 0) ? getComponent(p.x, p.y-1) : null;
        Component bottomComponent = (p.x+1 < shipMatrix.length) ? getComponent(p.x+1, p.y) : null;
        Component rightComponent = (p.y+1 < shipMatrix[0].length) ? getComponent(p.x, p.y+1) : null;

        adjacencyList.computeIfAbsent(p, k -> new ArrayList<>());

        if(topComponent != null && component.getFront().checkCompatibility(topComponent.getBack()))
            adjacencyList.get(p).add(new Point(p.x-1, p.y));

        if(bottomComponent != null && component.getBack().checkCompatibility(bottomComponent.getFront()))
            adjacencyList.get(p).add(new Point(p.x+1, p.y));

        if(leftComponent != null && component.getLeft().checkCompatibility(leftComponent.getRight()))
            adjacencyList.get(p).add(new Point(p.x, p.y-1));

        if(rightComponent != null && component.getRight().checkCompatibility(rightComponent.getLeft()))
            adjacencyList.get(p).add(new Point(p.x, p.y+1));
    }

    public void chainLoss() {
        List<Point> visited = new ArrayList<>();
        Queue<Point> queue = new ArrayDeque<>();

        Point centralCabin = new Point(7, 7);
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

        for (int i = 0; i < shipMatrix.length; i++) {
            for (int j = 0; j < shipMatrix[i].length; j++) {
                Point currentPoint = new Point(i, j);
                Component currentComponent = shipMatrix[i][j];

                if (!visited.contains(currentPoint) && currentComponent != null && !(currentComponent instanceof Empty)) {
                    loseComponent(i, j);
                }
            }
        }
    }

    public double getSingleCannonStrength() {
        double result = 0;
        List<MutablePair<Component, Point>> listCannons = getComponentType(SingleCannon.class);
        for(MutablePair<Component, Point> pair : listCannons){
            if (pair.getKey().getFront().equals(FUNCTION)) {
                result++;
            } else {
                result += 0.5;
            }
        }

        return result;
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

    public double getSingleEngineStrength(){
        double result = 0;
        List<MutablePair<Component, Point>> listEngines = getComponentType(SingleEngine.class);
        result += listEngines.size();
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

//    public String printShipLegend(){
//        String shipPrinting = "";
//
//        shipPrinting += "Legend:\n";
//        shipPrinting += "🛸 - Cabine\n";
//        shipPrinting += "🔫 - SingleCannon\n";
//        shipPrinting += "🔫D - DoubleCannon\n";
//        shipPrinting += "🚂 - SingleEngine\n";
//        shipPrinting += "🚂D - DoubleEngine\n";
//        shipPrinting += "🔋 - BatteryComponent\n";
//        shipPrinting += "🛡️ - Shield\n";
//        shipPrinting += "⚙️ - StructuralModules\n";
//        shipPrinting += "👽 - VitalSupport\n";
//        shipPrinting += "📦 - CargoHold\n";
//        shipPrinting += "⬜ - Empty\n";
//        shipPrinting += "❌ - NotPlaceble\n\n";
//
//        shipPrinting += "Connection Types Legend:\n";
//        shipPrinting += "Front/Back: Universal: 3 - Double: 2 - Single: 1 - Function: ↑/↓ - Smooth: ─\n";
//        shipPrinting += "Left/Right: Universal: 3 - Double: 2 - Single: 1 - Function: ←/→ - Smooth: │\n\n";
//
//
//        return shipPrinting;
//    }
//
//    public String printEnemyShip(){
//        String shipPrinting = "";
//
//        for (int row = 5; row <= 9; row++) {
//            for (int col = 4; col <= 10; col++) {
//                shipPrinting += shipMatrix[row][col].printEnemyComponent();
//            }
//            shipPrinting += "\n";
//        }
//
//        return shipPrinting;
//    }
//
//    public String printShip() {
//        String shipPrinting = "";
//
//        shipPrinting += "    ";
//        for (int col = 4; col <= 10; col++) {
//            shipPrinting += "  " + col + "  ";
//        }
//        shipPrinting += "\n";
//
//        for (int row = 5; row <= 9; row++) {
//            String[] rowLines = new String[]{"", "", ""};
//
//            rowLines[0] = "    ";
//            rowLines[1] = row + "   ";
//            rowLines[2] = "    ";
//
//            for (int col = 4; col <= 10; col++) {
//                Component component = shipMatrix[row][col];
//                if (component != null) {
//                    String[] componentLines = component.showComponent().split("\n");
//
//                    for (int i = 0; i < componentLines.length && i < 3; i++) {
//                        rowLines[i] += componentLines[i];
//                    }
//                } else {
//                    // Spazio vuoto
//                    rowLines[0] += "      ";
//                    rowLines[1] += "      ";
//                    rowLines[2] += "      ";
//                }
//            }
//
//            for (String line : rowLines) {
//                shipPrinting += line + "\n";
//            }
//        }
//
//        return shipPrinting;
//    }
//
//    public String printBookedComponent() {
//        String bookedComponent = "";
//
//        for(int i=0; i < bookedComponents.size(); i++){
//            bookedComponent += bookedComponents.get(i).printComponent() + "\n";
//        }
//
//        return bookedComponent;
//    }
//
//    public String printTookComponent() {
//        return getTookComponent().showComponent();
//    }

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
                if (i != 10) {
                    if (((shipMatrix[i + 1][j].getId() == -1) || (shipMatrix[i + 1][j].getId() == -2)) &&
                            (shipMatrix[i][j].getRight().equals(UNIVERSAL) || shipMatrix[i][j].getRight().equals(SINGLE) || shipMatrix[i][j].getRight().equals(DOUBLE))) {
                        numExposed++;
                    }
                }
                if (i != 0) {
                    if (((shipMatrix[i - 1][j].getId() == -1) || (shipMatrix[i - 1][j].getId() == -2)) &&
                            (shipMatrix[i][j].getLeft().equals(UNIVERSAL) || shipMatrix[i][j].getLeft().equals(SINGLE) || shipMatrix[i][j].getLeft().equals(DOUBLE))) {
                        numExposed++;
                    }
                }
                if (j != 10) {
                    if (((shipMatrix[i][j + 1].getId() == -1) || (shipMatrix[i][j + 1].getId() == -2)) &&
                            (shipMatrix[i][j].getFront().equals(UNIVERSAL) || shipMatrix[i][j].getFront().equals(SINGLE) || shipMatrix[i][j].getFront().equals(DOUBLE))) {
                        numExposed++;
                    }
                }
                if (j != 0) {
                    if (((shipMatrix[i][j - 1].getId() == -1) || (shipMatrix[i][j - 1].getId() == -2)) &&
                            (shipMatrix[i][j].getBack().equals(UNIVERSAL) || shipMatrix[i][j].getBack().equals(SINGLE) || shipMatrix[i][j].getBack().equals(DOUBLE))) {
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
                brownAlien++;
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
                purpleAlien++;
            }
        }
        return purpleAlien;
    }

    public int getCargoColor(Color color) {
        int blueCargo = 0;
        List<MutablePair<Component, Point>> cargos = getComponentType(CargoHold.class);

        for(MutablePair<Component, Point> p : cargos){
            CargoHold c = (CargoHold) p.getKey();
            for (Color co : c.getCargo()) {
                if (co == color) {
                    blueCargo++;
                }
            }
        }
        return blueCargo;
    }

    public String getDirectionShield() {
        boolean hasN = false, hasE = false, hasS = false, hasO = false;
        List<MutablePair<Component, Point>> shields = getComponentType(Shield.class);

        for (MutablePair<Component, Point> p : shields) {
            Shield s = (Shield) p.getKey();
            if (s.getDir1() == 0 || s.getDir2() == 0) hasN = true;
            if (s.getDir1() == 1 || s.getDir2() == 1) hasE = true;
            if (s.getDir1() == 2 || s.getDir2() == 2) hasS = true;
            if (s.getDir1() == 3 || s.getDir2() == 3) hasO = true;
        }

        String directionShield = "";
        if (hasN) directionShield += "N";
        if (hasS) directionShield += "S";
        if (hasE) directionShield += "E";
        if (hasO) directionShield += "O";

        if(directionShield.length() == 0){
            directionShield = "none";
        }

        return directionShield;
    }
}

