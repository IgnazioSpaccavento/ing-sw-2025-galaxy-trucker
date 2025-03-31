package org.example.States;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameState;
import org.example.Player;

import java.awt.*;
import java.util.List;

public class LandState extends GameState {
    AdventureCard card;
    public LandState(Game game, AdventureCard card){
        super(game);
        this.card = card;
    }
    /**
     * Handles a player's decision to land on the abandoned ship or pass.
     * If the player lands, the state advances to the next phase.
     * If the player passes, the turn moves to the next player.
     *
     * @param player The player making the decision
     * @param land True if the player chooses to land, false otherwise
     * @throws IllegalStateException If it's not the landing phase or not the player's turn
     */
    @Override
    public void chooseToLand(Player player, boolean land) {
        if(!phases.peek().equals("Land")){
            throw new IllegalStateException(player.getNickname() + " isn't the moment to land");
        }
        Player p = game.getRanking().get(currentPlayer).getKey();
        if(!p.equals(player)) {
            throw new IllegalStateException(player.getNickname() + " isn't your turn now");
        }
        if(land){
            phases.pop();
        }else{
            currentPlayer++;
        }

        card.nextState();
    }

    public boolean ready(){

    }

    @Override
    public void drawCard(Player player) {

    }

    @Override
    public void goBack(Player player) {

    }

    @Override
    public void finishAction(Player player) {

    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {

    }

    @Override
    public void chooseSingleEngine(Player player, SingleEngine singleEngine) {

    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {

    }

    @Override
    public void chooseBrownAlien(Player player, Cabine chosenCabine) {

    }

    @Override
    public void putComponent(Player player, int x, int y, int idComponent) {

    }

    @Override
    public void shiftClockWise90(Player player, int idComponent) {

    }

    @Override
    public void takeComponent(Player player, int idComponent) {

    }

    @Override
    public void bookComponent(Player player, int idComponent) {

    }

    @Override
    public void uncoverComponent(Player player, int idComponent) {

    }

    @Override
    public void pickDeck(Player player, int deckIndex) {

    }

    @Override
    public void useShield(Player player, Point coordinates) {

    }

    @Override
    public void selectSmooth(Player player, Point coordinates) {

    }

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {

    }

    @Override
    public void declareCannonPower(Player player) {

    }

    @Override
    public void declareEnginePower(Player player, List<Point> engine) {

    }

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {

    }

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {

    }

    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {

    }

    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {

    }

    @Override
    public void declareSingleCannon(Player player, SingleCannon cannon) {

    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {

    }

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {

    }



    @Override
    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {

    }

    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {

    }

    @Override
    public void addCargo(Player player, Color color, CargoHold c) {

    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {

    }

    @Override
    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {

    }

    @Override
    public void ready(Player player) {

    }

    @Override
    public void declarePurpleAlien(Player player, Cabine cabine) {

    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {

    }

    @Override
    public void chooseToAttack(Player player, boolean choice) {

    }

    @Override
    public void endCard(Player player) {

    }

}
