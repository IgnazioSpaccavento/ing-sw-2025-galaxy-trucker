package org.example;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.DataStructures.MutablePair;

import java.awt.Point;
import java.util.List;
import java.awt.Color;


public interface GameState {
    void processAbandonedShip(List<Integer> choices, List<List<MutablePair<Point, Integer>>> cabineRemoved);
    void processAbandonedStation(List<Boolean> choices, List<List<Point>> selectedCabines, List<List<Integer>> removedAstronautFromCabine, List<List<Point>> selectedCargoHoldComponent, List<List<List<Color>>> cargoForEachHold);
    void processCombatZoneOne(List<Integer> crew, int playerMinCrew);
    void processCombatZoneOneWithCannons(int playerMinCannonPower, List<List<Point>> cannons, List<List<MutablePair<Point, Integer>>> batteries);
    void processCombatZoneTwoWithAstronaut(int playerMinEnginePower, List<List<Point>> engine, List<List<MutablePair<Point, Integer>>> batteries, List<MutablePair<Point, Integer>> astronauts);
    void processCombatZoneTwoWithCargo(int playerMinEnginePower, List<List<Point>> engine, List<List<MutablePair<Point, Integer>>> batteries, List<MutablePair<Point, List<Color>>> cargo);
    void processEpidemic(List<MutablePair<Player, List<Point>>> hitCabin);
    void processOpenSpace(List<MutablePair<Player, List<Point>>> selectedEngines, List<MutablePair<Player, List<MutablePair<Point, Integer>>>> selectedBatteryComponent, List<Integer> usedBatteries, List<List<MutablePair<Point, Integer>>> batteryExtracted);
    List<Player> processPirates(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<Boolean> choices);
    void processPlanets(List<MutablePair<Integer, Integer>> choices, List<List<MutablePair<Point, List<Color>>>> cargoHold);
    void processSabotage(List<Integer> crew, int indexOfPlayer, List<Point> attempts);
    void processStarDust(List<MutablePair<Player, Integer>> exposedConnectors);
    void processCannonFire(List<CannonFire> cannonFires, List<Integer> dices, List<List<List<Point>>> lostComponents, List<List<MutablePair<Point, Point>>> shieldUsed, List<Player> players);
    void processSmugglers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, List<Color>>>> cargo, List<List<MutablePair<Point, Integer>>> batteries_cargo, List<Boolean> choices);
    void processSlavers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, Integer>>> astronauts, List<Boolean> choices);
}