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
import java.util.ArrayList;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;

public class DefendSmallMeteor extends MeteorSwarmState {
    private Game game;
    private Direction direction;
    private int diceResult;
    private int variable;
    private MeteorSwarm card;

    public DefendSmallMeteor(Game game, Direction direction, MeteorSwarm card){
        this.game = game;
        this.direction = direction;
        this.card = card;
        // diceResult = (int randomico);
        setDiceResult(diceResult);
        this.defended = new ArrayList<>();

        
        // Controlla in automatico:
        // - Chi non può difendersi (defended.add(0))
        // - Chi riesce a difendersi automaticamente (defended.add(1))
        // - Chi può potenzialmente difendersi con lo scudo (defended.add(2))
        refreshDefended();
        refreshReady();
        for(int i = 0; i < game.getRanking().size(); i++){
            Player currentPlayer = game.getRanking().get(i).getKey();
            Ship ship = currentPlayer.getShip();
            List<MutablePair<Component, Point>> listShields = ship.getComponentType(Shield.class);
            boolean defended = false;
            switch(direction.getDirection()){
                case 0:
                    for(int j = 4; j < 11; j++) {
                        if (ship.getComponent(j, diceResult).getId() != -1 && ship.getComponent(j, diceResult).getId() != -2) {
                            this.variable = j;
                            Component component = ship.getComponent(j, diceResult);
                            if (component.getFront() == SMOOTH){
                                setDefended(i, 1);
                                setReady(i, currentPlayer);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
                        if(ship.getNumBatteries() > 0){
                            for(int j = 0; j < listShields.size(); j++){
                                Shield shield = (Shield) listShields.get(j).getKey();
                                if(shield.getDir1() == direction.getDirection() || shield.getDir2() == direction.getDirection()){
                                    setDefended(i, 2);
                                    defended = true;
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(i, currentPlayer);
                                ship.loseComponent(variable, diceResult);
                            }
                        }
                        else {
                            setDefended(i, 0);
                            setReady(i, currentPlayer);
                            ship.loseComponent(variable, diceResult);
                        }
                    }

                case 1:
                    for(int j = 10; j > 3; j--) {
                        if (ship.getComponent(diceResult, j).getId() != -1 && ship.getComponent(diceResult, j).getId() != -2) {
                            this.variable = j;
                            Component component = ship.getComponent(diceResult, j);
                            if (component.getFront() == SMOOTH){
                                setDefended(i, 1);
                                setReady(i, currentPlayer);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
                        if(ship.getNumBatteries() > 0){
                            for(int j = 0; j < listShields.size(); j++){
                                Shield shield = (Shield) listShields.get(j).getKey();
                                if(shield.getDir1() == direction.getDirection() || shield.getDir2() == direction.getDirection()){
                                    setDefended(i, 2);
                                    defended = true;
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(i, currentPlayer);
                                ship.loseComponent(diceResult, variable);
                            }
                        }else{
                            setDefended(i, 0);
                            setReady(i, currentPlayer);
                            ship.loseComponent(diceResult, variable);
                        }
                    }

                case 2:
                    for(int j = 9; j > 4; j--) {
                        if (ship.getComponent(j, diceResult).getId() != -1 && ship.getComponent(j, diceResult).getId() != -2) {
                            this.variable = j;
                            Component component = ship.getComponent(j, diceResult);
                            if (component.getFront() == SMOOTH){
                                setDefended(i, 1);
                                setReady(i, currentPlayer);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
                        if(ship.getNumBatteries() > 0){
                            for(int j = 0; j < listShields.size(); j++){
                                Shield shield = (Shield) listShields.get(j).getKey();
                                if(shield.getDir1() == direction.getDirection() || shield.getDir2() == direction.getDirection()){
                                    setDefended(i, 2);
                                    defended = true;
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(i, currentPlayer);
                                ship.loseComponent(variable, diceResult);
                            }
                        }else{
                            setDefended(i, 0);
                            setReady(i, currentPlayer);
                            ship.loseComponent(variable, diceResult);
                        }
                    }
                case 3:
                    for(int j = 4; j < 11; j++) {
                        if (ship.getComponent(diceResult, j).getId() != -1 && ship.getComponent(diceResult, j).getId() != -2) {
                            this.variable = j;
                            Component component = ship.getComponent(diceResult, j);
                            if (component.getFront() == SMOOTH){
                                setDefended(i, 1);
                                setReady(i, currentPlayer);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
                        if(ship.getNumBatteries() > 0){
                            for(int j = 0; j < listShields.size(); j++){
                                Shield shield = (Shield) listShields.get(j).getKey();
                                if(shield.getDir1() == direction.getDirection() || shield.getDir2() == direction.getDirection()){
                                    setDefended(i, 2);
                                    defended = true;
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                setReady(i, currentPlayer);
                                ship.loseComponent(diceResult, variable);
                            }
                        }else {
                            setDefended(i, 0);
                            setReady(i, currentPlayer);
                            ship.loseComponent(diceResult, variable);
                        }
                    }
            }
        }

        if(getReadySize() == getDefended().size())
            card.nextState();
    }

    // Potremmo chiamarlo direttamente useBattery
    @Override
    public void activate(Player player, Point coordinates) {
        int playerIndex = game.getPlayerIndex(player);
        if(getDefended(playerIndex) != 2)
            throw new IllegalStateException("Not your time to choose!");
        if(!checkIfBattery(player, coordinates))
            throw new IllegalStateException("Not available battery component!");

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
    public void pass(Player player) {
        int playerIndex = game.getPlayerIndex(player);
        if(getDefended(playerIndex) != 2)
            throw new IllegalStateException("Not your time to choose!");

        setDefended(playerIndex, 0);
        setReady(playerIndex, player);

        if(direction.getDirection() % 2 == 0)
            player.getShip().loseComponent(variable, diceResult);
        else player.getShip().loseComponent(diceResult, variable);

        if(getReadySize() == getDefended().size())
            card.nextState();
    }





    @Override
    public void addCargo(Player player, int indexChosen, Point component) {

    }

    @Override
    public void addCargo(Player player, Color color, Point component) {

    }

    @Override
    public void bookComponent(Player player, int idComponent) {

    }

    @Override
    public void chooseBrownAlien(Player player, Cabine chosenCabine) {

    }

    @Override
    public void chooseCabine(Player player, Cabine cabine, int chosen) {

    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {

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
    public void declareEnginePower(Player player, List<Point> engine) {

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
    public void pickDeck(Player player, int deckIndex) {

    }

    @Override
    public void putComponent(Player player, int x, int y, int idComponent) {

    }

    @Override
    public void ready(Player player) {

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
    public void addAstronaut(Player player, Point component) {

    }

    @Override
    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {

    }

    @Override
    public void removeBattery(Player player, Point component) {

    }

    @Override
    public void addBattery(Player player, Point component) {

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