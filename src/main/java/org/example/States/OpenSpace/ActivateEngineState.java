package org.example.States.OpenSpace;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.AdventureCard.OpenSpace;
import org.example.Player;
import org.example.Ship.Ship;

import java.awt.*;
import java.util.List;

public class ActivateEngineState extends OpenSpaceState{
    private OpenSpace card;

    public ActivateEngineState(Game game, OpenSpace card){
        super(game);
        this.card = card;

        for(int i = 0; i < game.getRanking().size(); i++){
            Player currentPlayer = game.getRanking().get(i).getKey();
            Ship ship = currentPlayer.getShip();
            List<MutablePair<Component, Point>> listOfSingleEngines = ship.getComponentType(SingleEngine.class);
            List<MutablePair<Component, Point>> listOfDoubleEngines = ship.getComponentType(DoubleEngine.class);

            setEnginePower(i, listOfSingleEngines.size());
            if(listOfDoubleEngines.isEmpty()){
                setReady(i, currentPlayer);
            }
            else setNumDoubleEngines(i, listOfDoubleEngines.size());
        }
    }

    @Override
    public void activate(Player player, Point coordinates) {
        if(getReady().contains(player))
            throw new IllegalStateException("Not your time to choose!");
        if(!checkIfBattery(player, coordinates))
            throw new IllegalStateException("You don't have enough batteries!");

        int playerIndex = game.getPlayerIndex(player);
        int availableDouble = getNumDoubleEngines(playerIndex);
        if(availableDouble == 0)
            throw new IllegalStateException("You have activated all the possible Double Engines");

        int currentPower = getEnginePower(playerIndex);
        setNumDoubleEngines(playerIndex, availableDouble-1);
        setNumDoubleEngines(playerIndex, currentPower+1);

        List<MutablePair<Component, Point>> listOfBatteries = game.getRanking().get(playerIndex).getKey().getShip().getComponentType(BatteryComponent.class);
        for(int i = 0; i < listOfBatteries.size(); i++){
            if(listOfBatteries.get(i).getValue().equals(coordinates)){
                BatteryComponent battery = (BatteryComponent) player.getShip().getComponent(coordinates.x, coordinates.y);
                battery.removeBattery();
            }
        }
    }

    @Override
    public void pass(Player player) {
        if(getReady().contains(player))
            throw new IllegalStateException("Not your time to choose!");

        int playerIndex = game.getPlayerIndex(player);
        setReady(playerIndex, player);

        if(getReady().size() == game.getRanking().size())
            for(int i = 0; i < game.getRanking().size(); i++)
                game.stepForward(game.getRanking().get(i).getKey(), getEnginePower(i));

        card.nextState();
    }

    public boolean checkIfBattery(Player player, Point selected){
        List<MutablePair<Component, Point>> listBattery = player.getShip().getComponentType(BatteryComponent.class);
        for(int i = 0; i < listBattery.size(); i++){
            Point bc = listBattery.get(i).getValue();
            BatteryComponent battery = (BatteryComponent) player.getShip().getComponent(bc.x, bc.y);
            if(bc.equals(selected) && battery.getAvailability() > 0)
                return true;
        }
        return false;
    }



    @Override
    public void addCargo(Player player, int indexChosen, Point cargoHold) {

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
