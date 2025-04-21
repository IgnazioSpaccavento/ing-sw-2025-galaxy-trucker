package org.example.Controller.Client;

import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.*;

import java.awt.*;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;



public interface RemoteController extends Remote{
    void drawCard(Player player) throws RemoteException;

//    void activate(Player player, BatteryComponent battery) ;
//    void addAstronaut(Player player, Cabine cabin) throws RemoteException;
//    void addBattery(Player player, BatteryComponent battery) throws RemoteException;
//    void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) throws RemoteException;
//    void addCargo(Player player, Color color, CargoHold cabin) throws RemoteException;
//    void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) throws RemoteException;
//    void bookComponent(Player player, int idComponent) throws RemoteException;
//    void chooseBrownAlien(Player player, Cabine chosenCabine) throws RemoteException;
//    void chooseCabine(Player player, Cabine cabine, int chosen) throws RemoteException;
//    void chooseCabineComponent(Player player, Cabine cabine, int astros) throws RemoteException;
//    void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) throws RemoteException;
//    void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) throws RemoteException;
//    void chooseCargoToAdd(Player player, Color cargo) throws RemoteException;
//    void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) throws RemoteException;
//    void chooseEngineComponent(Player player, List<Point> engines) throws RemoteException;
//    void choosePlanet(Player player, int indexOfPlanet) throws RemoteException;
//    void chooseToAttack(Player player, boolean choice) throws RemoteException;
//    void declareCabines(Player player, List<Point> hitCabin) throws RemoteException;
//    void declareCannonPower(Player player) throws RemoteException;
//    void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) throws RemoteException;
//    void declareEnginePower(Player player, List<Point> engine) throws RemoteException;
//    void declarePurpleAlien(Player player, Cabine cabine) throws RemoteException;
//    void declareSingleCannon(Player player, SingleCannon cannon) throws RemoteException;
//    void drawCard(Player player) throws RemoteException;
//    void endState(Player player) throws RemoteException;
//    void finishAction(Player player) throws RemoteException;
//    void goBack(Player player) throws RemoteException;
//    void land(Player player) throws RemoteException;
//    void landOnStation(Player player, boolean land) throws RemoteException;
//    void landToShip(Player player, boolean land) throws RemoteException;
//    void pass(Player player) throws RemoteException;
//    void pickDeck(Player player, int deckIndex) throws RemoteException;
//    void putComponent(Player player, int x, int y, int idComponent) throws RemoteException;
//    void ready(Player player) throws RemoteException;
//    void removeAstronaut(Player player, Cabine cabine) throws RemoteException;
//    void removeBattery(Player player, BatteryComponent battery) throws RemoteException;
//    void removeCargo(Player player, Color color, CargoHold cargoHold) throws RemoteException;
//    void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) throws RemoteException;
//    void shiftClockWise90(Player player, int idComponent) throws RemoteException;
//    void takeComponent(Player player, int idComponent) throws RemoteException;
//    void throwDices(Player player) throws RemoteException;
//    void uncoverComponent(Player player, int idComponent) throws RemoteException;
//    void completedShip(Player player) throws RemoteException;
}
