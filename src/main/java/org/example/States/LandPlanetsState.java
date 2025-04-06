package org.example.States;

import org.example.Components.*;
import org.example.Game;
import org.example.GameState;
import org.example.Player;

import java.awt.*;
import java.util.List;

public class LandPlanetsState extends GameState {

    public LandPlanetsState(Game game) {
        super(game);
    }

    public void addCargo(Player player, int indexChosen, CargoHold c){}

    public void bookComponent(Player player, int idComponent){}

    public void chooseBrownAlien(Player player, Cabine chosenCabine){}
    public void chooseCabine(Player player, Cabine cabine, int chosen){}
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent){}
    public void choosePlanet(Player player, int indexOfPlanet){}
    public void chooseSingleEngine(Player player, SingleEngine singleEngine){}
    public void chooseToAttack(Player player, boolean choice){}

    public void drawCard(Player player){}
    public void declareCannonPower(Player player){}
    public void declareEnginePower(Player player, java.util.List<Point> engine){}
    public void declareSingleCannon(Player player, SingleCannon cannon){}
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery){}
    public void declareCabines(Player player, List<Point> hitCabin){}
    public void declarePurpleAlien(Player player, Cabine cabine){}

    public void endCard(Player player){}

    public void finishAction(Player player){}

    public void goBack(Player player){}

    public void land(Player player){}

    public void pass(Player player){}
    public void pickDeck(Player player, int deckIndex){}
    public void putComponent(Player player, int x, int y, int idComponent){}

    public void ready(Player player){}
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2){}
    public void removeAstronaut(Player player, Cabine cabine){}
    public void removeBattery(Player player, BatteryComponent battery){}

    public void shiftClockWise90(Player player, int idComponent){}
    public void selectSmooth(Player player, Point coordinates){}

    public void takeComponent(Player player, int idComponent){}

    public void uncoverComponent(Player player, int idComponent){}
    public void useShield(Player player, Point coordinates){}
}
