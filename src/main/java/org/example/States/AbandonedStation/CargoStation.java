package org.example.States.AbandonedStation;

import org.example.AdventureCard.AbandonedStation;
import org.example.Components.*;
import org.example.Game;
import org.example.Player;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * In this State, the player can perform actions on the Cargo Holds (removing, redistributing, adding cargos)
 */
public class CargoStation extends AbandonedStationState {
    private Game game;
    private AbandonedStation card;
    private List<Color> availableCargos;
    private List<Color> chosenCargosList;
    private int landingPlayer;

    public CargoStation(Game game, AbandonedStation card, List<Color> availableCargos){
        this.game = game;
        this.card = card;
        this.availableCargos = availableCargos;
        this.chosenCargosList = new ArrayList<>();
        this.landingPlayer = getLandingPlayer();
    }

    @Override
    public void ready(Player player) {
        if(!allowedToChoose(player, landingPlayer))
            throw new IllegalStateException("Not your turn!");

        game.stepBack(player, card.getLostDays());
        card.nextState();
    }

    @Override
    public void addCargo(Player player, int indexChosenCargo, CargoHold c) {
        if(!allowedToChoose(player, landingPlayer))
            throw new IllegalStateException("Not your turn!");

        if(availableCargos.get(indexChosenCargo) != null){
            Color chosenCargo = availableCargos.get(indexChosenCargo);

            if(chosenCargo != Color.RED && c.getAvailableSpace() > 0){
                c.addCargo(indexChosenCargo, chosenCargo);
                availableCargos.add(indexChosenCargo, null);
                chosenCargosList.add(chosenCargo);
            }
            else if(chosenCargo == Color.RED && c.getSpecial() && c.getAvailableSpace() > 0){
                c.addCargo(indexChosenCargo, chosenCargo);
                availableCargos.add(indexChosenCargo, null);
                chosenCargosList.add(chosenCargo);
            }
            else System.out.println("Try again!");
        }

    }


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
        Color temp = chosenCargo2;
        cargoHold2.addCargo(indexCargo2, chosenCargo1);
        cargoHold1.addCargo(indexCargo1, chosenCargo2);
    }





    /// NOT IMPLEMENTED /////////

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
    public void chooseSingleEngine(Player player, SingleEngine singleEngine) {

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
    public void declareSingleCannon(Player player, SingleCannon cannon) {

    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {

    }

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {

    }

    @Override
    public void declarePurpleAlien(Player player, Cabine cabine) {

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
    public void pass(Player player) {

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
    public void removeBattery(Player player, BatteryComponent battery) {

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
    public void useShield(Player player, Point coordinates) {

    }
}
