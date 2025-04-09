package org.example.States.Planets;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;

import org.example.AdventureCard.Planets;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;

public class LandPlanet extends PlanetsState {
    int currentPlayer;
    List<Player> passPlayer;

    public LandPlanet(Game game, Planets card) {
        super(game, card);
        currentPlayer = 0;
        passPlayer = new ArrayList<>();
        choices = new HashMap<>();
    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        if(!allowedToChoose(player, currentPlayer)){
            throw new IllegalArgumentException(player.getNickname() + " is not your turn.");
        }
        if(choices.containsKey(player)) {
            throw new IllegalArgumentException(player.getNickname() + " is already in a planet.");
        }
        if(choices.containsValue(indexOfPlanet)){
            throw new IllegalArgumentException(player.getNickname() + " this planet is already chosen.");
        }
        choices.put(player, indexOfPlanet);
    }

    @Override
    public void ready(Player player) {
        if(passPlayer.contains(player)) {
            throw new IllegalArgumentException(player.getNickname() + " has already passed.");
        }

        if(!allowedToChoose(player, currentPlayer)){
            throw new IllegalArgumentException(player.getNickname() + " is not your turn.");
        }

        if(!choices.containsKey(player)) {
            throw new IllegalArgumentException(player.getNickname() + " must choose a planet first.");
        }
        
        moveToNextPlayer();

        if(currentPlayer == game.getRanking().size()) {
            setPlanetCargoState();
        }
    }

    @Override
    public void pass(Player player) {
        int playerIndex = game.getPlayerIndex(player);

        if(playerIndex < currentPlayer) {
            throw new IllegalArgumentException(player.getNickname() + ", you have already choose.");
        }

        choices.remove(player);

        if(passPlayer.contains(player)) {
            throw new IllegalArgumentException(player.getNickname() + ", you have already passed.");
        }

        passPlayer.add(player);

        if(allowedToChoose(player, currentPlayer)) {
            moveToNextPlayer();
        }

        if (currentPlayer == game.getRanking().size()) {
            setPlanetCargoState();
        }
    }

    private void setPlanetCargoState(){
        PlanetCargo planetCargo = new PlanetCargo(game, card);
        planetCargo.setChoices(choices);
        Deque<PlanetsState> phases = card.getPhases();
        phases.addFirst(planetCargo);
        card.setPhases(phases);
        card.nextState();
    }

    private void moveToNextPlayer() {
        do {
            currentPlayer++;
            if(currentPlayer == game.getRanking().size()) {
                break;
            }
        } while (passPlayer.contains(game.getRanking().get(currentPlayer).getKey()));
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {

    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {

    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void addCargo(Player player, int indexChosen, CargoHold cargoHold) {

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
    public void chooseToAttack(Player player, boolean choice) {

    }

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {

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
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {

    }

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {

    }

    @Override
    public void drawCard(Player player) {

    }

    @Override
    public void endCard(Player player) {

    }

    @Override
    public void endState(Player player) {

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
    public void removeAstronaut(Player player, Cabine cabine) {

    }

    @Override
    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {

    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {

    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {

    }

    @Override
    public void selectSmooth(Player player, Point coordinates) {

    }

    @Override
    public void shiftClockWise90(Player player, int idComponent) {

    }

    @Override
    public void takeComponent(Player player, int idComponent) {

    }

    @Override
    public void throwDices(Player player) {

    }

    @Override
    public void uncoverComponent(Player player, int idComponent) {

    }
}
