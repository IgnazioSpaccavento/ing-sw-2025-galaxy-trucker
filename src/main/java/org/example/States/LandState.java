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
    Game game;
    AdventureCard card;
    List<Integer> enoughAstroPlayers;
    int currentPlayerIndex;

    /*
    - trovare un modo per sapere se colui che chiama i metodi è quello che ha deciso di atterrare
    -
     */

    /// CONSTRUCTOR: ////////////////////////////////////////////////
    public LandState(Game game, AdventureCard card, List<Integer> enoughAstroPlayers){
        super(game);
        this.card = card;
        this.enoughAstroPlayers = enoughAstroPlayers;
        for(int i = 0; i < game.getRanking().size(); i++) {
            if (enoughAstroPlayers.get(i) == 0) {
                currentPlayerIndex++;
            }
            else break;
        }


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
    public void land(Player player) {
        // is it your turn?
        if(!allowedToChoose(player, currentPlayerIndex))
            throw new IllegalStateException(player.getNickname() + " isn't your turn now");

        if(land){
            card.nextState();
            card.playerWhoChose(currentPlayerIndex);
        }
        else {
            System.out.println(player.getNickname() + " didn't land!");
            currentPlayerIndex++;
        }
    }

    @Override
    public void pass(Player player) {

    }


    @Override
    public void ready(Player player){

    }

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {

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
    public void chooseCabine(Player player, Cabine cabine, int chosen) {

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
    public void addCargo(Player player, int indexChosen, CargoHold c) {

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
    public void declareSingleCannon(Player player, SingleCannon cannon) {

    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {

    }


    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {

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
