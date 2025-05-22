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

import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.Direction;

import static org.example.EnumerationType.ConnectionType.*;

public abstract class Ship{
    private final Map<Class<? extends Component>, List<MutablePair<Component, Point>>> componentTypeLists;

    private final List<Component> lostComponents;
    private int numAstronaut;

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
        bookedComponents = new ArrayList<>();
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
    }
    public List<Component> getBookedComponents(){return bookedComponents;}

    public Component getBookedComponent(int i){
        return bookedComponents.get(i);
    }

    public void useBookedComponent(Component component){
        bookableComponent++;
        bookedComponents.remove(component);
    }

    public void takeComponent(Component component){
        tookComponent = component;
    }

    public Component leaveComponent(){
        Component temp = tookComponent;
        tookComponent = null;
        return temp;
    }
    public Component getTookComponent(){return tookComponent;}

    // Getters:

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
        chainLoss();
    }

    public void putComponent(int x, int y, Component component){
        shipMatrix[x][y] = component;
        MutablePair<Component, Point> addedComponent = new MutablePair<>(component, new Point(x, y));
        componentTypeLists.computeIfAbsent(component.getClass(), k -> new ArrayList<>()).add(addedComponent);
        addAdjacency(new Point(x, y));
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

    public String printShipLegend(){
        String shipPrinting = "";

        shipPrinting += "Legend:\n";
        shipPrinting += "🛸 - Cabine\n";
        shipPrinting += "🔫 - SingleCannon\n";
        shipPrinting += "🔫🔫 - DoubleCannon\n";
        shipPrinting += "🚂 - SingleEngine\n";
        shipPrinting += "🚂🚂 - DoubleEngine\n";
        shipPrinting += "🔋 - BatteryComponent\n";
        shipPrinting += "🛡️ - Shield\n";
        shipPrinting += "⚙️ - StructuralModules\n";
        shipPrinting += "👽 - VitalSupport\n";
        shipPrinting += "📦 - CargoHold\n";
        shipPrinting += "⬜ - Empty\n";
        shipPrinting += "❌ - NotPlaceble\n\n";
        
        shipPrinting += "Connection Types Legend:\n";
        shipPrinting += "Front/Back: Universal: ||| - Double: || - Single: | - Function: ↑/↓ - Smooth: (Space)\n";
        shipPrinting += "Left/Right: Universal: ≡ - Double: = - Single: - - Function: ←/→ - Smooth: (Space)\n\n";

        return shipPrinting;
    }

    public String printShip() {

        String shipPrinting = "";

        shipPrinting += "    ";
        for (int col = 4; col <= 10; col++) {
            shipPrinting += "     " + col + "    ";
        }
        shipPrinting += "\n\n";

        for (int row = 5; row <= 9; row++) {
            // Numero di riga
            shipPrinting += row + "   ";

            for (int col = 4; col <= 10; col++) {
                Component component = shipMatrix[row][col];
                if (component != null) {
                    String frontConnection = component.getGraphicalConnectionType(component.getFront(), Direction.FRONT);
                    shipPrinting += "    " + frontConnection + "   ";
                } else {
                    shipPrinting += "         ";
                }
            }
            shipPrinting += "\n";

            shipPrinting += "    ";
            for (int col = 4; col <= 10; col++) {
                Component component = shipMatrix[row][col];
                if (component != null) {
                    String leftConnection = component.getGraphicalConnectionType(component.getLeft(), Direction.LEFT);
                    String emoji = component.printComponent();
                    String rightConnection = component.getGraphicalConnectionType(component.getRight(), Direction.RIGHT);
                    shipPrinting += leftConnection + emoji + rightConnection;
                } else {
                    shipPrinting += "   ⬜    ";
                }
            }
            shipPrinting += "\n";

            shipPrinting += "    ";
            for (int col = 4; col <= 10; col++) {
                Component component = shipMatrix[row][col];
                if (component != null) {
                    String backConnection = component.getGraphicalConnectionType(component.getBack(), Direction.BACK);
                    shipPrinting += "    " + backConnection + "   ";
                } else {
                    shipPrinting += "         ";
                }
            }
            shipPrinting += "\n\n";
        }

        printBatteryInfo();

        printCabinInfo();

        return shipPrinting;
    }

    private String printBatteryInfo() {
        String batteryPrinting = "";
        batteryPrinting += "\n=== BATTERY STATUS ===";
        List<MutablePair<Component, Point>> batteries = getComponentType(BatteryComponent.class);

        if (batteries.isEmpty()) {
            batteryPrinting += "No batteries found in the ship.";
            return batteryPrinting;
        }

        batteryPrinting += "Position | Capacity | Available | Free Space";
        batteryPrinting += "---------+----------+-----------+------------";

        for (MutablePair<Component, Point> batteryPair : batteries) {
            BatteryComponent battery = (BatteryComponent) batteryPair.getKey();
            Point position = batteryPair.getValue();

            batteryPrinting += "(" + position.x + ", " + position.y + ")   |   " + battery.getCapacity() + "   |   " + battery.getAvailability() + "   |   " + battery.getAvailableSpace()+ "\n";
        }
        return batteryPrinting;
    }

    private String printCabinInfo() {
        String cabinePrinting = "";
        cabinePrinting += "\n=== CABIN STATUS ===";
        List<MutablePair<Component, Point>> cabins = getComponentType(Cabine.class);

        if (cabins.isEmpty()) {
            cabinePrinting += "No cabins found in the ship.";
            return cabinePrinting;
        }

        cabinePrinting += "Position | Central  | Astronauts | Purple Alien | Brown Alien";
        cabinePrinting += "---------+----------+------------+--------------+------------";

        for (MutablePair<Component, Point> cabinPair : cabins) {
            Cabine cabin = (Cabine) cabinPair.getKey();
            Point position = cabinPair.getValue();

            cabinePrinting += "(" + position.x + ", " + position.y + ")   |   " + (cabin.getIsCentral() ? "Yes" : "No") + "   |   " + cabin.getNumAstronauts() + "   |   " + (cabin.hasPurpleAlien() ? "Yes" : "No") + "   |   " + (cabin.hasPurpleAlien() ? "Yes" : "No") + "\n";
        }
        return cabinePrinting;
    }

    // Verify component by Point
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

    public String printBookedComponent() {
        String bookedComponent = "";

        for(int i=0; i < bookedComponents.size(); i++){
            bookedComponent += bookedComponents.get(i).printComponent() + "\n";
        }

        return bookedComponent;
    }

    public String printTookComponent() {
        return getTookComponent().showComponent();
    }
}

