package org.example;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Ship.Ship;
import org.example.States.GameState;
import org.example.States.WaitingCardState;

import java.awt.*;
import java.util.*;
import java.util.List;

public class GameController {
    private List<MutablePair<Player, Integer>> ranking;
    private Stack<AdventureCard> deck;
    private List<List> smallDeck;
    private Stack availableComponent;
    private GameState currentState;

    public GameController() {
        this.ranking = new ArrayList<>();
        this.deck = new Stack<>();

        this.currentState = new WaitingCardState(this);
    }

    public void setCurrentState(GameState state) {
        this.currentState = state;
    }

    public List<MutablePair<Player, Integer>> getRanking() {
        return this.ranking;
    }

    public AdventureCard getCurrentCard() {
        return deck.peek();
    }

    // Metodi di delega allo stato corrente
    public void processAbandonedShip(List<Integer> choices, List<List<MutablePair<Point, Integer>>> cabineRemoved) {
        currentState.processAbandonedShip(choices, cabineRemoved);
    }

    public void processAbandonedStation(List<Boolean> choices, List<List<Point>> selectedCabines, List<List<Integer>> removedAstronautFromCabine, List<List<Point>> selectedCargoHoldComponent, List<List<List<Color>>> cargoForEachHold) {
        currentState.processAbandonedStation(choices, selectedCabines, removedAstronautFromCabine, selectedCargoHoldComponent, cargoForEachHold);
    }

    public void processCombatZoneOne(List<Integer> crew, int playerMinCrew) {
        currentState.processCombatZoneOne(crew, playerMinCrew);
    }

    public void processCombatZoneOneWithCannons(int playerMinCannonPower, List<List<Point>> cannons, List<List<MutablePair<Point, Integer>>> batteries) {
        currentState.processCombatZoneOneWithCannons(playerMinCannonPower, cannons, batteries);
    }

    public void processCombatZoneTwoWithAstronaut(int playerMinEnginePower, List<List<Point>> engine, List<List<MutablePair<Point, Integer>>> batteries, List<MutablePair<Point, Integer>> astronauts) {
        currentState.processCombatZoneTwoWithAstronaut(playerMinEnginePower, engine, batteries, astronauts);
    }

    public void processCombatZoneTwoWithCargo(int playerMinEnginePower, List<List<Point>> engine, List<List<MutablePair<Point, Integer>>> batteries, List<MutablePair<Point, List<Color>>> cargo) {
        currentState.processCombatZoneTwoWithCargo(playerMinEnginePower, engine, batteries, cargo);
    }

    public void processEpidemic(List<MutablePair<Player, List<Point>>> hitCabin) {
        currentState.processEpidemic(hitCabin);
    }

    public void processOpenSpace(List<MutablePair<Player, List<Point>>> selectedEngines, List<MutablePair<Player, List<MutablePair<Point, Integer>>>> selectedBatteryComponent, List<Integer> usedBatteries, List<List<MutablePair<Point, Integer>>> batteryExtracted) {
        currentState.processOpenSpace(selectedEngines, selectedBatteryComponent, usedBatteries, batteryExtracted);
    }

    public List<Player> processPirates(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<Boolean> choices) {
        return currentState.processPirates(cannons, choices);
    }

    public void processPlanets(List<MutablePair<Integer, Integer>> choices, List<List<MutablePair<Point, List<Color>>>> cargoHold) {
        currentState.processPlanets(choices, cargoHold);
    }

    public void processSabotage(List<Integer> crew, int indexOfPlayer, List<Point> attempts) {
        currentState.processSabotage(crew, indexOfPlayer, attempts);
    }

    public void processSmugglers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, List<Color>>>> cargo, List<List<MutablePair<Point, Integer>>> batteriesCargo, List<Boolean> choices) {
        currentState.processSmugglers(cannons, cargo, batteriesCargo, choices);
    }

    public void processSlavers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, Integer>>> astronauts, List<Boolean> choices) {
        currentState.processSlavers(cannons, astronauts, choices);
    }

    public void processStarDust(List<MutablePair<Player, Integer>> exposedConnectors) {
        currentState.processStarDust(exposedConnectors);
    }

    public void processCannonFire(List<CannonFire> cannonFires, List<Integer> dices, List<List<List<Point>>> lostComponents, List<List<MutablePair<Point, Point>>> shieldUsed, List<Player> players) {
        currentState.processCannonFire(cannonFires, dices, lostComponents, shieldUsed, players);
    }

    public List<Point> checkLostComponents(Ship ship) {
        List<Point> result = new ArrayList<>();
        return result;
    }


    public double checkCannonStrength(int indexOfPlayer, List<Point> cannons, List<MutablePair<Point, Integer>> batteries) {
        double cannonPower = 0.0;
        int neededBatteries = 0;
        for (Point coordinates : cannons) {
            Component component = ranking.get(indexOfPlayer).getKey().getShip().getComponent(coordinates.x, coordinates.y);
            if (component instanceof SingleCannon) {
                if (component.getFront() == ConnectionType.FUNCTION) {
                    cannonPower++;
                } else {
                    cannonPower += 0.5;
                }
            } else if (component instanceof DoubleCannon) {
                neededBatteries++;
                if (component.getFront() == ConnectionType.FUNCTION) {
                    cannonPower += 2;
                } else {
                    cannonPower++;
                }
            } else if (component instanceof Cabine cabine) {
                if (!cabine.hasPurpleAlien()) {
                    throw new IllegalArgumentException("Wrong cabine");
                }
                cannonPower += 2;
            } else {
                throw new IllegalArgumentException("Wrong component type");
            }
        }
        List<Point> cannons_ship = new ArrayList<>();
        for (int z = 0; z < 11; z++) {
            for (int y = 0; y < 12; y++) {
                Component c = ranking.get(indexOfPlayer).getKey().getShip().getShip()[z][y];
                if (c instanceof SingleCannon) {
                    cannons_ship.add(new Point(z, y));
                }
            }
        }
        for (Point point : cannons_ship) {
            if (!cannons.contains(point)) {
                throw new IllegalArgumentException("Missing a cannon");
            }
        }
        int usedBatteries = 0;
        for (int j = 0; j < batteries.size(); j++) {
            Point coordinates = batteries.get(j).getKey();
            int quantity = batteries.get(j).getValue();
            Component component = ranking.get(indexOfPlayer).getKey().getShip().getComponent(coordinates.x, coordinates.y);
            if (component instanceof BatteryComponent battery) {
                if (battery.getAvailability() < quantity) {
                    throw new IllegalArgumentException("Not enough batteries");
                } else {
                    usedBatteries++;
                }
            } else {
                throw new IllegalArgumentException("Wrong component type");
            }
        }
        if (usedBatteries != neededBatteries) {
            throw new IllegalArgumentException("Not enough batteries");
        }
        return cannonPower;
    }

    public void checkMostValueCargo(int indexOfPlayer, List<MutablePair<Point, List<Color>>> cargoToRemove, int numberOfCargo) {
        Map<Color, Integer> selectedCargo = new HashMap<>();
        String playerName = ranking.get(indexOfPlayer).getKey().getNickname();
        selectedCargo.put(Color.RED, 0);
        selectedCargo.put(Color.YELLOW, 0);
        selectedCargo.put(Color.GREEN, 0);
        selectedCargo.put(Color.BLUE, 0);

        for (MutablePair<Point, List<Color>> pair : cargoToRemove) {
            for (Color color : pair.getValue()) {
                selectedCargo.put(color, selectedCargo.get(color) + 1);
            }
        }

        int totalSelected = 0;
        for (Integer count : selectedCargo.values()) {
            totalSelected += count;
        }
        if (totalSelected != numberOfCargo) {
            throw new IllegalStateException(playerName + ", you have not entered the most valuable cargo");
        }

        Ship ship = ranking.get(indexOfPlayer).getKey().getShip();
        Map<Color, Integer> availableCargo = ship.getAllCargo();

        Color[] priorityColors = {Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE};
        int remainingToSelect = numberOfCargo;

        for (Color color : priorityColors) {
            int available = availableCargo.getOrDefault(color, 0);
            int selected = selectedCargo.get(color);

            if (remainingToSelect == 0) {
                if (selected > 0) {
                    throw new IllegalStateException(playerName + ", you have not selected the most valuable cargo");
                }
                continue;
            }

            int shouldSelect = Math.min(available, remainingToSelect);
            if (selected != shouldSelect) {
                throw new IllegalStateException(playerName + ", you have not selected the most valuable cargo");
            }
            remainingToSelect -= selected;
        }
    }

    public void checkMinCannonStrength(int index, List<List<Point>> cannons, List<List<MutablePair<Point, Integer>>> batteries) {
        double strength, minStrength = Double.MAX_VALUE;
        int indexOfPlayer = -1;
        for (int i = 0; i < ranking.size(); i++) {
            strength = checkCannonStrength(i, cannons.get(i), batteries.get(i));
            if (strength < minStrength) {
                minStrength = strength;
                indexOfPlayer = i;
            }
        }
        if (indexOfPlayer != index) {
            throw new IllegalStateException(ranking.get(index).getKey().getNickname() + "is not the player with the minimum cannon strength");
        }
    }

    public void checkMinEngineStrength(int index, List<List<Point>> engine, List<List<MutablePair<Point, Integer>>> batteries) {
        double strength, minStrength = Double.MAX_VALUE;
        int indexOfPlayer = -1;

        for (int i = 0; i < ranking.size(); i++) {
            //strength = checkEngineStrength(i, engine.get(i), batteries.get(i));
            /*if (strength < minStrength) {
                minStrength = strength;
                indexOfPlayer = i;
            }*/
        }
        if (indexOfPlayer != index) {
            throw new IllegalStateException(ranking.get(index).getKey().getNickname() + "is not the player with the minimum engine strength");
        }
    }

    public void checkCrewComponent(List<Integer> crew) {
        for (int i = 0; i < ranking.size(); i++) {
            Player p = ranking.get(i).getKey();
            if (p.getShip().getNumAstronaut() != crew.get(i)) {
                throw new IllegalStateException(p.getNickname() + "did not communicate the correct number of astronauts");
            }
        }
    }

    public void checkAddCargo(int indexOfPlayer, List<MutablePair<Point, List<Color>>> cargoHold) {
        Player p = ranking.get(indexOfPlayer).getKey();
        for (MutablePair<Point, List<Color>> pair : cargoHold) {
            Component cargo = p.getShip().getComponent(pair.getKey().x, pair.getKey().y);
            if (!(cargo instanceof CargoHold) && !(cargo instanceof SpecialCargoHold)) {
                throw new IllegalStateException("You have selected a non-cargo component");
            }
            if (cargo instanceof CargoHold && pair.getValue().contains(Color.RED)) {
                throw new IllegalStateException("You are putting a red cargo in a normal cargo hold");
            }
            int avaiability = 0;
            if (cargo instanceof CargoHold) {
                avaiability = ((CargoHold) cargo).getAvaiableQuantity();
            } else {
                avaiability = ((SpecialCargoHold) cargo).getAvaiableQuantity();
            }
            if (avaiability < pair.getValue().size()) {
                throw new IllegalStateException("You have more cargo then available quantity");
            }
        }
    }

    public void checkRemovedCargo(int indexOfPlayer, List<MutablePair<Point, List<Color>>> cargoHold) {
        Player p = ranking.get(indexOfPlayer).getKey();
        for (MutablePair<Point, List<Color>> pair : cargoHold) {
            Component cargoComponent = p.getShip().getComponent(pair.getKey().x, pair.getKey().y);
            if (cargoComponent instanceof CargoHold cargo) {
                for (Color color : pair.getValue()) {
                    if (!cargo.getCargo().contains(color)) {
                        throw new IllegalStateException("This cabin does not contain this cargo");
                    }
                }
            }
            if (cargoComponent instanceof SpecialCargoHold cargo) {
                for (Color color : pair.getValue()) {
                    if (!cargo.getCargo().contains(color)) {
                        throw new IllegalStateException("This cabin does not contain this cargo");
                    }
                }
            } else {
                throw new IllegalStateException("You have selected a non-cargo component");
            }
        }
    }

    public boolean checkAstronaut(int indexOfPlayer, List<MutablePair<Point, Integer>> cabinRemoved) {
        Player p = ranking.get(indexOfPlayer).getKey();
        for (MutablePair<Point, Integer> cabin : cabinRemoved) {
            int x = cabin.getKey().x;
            int y = cabin.getKey().y;
            if (!(p.getShip().getComponent(x, y) instanceof Cabine)) {
                throw new IllegalStateException("You have not selected only cabins");
            }
            Cabine c = (Cabine) p.getShip().getComponent(x, y);
            if (c.getNumAstronauts() < cabin.getValue()) {
                throw new IllegalStateException("You have not selected enough astronauts");
            }
        }
        return true;
    }

    public void checkBatteries(int indexOfPlayer, List<MutablePair<Point, Integer>> batteries) {
        Player player = ranking.get(indexOfPlayer).getKey();
        for (int j = 0; j < batteries.size(); j++) {
            Point coordinates = batteries.get(j).getKey();
            int quantity = batteries.get(j).getValue();
            Component component = player.getShip().getComponent(coordinates.x, coordinates.y);
            if (component instanceof BatteryComponent battery) {
                if (battery.getAvailability() < quantity) {
                    throw new IllegalArgumentException("Not enough batteries");
                }
            } else {
                throw new IllegalArgumentException("Wrong component type");
            }
        }
    }

    public Boolean checkShipMinCrew(int indexOfPlayer) {
        int minCrew = Integer.MAX_VALUE;
        int index = -1;

        for (int i = 0; i < ranking.size(); i++) {
            int numCrew = ranking.get(i).getKey().getShip().getNumAstronaut();
            if (numCrew < minCrew) {
                minCrew = numCrew;
                index = i;
            }
        }
        if (index == indexOfPlayer) {
            return true;
        }
        return false;
    }

    public int numExposedConnectors(Ship ship) {
        int exposedComp = 0;
        Component[][] shipMatrix = ship.getShip();

        int rows = shipMatrix.length;
        int cols = shipMatrix[0].length;

        for (int r = 1; r < rows - 1; r++) {
            for (int c = 1; c < cols - 1; c++) {

                Component comp = shipMatrix[r][c];

                if (comp instanceof Empty || comp instanceof NotPlaceble) {
                    if (!(shipMatrix[r][c + 1] instanceof Empty) && !(shipMatrix[r][c + 1] instanceof NotPlaceble)) {
                        if (shipMatrix[r][c + 1].getRight() == ConnectionType.SINGLE || shipMatrix[r][c + 1].getRight() == ConnectionType.DOUBLE || shipMatrix[r][c + 1].getRight() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                    if (!(shipMatrix[r][c - 1] instanceof Empty) && !(shipMatrix[r][c - 1] instanceof NotPlaceble)) {
                        if (shipMatrix[r][c - 1].getLeft() == ConnectionType.SINGLE || shipMatrix[r][c - 1].getLeft() == ConnectionType.DOUBLE || shipMatrix[r][c - 1].getLeft() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                    if (!(shipMatrix[r + 1][c] instanceof Empty) && !(shipMatrix[r + 1][c] instanceof NotPlaceble)) {
                        if (shipMatrix[r + 1][c].getFront() == ConnectionType.SINGLE || shipMatrix[r + 1][c].getFront() == ConnectionType.DOUBLE || shipMatrix[r + 1][c].getFront() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                    if (!(shipMatrix[r - 1][c] instanceof Empty) && !(shipMatrix[r - 1][c] instanceof NotPlaceble)) {
                        if (shipMatrix[r - 1][c].getBack() == ConnectionType.SINGLE || shipMatrix[r - 1][c].getBack() == ConnectionType.DOUBLE || shipMatrix[r - 1][c].getBack() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                }
            }
        }
        return exposedComp;
    }

    public boolean checkIfAllCabin(List<Point> components, Ship ship) {
        for (int i = 0; i < components.size(); i++) {
            int x = (int) components.get(i).getX();
            int y = (int) components.get(i).getY();
            if (!(ship.getComponent(x, y) instanceof Cabine))
                return false;
        }

        return true;
    }

    public boolean checkIfAllCargoHolds(List<Point> components, Ship ship) {
        for (int i = 0; i < components.size(); i++) {
            int x = (int) components.get(i).getX();
            int y = (int) components.get(i).getY();
            if (!(ship.getComponent(x, y) instanceof CargoHold) && !(ship.getComponent(x, y) instanceof SpecialCargoHold))
                return false;
        }
        return true;
    }
}