package org.example.States;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.GameController;
import org.example.GameStartHelpers.SetGame;
import org.example.GameState;
import org.example.Player;
import org.example.Ship.Ship;
import org.json.simple.parser.ParseException;

import java.awt.*;
import java.io.IOException;
import java.util.*;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;

public class ShipBuildingState extends GameState {
    private Stack<Component> allTheComponents;
    private List<List<AdventureCard>> smallDecks;
    private List<MutablePair<Player, Integer>> initialRanking;
    public ShipBuildingState(Game game) throws IOException, ParseException {
        super(game);
        SetGame setGame = new SetGame();
        setGame.shuffleAndPrepareComponents(game);
        this.allTheComponents = game.getAllComponents();
        this.smallDecks = game.getSmallDecks();
        initialRanking = new ArrayList<>();
    }

    @Override
    public String stateToString(){return "Ship Building";}

    @Override
    public void ready(Player player) {
        MutablePair<Player, Integer> readyPlayer;
        if(initialRanking.size() == 0){
            initialRanking.add(new MutablePair<>(player, 1));
        }
        int size = initialRanking.size();
        initialRanking.add(new MutablePair<>(player, size));

        if(initialRanking.size() == game.getNumPlayers()){
            game.setRanking(initialRanking);
            game.setNewGameState(new DrawCardState(game));
        }
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        if(deckIndex == 0)
            throw new IllegalArgumentException("This is a secret yet!");
        if(deckIndex > 3)
            throw new IllegalArgumentException("Not valid index of deck!");
        return smallDecks.get(deckIndex);
    }

    @Override
    public void putComponent(Player player, int x, int y) {
        Ship ship = player.getShip();
        boolean putable = checkPutable(player, x, y);
        boolean compatible = checkCompatibility(player, x, y);
        boolean inFront = inFrontOfCannonEngine(player, x, y);
        if(putable && compatible && !inFront){
            Component component = ship.leaveComponent();
            ship.putComponent(x, y, component);
        }
    }

    @Override
    public void bookComponent(Player player) {
        if(player.getShip().getBookableComponent() > 0){
            Ship ship = player.getShip();
            Component component = ship.leaveComponent();
            ship.bookComponent(component);
        }
    }

    @Override
    public void shiftClockWise90(Player player) {
        Component component = player.getShip().leaveComponent();
        component.shiftClockWise90();
        player.getShip().takeComponent(component);
    }

    @Override
    public void takeComponent(Player player) throws IllegalAccessException {
        if(allTheComponents.peek() != null){
            Component component = allTheComponents.pop();
            component.discoverComponent();
            player.getShip().takeComponent(component);
        } else throw new IllegalAccessException("No components remained!");
    }

    //////////////////////////////////////////////////////////////////////////////////////////////////
    /// --------->>>>> PERFAVORE NON CANCELLATEMELI <<<---------  ////////////////////////////////////
    //////////////////////////////////////////////////////////////////////////////////////////////////
    public boolean checkPutable(Player player, int x, int y){
        Ship ship = player.getShip();
        int frontId = ship.getComponent(x-1, y).getId();
        int rightId = ship.getComponent(x, y+1).getId();
        int backId = ship.getComponent(x+1, y).getId();
        int leftId = ship.getComponent(x, y-1).getId();

        if(ship.getComponent(x, y).getId() != -2 || ((frontId == -1 || frontId == -2) && (rightId == -1 || rightId == -2) && (backId == -1 || backId == -2) && (leftId == -1 || leftId == -2)))
            return false;
        else throw new IllegalArgumentException("You can't put a component isolated fromt the ship or outside of it!");
    }

    public boolean checkCompatibility(Player player, int x, int y){
        Ship ship = player.getShip();
        Component temp = ship.leaveComponent();

        ConnectionType front = temp.getFront();
        ConnectionType right = temp.getRight();
        ConnectionType back = temp.getBack();
        ConnectionType left = temp.getLeft();

        ConnectionType frontComponentConnection = ship.getComponent(x-1, y).getBack();
        ConnectionType rightComponentConnection = ship.getComponent(x, y+1).getLeft();
        ConnectionType backComponentConnection = ship.getComponent(x+1, y).getFront();
        ConnectionType leftComponentConnection = ship.getComponent(x, y-1).getBack();

        if(front.checkCompatibility(frontComponentConnection) && right.checkCompatibility(rightComponentConnection) && back.checkCompatibility(backComponentConnection) && left.checkCompatibility(leftComponentConnection)) {
            ship.takeComponent(temp);
            return true;
        }
        else throw new IllegalStateException("The component's linkages are not compatible to the other components in position: (" + x + ", " + y +")!");
    }

    public boolean inFrontOfCannonEngine(Player player, int x, int y){
        Ship ship = player.getShip();

        ConnectionType frontComponentConnection = ship.getComponent(x-1, y).getBack();
        ConnectionType rightComponentConnection = ship.getComponent(x, y+1).getLeft();
        ConnectionType backComponentConnection = ship.getComponent(x+1, y).getFront();
        ConnectionType leftComponentConnection = ship.getComponent(x, y-1).getBack();

        if(frontComponentConnection == FUNCTION || rightComponentConnection == FUNCTION || backComponentConnection == FUNCTION || leftComponentConnection == FUNCTION)
            return true;
        else throw new IllegalStateException("You can't put a component in front of the [Cannon/Engine] shooter!");
    }


    // NOT IMPLEMENTED:
    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}
    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}
    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}
    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {throw new IllegalStateException("Wrong State");}
    @Override
    public void addBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}
    @Override
    public void goBack(Player player) {throw new IllegalStateException("Wrong State");}
    @Override
    public void land(Player player) {throw new IllegalStateException("Wrong State");}
    @Override
    public void landOnStation(Player player, boolean land) {throw new IllegalStateException("Wrong State");}
    @Override
    public void landToShip(Player player, boolean land) {throw new IllegalStateException("Wrong State");}
    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}
    @Override
    public void finishAction(Player player) {throw new IllegalStateException("Wrong State");}
    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}
    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {throw new IllegalStateException("Wrong State");}
    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseBrownAlien(Player player, Cabine chosenCabine) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseCabine(Player player, Cabine cabine, int chosen) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {throw new IllegalStateException("Wrong State");}
    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseToAttack(Player player, boolean choice) {throw new IllegalStateException("Wrong State");}
    @Override
    public void drawCard(Player player) {throw new IllegalStateException("Wrong State");}
    @Override
    public void declareCannonPower(Player player) {throw new IllegalStateException("Wrong State");}
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}
    @Override
    public void declareEnginePower(Player player, List<Point> engine) {throw new IllegalStateException("Wrong State");}
    @Override
    public void declarePurpleAlien(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}
    @Override
    public void declareSingleCannon(Player player, SingleCannon cannon) {throw new IllegalStateException("Wrong State");}
    @Override
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}
    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}
    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {throw new IllegalStateException("Wrong State");}
    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {throw new IllegalStateException("Wrong State");}
    @Override
    public void endState(Player player) {throw new IllegalStateException("Wrong State");}
    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}
}
