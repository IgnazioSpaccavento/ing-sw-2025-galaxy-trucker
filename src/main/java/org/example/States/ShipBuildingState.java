package org.example.States;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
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
    private List<Component> uncoveredComponents;
    private List<MutablePair<Player, Integer>> initialRanking;
    public ShipBuildingState(Game game) throws IOException, ParseException {
        super(game);
        SetGame setGame = new SetGame();
        setGame.shuffleAndPrepareComponents(game);
        this.allTheComponents = game.getAllComponents();
        this.smallDecks = game.getSmallDecks();
        uncoveredComponents = new ArrayList<>();
        initialRanking = new ArrayList<>();
    }

    @Override
    public String stateToString(){return "Ship Building";}

    @Override
    public void ready(Player player) {
        MutablePair<Player, Integer> readyPlayer;
        if(initialRanking.size() == 0){
            readyPlayer = new MutablePair<>(player, 0);
            initialRanking.add(readyPlayer);
        }
        else{
            int pos = initialRanking.size()+1;
            initialRanking.add(new MutablePair<>(player, pos));
        }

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
        Component tookComponent = ship.getTookComponent();
        if(tookComponent == null)
            throw new NullPointerException("You haven't taken any component!");

        boolean putable = checkPutable(player, x, y);
        boolean compatible = checkCompatibility(player, x, y);
        boolean inFront = inFrontOfCannonEngine(player, x, y);

        if(putable && compatible && !inFront){
            if(ship.getBookedComponents().contains(tookComponent))
                ship.useBookedComponent(tookComponent);

            Component component = ship.leaveComponent();
            ship.putComponent(x, y, component);
        }
    }

    @Override
    public void bookComponent(Player player) {
        if(player.getShip().getBookableComponent() > 0){
            Ship ship = player.getShip();
            Component component = ship.leaveComponent();
            if(component != null)
                ship.bookComponent(component);
            else throw new NullPointerException("You haven't taken any component!");
        }
        else throw new IllegalCallerException("You have already booked 2 components!");
    }


    @Override
    public void shiftClockWise90(Player player) {
        if(player.getShip().getTookComponent() == null)
            player.getShip().getTookComponent().shiftClockWise90();
        else throw new NullPointerException("You haven't taken any component!");
    }

    @Override
    public void takeComponent(Player player) {
        Ship ship = player.getShip();
        if(allTheComponents.peek() != null){
            if(ship.getTookComponent() == null){
                Component component = allTheComponents.pop();
                component.discoverComponent();
                ship.takeComponent(component);
            } else throw new IllegalStateException("You've already taken a component! |^ _ ^|");
        } else throw new NullPointerException("No components remained!");
    }

    @Override
    public void leaveComponent(Player player){
        Ship ship = player.getShip();
        Component tookComponent = ship.getTookComponent();

        if (tookComponent != null)
            uncoveredComponents.add(ship.leaveComponent());
        else throw new NullPointerException("You haven't taken any component!");
    }

    @Override
    public void takeBookedComponent(Player player, int index){
        Ship ship = player.getShip();
        if(ship.getBookableComponent() == 2)
            throw new NullPointerException("You haven't booked any component yet!");
        if(index != 0 && index != 1)
            throw new IndexOutOfBoundsException("Choose 0 or 1");
        if(ship.getBookedComponent(index) == null)
            throw new NullPointerException("Wrong index");

        ship.takeComponent(ship.getBookedComponent(index));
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
            throw new IllegalArgumentException("You can't put a component isolated from the ship, outside of it or in a place where a component is already put!");

        return true;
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
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}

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
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}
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
