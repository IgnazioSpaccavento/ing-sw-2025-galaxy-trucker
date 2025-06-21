package org.example.States.MeteorSwarm;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.MeteorSwarm;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;

import java.awt.*;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;

public class DefendSmallMeteor extends MeteorSwarmState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final Direction direction;
    private int diceResult;
    private int variable;
    private final MeteorSwarm card;

    public DefendSmallMeteor(Game game, Direction direction, MeteorSwarm card){
        super(game);
        this.direction = direction;
        this.card = card;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public void ready(Player player) {
        int playerIndex = game.getPlayerIndex(player);
        if(getReady().get(playerIndex) == 1)
            throw new IllegalStateException("Already ready!");

        setReady(playerIndex);

        if(allReady()){
            for(int i = 0; i < getReadySize(); i++){
                Player currentPlayer = game.getRanking().get(playerIndex).getKey();
                if(getDefended(i) != 1){
                    if(direction.getDirection() % 2 == 0)
                        currentPlayer.getShip().loseComponent(variable, diceResult);
                    else currentPlayer.getShip().loseComponent(diceResult, variable);
                }
            }
            card.nextState();
        }
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void pass(Player player) {
        int playerIndex = game.getPlayerIndex(player);
        if(getReady().get(playerIndex) == 1)
            throw new IllegalStateException("Not your time to choose!");

        BatteryComponent usedComponent = getUsedComponent(player);
        usedComponent.addBattery();
        removeUsedComponent(player);

        setDefended(playerIndex, 2);
        support.firePropertyChange(null, null, null);

    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        int playerIndex = game.getPlayerIndex(player);
        if(getReady().get(playerIndex) == 1)
            throw new IllegalStateException("Not your time to choose!");

        setUsedComponent(player, batteryComponent);
        batteryComponent.removeBattery();

        setDefended(playerIndex, 1);
        support.firePropertyChange(null, null, null);
    }

    public void start(){
        setDiceResult();

        Point diceResultPoint = getDiceResult();
        this.diceResult = diceResultPoint.x + diceResultPoint.y;

        initDefended();
        initReady();
        initUsedComponent();

        // Controlla in automatico:
        // - Chi non può difendersi (defended.add(0))
        // - Chi riesce a difendersi automaticamente (defended.add(1))
        // - Chi può potenzialmente difendersi con lo scudo (defended.add(2))
        for(int i = 0; i < game.getRanking().size(); i++){
            Ship ship = game.getRanking().get(i).getKey().getShip();
            List<MutablePair<Component, Point>> listShields = ship.getComponentType(Shield.class);
            int numBatteries = getNumBatteries(ship);
            boolean defended = false;
            switch(direction.getDirection()){
                case 0:
                    for(int j = 4; j < 11; j++) {
                        if (ship.getComponent(j, diceResult).getId() != -1 && ship.getComponent(j, diceResult).getId() != -2) {
                            variable = j;
                            Component component = ship.getComponent(j, diceResult);
                            if (component.getFront().equals(SMOOTH)) {
                                setDefended(i, 1);
                                setReady(i);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
                        if(numBatteries > 0){
                            for (MutablePair<Component, Point> listShield : listShields) {
                                Shield shield = (Shield) listShield.getKey();
                                if (shield.getDir1() == direction.getDirection() || shield.getDir2() == direction.getDirection()) {
                                    setDefended(i, 2);
                                    defended = true;
                                    break;
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(i);
                                ship.loseComponent(variable, diceResult);
                            }
                        }
                        else{
                            setDefended(i, 0);
                            setReady(i);
                            ship.loseComponent(variable, diceResult);
                        }
                    }
                    break;

                case 1:
                    for(int j = 10; j > 3; j--) {
                        if (ship.getComponent(diceResult, j).getId() != -1 && ship.getComponent(diceResult, j).getId() != -2) {
                            variable = j;
                            Component component = ship.getComponent(diceResult, j);
                            if (component.getRight().equals(SMOOTH)){
                                setDefended(i, 1);
                                setReady(i);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
                        if(numBatteries > 0){
                            for (MutablePair<Component, Point> listShield : listShields) {
                                Shield shield = (Shield) listShield.getKey();
                                if (shield.getDir1() == direction.getDirection() || shield.getDir2() == direction.getDirection()) {
                                    setDefended(i, 2);
                                    defended = true;
                                    break;
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(i);
                                ship.loseComponent(diceResult, variable);
                            }
                        }
                        else{
                            setDefended(i, 0);
                            setReady(i);
                            ship.loseComponent(diceResult, variable);
                        }
                    }
                    break;

                case 2:
                    for(int j = 10; j > 4; j--) {
                        if (ship.getComponent(j, diceResult).getId() != -1 && ship.getComponent(j, diceResult).getId() != -2) {
                            variable = j;
                            Component component = ship.getComponent(j, diceResult);
                            if (component.getBack().equals(SMOOTH)){
                                setDefended(i, 1);
                                setReady(i);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
                        if(numBatteries > 0){
                            for (MutablePair<Component, Point> listShield : listShields) {
                                Shield shield = (Shield) listShield.getKey();
                                if (shield.getDir1() == direction.getDirection() || shield.getDir2() == direction.getDirection()) {
                                    setDefended(i, 2);
                                    defended = true;
                                    break;
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(i);
                                ship.loseComponent(variable, diceResult);
                            }
                        }else{
                            setDefended(i, 0);
                            setReady(i);
                            ship.loseComponent(variable, diceResult);
                        }
                    }
                    break;
                case 3:
                    for(int j = 4; j < 11; j++) {
                        if (ship.getComponent(diceResult, j).getId() != -1 && ship.getComponent(diceResult, j).getId() != -2) {
                            this.variable = j;
                            Component component = ship.getComponent(diceResult, j);
                            if (component.getLeft() == SMOOTH){
                                setDefended(i, 1);
                                setReady(i);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
                        if(numBatteries > 0){
                            for (MutablePair<Component, Point> listShield : listShields) {
                                Shield shield = (Shield) listShield.getKey();
                                if (shield.getDir1() == direction.getDirection() || shield.getDir2() == direction.getDirection()) {
                                    setDefended(i, 2);
                                    defended = true;
                                    break;
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(i);
                                ship.loseComponent(diceResult, variable);
                            }
                        }else {
                            setDefended(i, 0);
                            setReady(i);
                            ship.loseComponent(diceResult, variable);
                        }
                    }
                    break;
            }
        }

        if(allReady()){
            this.card.nextState();
        }
    }

    @Override
    public String stateToString(){
        return "Defend Small Meteor";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {

    }

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent batteryComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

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
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseToAttack(Player player, boolean choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareCannonPower(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareEnginePower(Player player, List<Point> engine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}
}