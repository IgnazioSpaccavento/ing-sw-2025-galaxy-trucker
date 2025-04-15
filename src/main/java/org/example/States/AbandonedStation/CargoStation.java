package org.example.States.AbandonedStation;

import org.example.AdventureCard.AbandonedStation;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * In this State, the player can perform actions on the Cargo Holds (removing, redistributing, adding cargos)
 */
public class CargoStation extends AbandonedStationState {
    private AbandonedStation card;
    private List<Color> availableCargos;
    private List<Color> chosenCargosList;
    private int landingPlayer;

    public CargoStation(Game game, AbandonedStation card, List<Color> availableCargos){
        super(game);
        this.card = card;
        this.availableCargos = availableCargos;
        this.chosenCargosList = new ArrayList<>();
        this.landingPlayer = getLandingPlayer();
    }

    @Override
    public void ready(Player player) {
        /*if(!allowedToChoose(player, landingPlayer))
            throw new IllegalStateException("Not your turn!");
        */
        game.stepBack(player, card.getLostDays());
        card.nextState();
    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}


    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {
        if(!allowedToChoose(player, landingPlayer))
            throw new IllegalStateException("Not your turn!");

        // Removal:
        if(cargoHold1.equals(cargoHold2))
            cargoHold1.removeCargo(indexCargo1);

        // Redistribution:
        Color chosenCargo1 = cargoHold1.getCargo(indexCargo1);
        Color chosenCargo2 = cargoHold2.getCargo(indexCargo2);
        cargoHold2.addCargo(chosenCargo1);
        cargoHold1.addCargo(chosenCargo2);
    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        if(!allowedToChoose(player, landingPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if (color.equals(Color.RED) && !cargoHold.getSpecial()) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cargoHold");
        }
        if (cargoHold.getCargo().size() == cargoHold.getSize()) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select an available cargoHold");
        }
        if (!availableCargos.contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct color");
        }
        cargoHold.addCargo(color);
        availableCargos.remove(color);
    }


    /// NOT IMPLEMENTED /////////

    @Override
    public void bookComponent(Player player, int idComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {throw new IllegalStateException("Wrong State");}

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
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent batteryComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishAction(Player player) {throw new IllegalStateException("Wrong State");}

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
    public void pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y, int idComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void shiftClockWise90(Player player, int idComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeComponent(Player player, int idComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void uncoverComponent(Player player, int idComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void endState(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}
}
