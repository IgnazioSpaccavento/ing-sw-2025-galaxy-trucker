package org.example.States.Smugglers;

import org.example.AdventureCard.Smugglers;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;

import java.awt.*;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class VictorySmugglersState extends SmugglersState {
    Game game;
    Smugglers card;
    List<Color> cargoToAdd;
    int currentPlayer;
    int lostDays;

    public VictorySmugglersState(Game game, Smugglers card, int currentPlayer, List<Color> cargoToAdd, int lostDays) {
        this.game = game;
        this.card = card;
        this.cargoToAdd = cargoToAdd;
        this.currentPlayer = currentPlayer;
        this.lostDays = lostDays;
    }

    @Override
    public void addCargo(Player player, int indexChosen, Point component) {
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");
        CargoHold cargoHold = (CargoHold) player.getShip().getComponent(component.x, component.y);
        if (cargoToAdd.get(indexChosen) == Color.RED && !cargoHold.getSpecial()) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select an available cargoHold");
        }
        if (cargoHold.getCargo().size() == cargoHold.getSize()) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select an available cargoHold");
        }
        cargoHold.addCargo(cargoHold.getSize(), cargoToAdd.get(indexChosen));
    }


    @Override
    public void removeCargo(Player player, Color color, Point component) {
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");
        CargoHold cargoHold = (CargoHold) player.getShip().getComponent(component.x, component.y);
        if (color == Color.RED && !cargoHold.getSpecial()) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select an available cargoHold");
        }
        if (cargoHold.getCargo().size() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select the correct cargoHold");
        }
        cargoHold.removeCargo(cargoHold.getNumOfCargoByColor(color));
    }

    @Override
    public void endState(Player player) {
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");
        int newPosition = game.getRanking().get(currentPlayer).getValue() - lostDays;
        for(int i = currentPlayer + 1; i < game.getRanking().size(); i++){
            if(game.getRanking().get(i).getValue() >= newPosition){
                newPosition--;
            }
            else{
                break;
            }
        }
        game.getRanking().get(currentPlayer).setValue(newPosition);
        Collections.sort(game.getRanking(), Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
        card.endCard();
    }

    @Override
    public void addCargo(Player player, Color color, Point component) {

    }

    @Override
    public void throwDices(Player player) {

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
    public void pass(Player player) {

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
    public void activate(Player player, Point coordinates) {

    }
}
