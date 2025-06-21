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

public class DefendBigMeteor extends MeteorSwarmState{
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final Direction direction;
    private final MeteorSwarm card;
    private int diceResult;
    private int variable;

    public DefendBigMeteor(Game game, Direction direction, MeteorSwarm card){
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
        System.out.println(playerIndex);
        if(getReady().get(playerIndex) == 1)
            throw new IllegalStateException("Already ready");

        setReady(playerIndex);

        if(getReadySize() == getDefended().size()){
            for(int i = 0; i < getReadySize(); i++){
                Player currentPlayer = game.getRanking().get(playerIndex).getKey();
                if(getDefended(i) == 0){
                    if(direction.getDirection() % 2 == 0)
                        currentPlayer.getShip().loseComponent(variable, diceResult);
                    else currentPlayer.getShip().loseComponent(diceResult, variable);
                }
            }
            card.nextState();
        }
        support.firePropertyChange(null, null, null);
    }

    // The player doesn't want to use the previously selected battery component
    @Override
    public void pass(Player player){
        int playerIndex = game.getPlayerIndex(player);
        if(getDefended(playerIndex) != 1)
            throw new IllegalStateException("Not your time to choose");

        BatteryComponent usedComponent = getUsedComponent(player);
        int oldAvailability = usedComponent.getAvailability();
        usedComponent.setAvailable(oldAvailability+1);
        getListUsedComponent().remove(playerIndex);

        setDefended(playerIndex, 2);
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        int playerIndex = game.getPlayerIndex(player);
        if(getDefended(playerIndex) != 2)
            throw new IllegalStateException("Not your time to choose");
        if(!(batteryComponent.getAvailability() > 0))
            throw new IllegalStateException("Not enough batteries");

        setUsedComponent(player, batteryComponent);
        batteryComponent.removeBattery();

        setDefended(playerIndex, 1);
        support.firePropertyChange(null, null, null);
    }

    public void start(){
        // Random dice result:
        setDiceResult();
        Point diceResultPoint = getDiceResult();
        this.diceResult = diceResultPoint.x + diceResultPoint.y - 2;

        initDefended();
        initReady();
        initUsedComponent();

        for(int i = 0; i < game.getRanking().size(); i++){
            Player currentPlayer = game.getRanking().get(i).getKey();
            int pIndex = game.getPlayerIndex(currentPlayer);
            Ship ship = currentPlayer.getShip();
            List<MutablePair<Component, Point>> listSingleCannon = ship.getComponentType(SingleCannon.class);
            List<MutablePair<Component, Point>> listDoubleCannon = ship.getComponentType(DoubleCannon.class);

            boolean defended = false;
            switch(direction.getDirection()){
                case 0:
                    for(int j = 4; j < 11; j++) {
                        if (ship.getComponent(j, diceResult).getId() != -1 && ship.getComponent(j, diceResult).getId() != -2) {
                            this.variable = j;
                            // Se non ci sono cannoni nella posizione (j, diceResult), il giocatore NON si più difendere ==> setDefended(i, 0)
                            // Se c'è un cannone singolo nella posizione (j, diceResult), il giocatore si difende automaticamente ==> setDefended(i, 1)
                            // Se c'è un cannone doppio nella posizione (j, diceResult), il giocatore può difendersi ==> ==> setDefended(i, 2)
                            for (MutablePair<Component, Point> componentPointMutablePair : listSingleCannon) {
                                Point coordinates = componentPointMutablePair.getValue();
                                SingleCannon cannon = (SingleCannon) componentPointMutablePair.getKey();
                                if (game.getLevel() == 1) {
                                    if (cannon.getFront() == FUNCTION && coordinates.x == variable && coordinates.y == diceResult) {
                                        setDefended(i, 1);
                                        setReady(pIndex);
                                        defended = true;
                                    }
                                } else if (game.getLevel() == 2) {
                                    if (cannon.getFront() == FUNCTION && coordinates.x == variable && (coordinates.y == diceResult || coordinates.y == diceResult + 1 || coordinates.y == diceResult - 1)) {
                                        setDefended(i, 1);
                                        setReady(pIndex);
                                        defended = true;
                                    }
                                }
                            }
                            if(!defended){
                                for (MutablePair<Component, Point> componentPointMutablePair : listDoubleCannon) {
                                    Point coordinates = componentPointMutablePair.getValue();
                                    DoubleCannon doubleCannon = (DoubleCannon) componentPointMutablePair.getKey();
                                    if (game.getLevel() == 1) {
                                        if (doubleCannon.getFront() == FUNCTION && coordinates.x == variable && coordinates.y == diceResult) {
                                            setDefended(i, 2);
                                            defended = true;
                                        }
                                    } else if (game.getLevel() == 2) {
                                        if (doubleCannon.getFront() == FUNCTION && coordinates.x == variable && (coordinates.y == diceResult || coordinates.y == diceResult + 1 || coordinates.y == diceResult - 1)) {
                                            setDefended(i, 2);
                                            defended = true;
                                        }
                                    }
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(pIndex);
                                ship.loseComponent(variable, diceResult);
                            }
                        }
                    }
                case 1:
                    for(int j = 10; j > 3; j--) {
                        if (ship.getComponent(diceResult, j).getId() != -1 && ship.getComponent(diceResult, j).getId() != -2) {
                            this.variable = j;
                            // Se non ci sono cannoni nella posizione (diceResult, j), il giocatore NON si più difendere ==> setDefended(i, 0)
                            // Se c'è un cannone singolo nella posizione (diceResult, j), il giocatore si difende automaticamente ==> setDefended(i, 1)
                            // Se c'è un cannone doppio nella posizione (diceResult, j), il giocatore può difendersi ==> ==> setDefended(i, 2)
                            for (MutablePair<Component, Point> pointMutablePair : listSingleCannon) {
                                Point coordinates = pointMutablePair.getValue();
                                SingleCannon cannon = (SingleCannon) pointMutablePair.getKey();
                                if (game.getLevel() == 1) {
                                    if (cannon.getRight() == FUNCTION && coordinates.x == diceResult && coordinates.y == variable) {
                                        setDefended(i, 1);
                                        setReady(pIndex);
                                        defended = true;
                                    }
                                } else if (game.getLevel() == 2) {
                                    if (cannon.getRight() == FUNCTION && (coordinates.x == diceResult || coordinates.x == diceResult + 1 || coordinates.x == diceResult - 1) && coordinates.y == variable) {
                                        setDefended(i, 1);
                                        setReady(pIndex);
                                        defended = true;
                                    }
                                }
                            }
                            if(!defended){
                                for (MutablePair<Component, Point> componentPointMutablePair : listDoubleCannon) {
                                    Point coordinates = componentPointMutablePair.getValue();
                                    DoubleCannon cannon = (DoubleCannon) componentPointMutablePair.getKey();
                                    if (game.getLevel() == 1) {
                                        if (cannon.getRight() == FUNCTION && coordinates.x == diceResult && coordinates.y == variable) {
                                            setDefended(i, 2);
                                            defended = true;
                                        }
                                    } else if (game.getLevel() == 2) {
                                        if (cannon.getRight() == FUNCTION && (coordinates.x == diceResult || coordinates.x == diceResult + 1 || coordinates.x == diceResult - 1) && coordinates.y == variable) {
                                            setDefended(i, 2);
                                            defended = true;
                                        }
                                    }
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(pIndex);
                                ship.loseComponent(diceResult, variable);
                            }
                        }
                    }

                case 2:
                    for(int j = 9; j > 4; j--) {
                        if (ship.getComponent(j, diceResult).getId() != -1 && ship.getComponent(j, diceResult).getId() != -2) {
                            this.variable = j;
                            // Se non ci sono cannoni nella posizione (diceResult, j), il giocatore NON si più difendere ==> setDefended(i, 0)
                            // Se c'è un cannone singolo nella posizione (diceResult, j), il giocatore si difende automaticamente ==> setDefended(i, 1)
                            // Se c'è un cannone doppio nella posizione (diceResult, j), il giocatore può difendersi ==> ==> setDefended(i, 2)
                            for (MutablePair<Component, Point> componentPointMutablePair : listSingleCannon) {
                                Point coordinates = componentPointMutablePair.getValue();
                                SingleCannon cannon = (SingleCannon) componentPointMutablePair.getKey();
                                if (game.getLevel() == 1) {
                                    if (cannon.getBack() == FUNCTION && coordinates.x == variable && coordinates.y == diceResult) {
                                        setDefended(i, 1);
                                        setReady(pIndex);
                                        defended = true;
                                    }
                                } else if (game.getLevel() == 2) {
                                    if (cannon.getBack() == FUNCTION && coordinates.x == variable && (coordinates.y == diceResult || coordinates.y == diceResult + 1 || coordinates.y == diceResult - 1)) {
                                        setDefended(i, 1);
                                        setReady(pIndex);
                                        defended = true;
                                    }
                                }
                            }
                            if(!defended){
                                for (MutablePair<Component, Point> componentPointMutablePair : listDoubleCannon) {
                                    Point coordinates = componentPointMutablePair.getValue();
                                    DoubleCannon cannon = (DoubleCannon) componentPointMutablePair.getKey();
                                    if (game.getLevel() == 1) {
                                        if (cannon.getBack() == FUNCTION && coordinates.x == variable && coordinates.y == diceResult) {
                                            setDefended(i, 2);
                                            defended = true;
                                        }
                                    } else if (game.getLevel() == 2) {
                                        if (cannon.getBack() == FUNCTION && coordinates.x == variable && (coordinates.y == diceResult || coordinates.y == diceResult + 1 || coordinates.y == diceResult - 1)) {
                                            setDefended(i, 2);
                                            defended = true;
                                        }
                                    }
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(pIndex);
                                ship.loseComponent(variable, diceResult);
                            }
                        }
                    }
                case 3:
                    for(int j = 3; j < 11; j++) {
                        if (ship.getComponent(diceResult, j).getId() != -1 && ship.getComponent(diceResult, j).getId() != -2) {
                            // Se non ci sono cannoni nella posizione (diceResult, j), il giocatore NON si più difendere ==> setDefended(i, 0)
                            // Se c'è un cannone singolo nella posizione (diceResult, j), il giocatore si difende automaticamente ==> setDefended(i, 1)
                            // Se c'è un cannone doppio nella posizione (diceResult, j), il giocatore può difendersi ==> ==> setDefended(i, 2)
                            for (MutablePair<Component, Point> componentPointMutablePair : listSingleCannon) {
                                Point coordinates = componentPointMutablePair.getValue();
                                SingleCannon cannon = (SingleCannon) componentPointMutablePair.getKey();
                                if (game.getLevel() == 1) {
                                    if (cannon.getLeft() == FUNCTION && coordinates.x == diceResult && coordinates.y == variable) {
                                        setDefended(i, 1);
                                        setReady(pIndex);
                                        defended = true;
                                    }
                                } else if (game.getLevel() == 2) {
                                    if (cannon.getLeft() == FUNCTION && (coordinates.x == diceResult || coordinates.x == diceResult + 1 || coordinates.x == diceResult - 1) && coordinates.y == variable) {
                                        setDefended(i, 1);
                                        setReady(pIndex);
                                        defended = true;
                                    }
                                }
                            }
                            if(!defended){
                                for (MutablePair<Component, Point> componentPointMutablePair : listDoubleCannon) {
                                    Point coordinates = componentPointMutablePair.getValue();
                                    DoubleCannon cannon = (DoubleCannon) componentPointMutablePair.getKey();
                                    if (game.getLevel() == 1) {
                                        if (cannon.getLeft() == FUNCTION && coordinates.x == diceResult && coordinates.y == j) {
                                            setDefended(i, 2);
                                            defended = true;
                                        }
                                    } else if (game.getLevel() == 2) {
                                        if (cannon.getLeft() == FUNCTION && (coordinates.x == diceResult || coordinates.x == diceResult + 1 || coordinates.x == diceResult - 1) && coordinates.y == variable) {
                                            setDefended(i, 1);
                                            setReady(pIndex);
                                            defended = true;
                                        }
                                    }
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(pIndex);
                                ship.loseComponent(diceResult, variable);
                            }
                        }
                    }
            }
        }

        if(getReadySize() == getDefended().size())
            card.nextState();
    }

    @Override
    public String stateToString(){
        return "Defend Big Meteor";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {

    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent batteryComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong state");
    }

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
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareCannonPower(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareEnginePower(Player player, List<Point> engine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {throw new IllegalStateException("Wrong State");}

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
    public void takeBookedComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

}