package org.example.States.MeteorSwarm;

import org.example.AdventureCard.MeteorSwarm;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;

import java.awt.*;
import java.util.List;

public class DefendBigMeteor extends MeteorSwarmState {
    private Direction direction;
    private MeteorSwarm card;
    private int variable;
    private int level;
    private int diceResult;

    public DefendBigMeteor(Game game, Direction direction, MeteorSwarm card){
        super(game);
        this.direction = direction;
        this.card = card;
        this.level = game.getLevel();

        // diceResult = (int randomico);
        setDiceResult(diceResult);
        refreshDefended();
        refreshReady();

        for(int i = 0; i < game.getRanking().size(); i++){
            Player currentPlayer = game.getRanking().get(i).getKey();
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
                            for(int k = 0; k < listSingleCannon.size(); k++){
                                Point coordinates = listSingleCannon.get(k).getValue();
                                if(game.getLevel() == 1){
                                    if(coordinates.x == variable && coordinates.y == diceResult){
                                        setDefended(i, 1);
                                        setReady(i, currentPlayer);
                                        defended = true;
                                    }
                                }
                                else if(game.getLevel() == 2){
                                    if(coordinates.x == variable && (coordinates.y == diceResult || coordinates.y == diceResult+1 || coordinates.y == diceResult-1)){
                                        setDefended(i, 1);
                                        setReady(i, currentPlayer);
                                        defended = true;
                                    }
                                }
                            }
                            if(!defended){
                                for(int k = 0; k < listDoubleCannon.size(); k++){
                                    Point coordinates = listDoubleCannon.get(k).getValue();
                                    if(game.getLevel() == 1){
                                        if(coordinates.x == variable && coordinates.y == diceResult){
                                            setDefended(i, 2);
                                            defended = true;
                                        }
                                    }
                                    else if(game.getLevel() == 2){
                                        if(coordinates.x == variable && (coordinates.y == diceResult || coordinates.y == diceResult+1 || coordinates.y == diceResult-1)){
                                            setDefended(i, 2);
                                            defended = true;
                                        }
                                    }
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(i, game.getRanking().get(i).getKey());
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
                            for(int k = 0; k < listSingleCannon.size(); k++){
                                Point coordinates = listSingleCannon.get(k).getValue();
                                if(game.getLevel() == 1){
                                    if(coordinates.x == diceResult && coordinates.y == variable){
                                        setDefended(i, 1);
                                        setReady(i, currentPlayer);
                                        defended = true;
                                    }
                                }
                                else if(game.getLevel() == 2){
                                    if((coordinates.x == diceResult || coordinates.x == diceResult+1 || coordinates.x == diceResult-1) && coordinates.y == variable){
                                        setDefended(i, 1);
                                        setReady(i, currentPlayer);
                                        defended = true;
                                    }
                                }
                            }
                            if(!defended){
                                for(int k = 0; k < listDoubleCannon.size(); k++){
                                    Point coordinates = listDoubleCannon.get(k).getValue();
                                    if(game.getLevel() == 1){
                                        if(coordinates.x == diceResult && coordinates.y == variable){
                                            setDefended(i, 2);
                                            defended = true;
                                        }
                                    }
                                    else if(game.getLevel() == 2){
                                        if((coordinates.x == diceResult || coordinates.x == diceResult+1 || coordinates.x == diceResult-1 )&& coordinates.y == variable){
                                            setDefended(i, 2);
                                            defended = true;
                                        }
                                    }
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(i, game.getRanking().get(i).getKey());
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
                            for(int k = 0; k < listSingleCannon.size(); k++){
                                Point coordinates = listSingleCannon.get(k).getValue();
                                if(game.getLevel() == 1){
                                    if(coordinates.x == variable && coordinates.y == diceResult){
                                        setDefended(i, 1);
                                        setReady(i, currentPlayer);
                                        defended = true;
                                    }
                                }
                                else if(game.getLevel() ==2){
                                    if(coordinates.x == variable && (coordinates.y == diceResult || coordinates.y == diceResult+1 || coordinates.y == diceResult-1)){
                                        setDefended(i, 1);
                                        setReady(i, currentPlayer);
                                        defended = true;
                                    }
                                }
                            }
                            if(!defended){
                                for(int k = 0; k < listDoubleCannon.size(); k++){
                                    Point coordinates = listDoubleCannon.get(k).getValue();
                                    if(game.getLevel() == 1){
                                        if(coordinates.x == variable && coordinates.y == diceResult){
                                            setDefended(i, 2);
                                            defended = true;
                                        }
                                    }
                                    else if(game.getLevel() == 2){
                                        if(coordinates.x == variable && (coordinates.y == diceResult || coordinates.y == diceResult+1 || coordinates.y == diceResult-1)){
                                            setDefended(i, 2);
                                            defended = true;
                                        }
                                    }
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(i, game.getRanking().get(i).getKey());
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
                            for(int k = 0; k < listSingleCannon.size(); k++){
                                Point coordinates = listSingleCannon.get(k).getValue();
                                if(game.getLevel() == 1){
                                    if(coordinates.x == diceResult && coordinates.y == variable){
                                        setDefended(i, 1);
                                        setReady(i, currentPlayer);
                                        defended = true;
                                    }
                                }
                                else if(game.getLevel() == 2){
                                    if((coordinates.x == diceResult || coordinates.x == diceResult+1 || coordinates.x == diceResult-1) && coordinates.y == variable){
                                        setDefended(i, 1);
                                        setReady(i, currentPlayer);
                                        defended = true;
                                    }
                                }
                            }
                            if(!defended){
                                for(int k = 0; k < listDoubleCannon.size(); k++){
                                    Point coordinates = listDoubleCannon.get(k).getValue();
                                    if(game.getLevel() == 1){
                                        if(coordinates.x == diceResult && coordinates.y == j){
                                            setDefended(i, 2);
                                            defended = true;
                                        }
                                    }
                                    else if(game.getLevel() == 2){
                                        if((coordinates.x == diceResult || coordinates.x == diceResult+1 || coordinates.x == diceResult-1) && coordinates.y == variable){
                                            setDefended(i, 1);
                                            setReady(i, currentPlayer);
                                            defended = true;
                                        }
                                    }
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(i, game.getRanking().get(i).getKey());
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
    public void activate(Player player, Point coordinates) {
        int playerIndex = game.getPlayerIndex(player);
        if(getDefended(playerIndex) != 2)
            throw new IllegalStateException("Not your time to choose");
        if(!checkIfBattery(player, coordinates))
            throw new IllegalStateException("Not available battery component");

        setDefended(playerIndex, 1);
        setReady(playerIndex, player);

        List<MutablePair<Component, Point>> listOfBatteries = game.getRanking().get(playerIndex).getKey().getShip().getComponentType(BatteryComponent.class);
        for(int i = 0; i < listOfBatteries.size(); i++){
            if(listOfBatteries.get(i).getValue().equals(coordinates)){
                BatteryComponent battery = (BatteryComponent) player.getShip().getComponent(coordinates.x, coordinates.y);
                battery.removeBattery();
            }
        }

        if(getReadySize() == getDefended().size())
            card.nextState();
    }

    @Override
    public void pass(Player player){
        int playerIndex = game.getPlayerIndex(player);
        if(getDefended(playerIndex) != 2)
            throw new IllegalStateException("Not your time to choose");

        setDefended(playerIndex, 0);
        setReady(playerIndex, player);

        if(direction.getDirection() % 2 == 0)
            player.getShip().loseComponent(variable, diceResult);
        else player.getShip().loseComponent(diceResult, variable);

        if(getReadySize() == getDefended().size())
            card.nextState();
    }

    public boolean checkIfBattery(Player player, Point selected){
        int playerIndex = game.getPlayerIndex(player);
        List<MutablePair<Component, Point>> listOfBatteries = game.getRanking().get(playerIndex).getKey().getShip().getComponentType(BatteryComponent.class);
        for(int i = 0; i < listOfBatteries.size(); i++){
            Point bc = listOfBatteries.get(i).getValue();
            BatteryComponent battery = (BatteryComponent) game.getRanking().get(playerIndex).getKey().getShip().getComponent(bc.x, bc.y);
            if(bc.equals(selected) && battery.getAvailability() > 0)
                return true;
        }

        return false;
    }

    @Override
    public void addCargo(Player player, int indexChosen, Point component) {

    }

    @Override
    public void addCargo(Player player, Color color, Point component) {

    }

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {

    }

    @Override
    public void addBattery(Player player, BatteryComponent battery) {

    }

    @Override
    public void bookComponent(Player player, int idComponent) {

    }

    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {

    }

    @Override
    public void chooseBrownAlien(Player player, Cabine chosenCabine) {

    }

    @Override
    public void chooseCabine(Player player, Cabine cabine, int chosen) {

    }

    @Override
    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {

    }

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {

    }

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {

    }

    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {

    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {

    }

    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {

    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {

    }

    @Override
    public void chooseToAttack(Player player, boolean choice) {

    }

    @Override
    public void drawCard(Player player) {

    }

    @Override
    public void declareCannonPower(Player player) {

    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {

    }

    @Override
    public void declareEnginePower(Player player, List<Point> engine) {

    }

    @Override
    public void declarePurpleAlien(Player player, Cabine cabine) {

    }

    @Override
    public void declareSingleCannon(Player player, SingleCannon cannon) {

    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, Point component) {

    }

    @Override
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, Point component) {

    }


    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {

    }

    @Override
    public void endCard(Player player) {

    }

    @Override
    public void finishAction(Player player) {

    }

    @Override
    public void goBack(Player player) {

    }

    @Override
    public void land(Player player) {

    }

    @Override
    public void landOnStation(Player player, boolean land) {

    }

    @Override
    public void landToShip(Player player, boolean land) {

    }

    @Override
    public void pickDeck(Player player, int deckIndex) {

    }

    @Override
    public void putComponent(Player player, int x, int y, int idComponent) {

    }

    @Override
    public void ready(Player player) {

    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {

    }

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {

    }

    @Override
    public void removeCargo(Player player, Color color, Point component) {

    }

    @Override
    public void removeAstronaut(Player player, Point component) {

    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {

    }

    @Override
    public void addAstronaut(Player player, Point component) {

    }

    @Override
    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {

    }

    @Override
    public void removeBattery(Player player, Point component) {

    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void addBattery(Player player, Point component) {

    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void shiftClockWise90(Player player, int idComponent) {

    }

    @Override
    public void selectSmooth(Player player, Point coordinates) {

    }

    @Override
    public void takeComponent(Player player, int idComponent) {

    }

    @Override
    public void uncoverComponent(Player player, int idComponent) {

    }



    @Override
    public void endState(Player player) {

    }

    @Override
    public void throwDices(Player player) {

    }
}
