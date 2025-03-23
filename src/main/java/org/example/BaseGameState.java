package org.example;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.DataStructures.MutablePair;

import java.awt.Point;
import java.awt.Color;
import java.util.List;

// Classe base per implementare il comportamento predefinito (lancio di eccezioni)
public abstract class BaseGameState implements GameState {
    protected GameController gameController;

    public BaseGameState(GameController gameController) {
        this.gameController = gameController;
    }

    // Implementazione predefinita: lanciare un'eccezione per operazioni non supportate
    @Override
    public void processAbandonedShip(List<Integer> choices, List<List<MutablePair<Point, Integer>>> cabineRemoved) {
        throw new UnsupportedOperationException("Operation not supported in current state");
    }

    @Override
    public void processAbandonedStation(List<Boolean> choices, List<List<Point>> selectedCabines, List<List<Integer>> removedAstronautFromCabine, List<List<Point>> selectedCargoHoldComponent, List<List<List<Color>>> cargoForEachHold) {
        throw new UnsupportedOperationException("Operation not supported in current state");
    }

    @Override
    public void processCombatZoneOne(List<Integer> crew, int playerMinCrew) {
        throw new UnsupportedOperationException("Operation not supported in current state");
    }

    @Override
    public void processCombatZoneOneWithCannons(int playerMinCannonPower, List<List<Point>> cannons, List<List<MutablePair<Point, Integer>>> batteries) {
        throw new UnsupportedOperationException("Operation not supported in current state");
    }

    @Override
    public void processCombatZoneTwoWithAstronaut(int playerMinEnginePower, List<List<Point>> engine, List<List<MutablePair<Point, Integer>>> batteries, List<MutablePair<Point, Integer>> astronauts) {
        throw new UnsupportedOperationException("Operation not supported in current state");
    }

    @Override
    public void processCombatZoneTwoWithCargo(int playerMinEnginePower, List<List<Point>> engine, List<List<MutablePair<Point, Integer>>> batteries, List<MutablePair<Point, List<Color>>> cargo) {
        throw new UnsupportedOperationException("Operation not supported in current state");
    }

    @Override
    public void processEpidemic(List<MutablePair<Player, List<Point>>> hitCabin) {
        throw new UnsupportedOperationException("Operation not supported in current state");
    }

    @Override
    public void processOpenSpace(List<MutablePair<Player, List<Point>>> selectedEngines, List<MutablePair<Player, List<MutablePair<Point, Integer>>>> selectedBatteryComponent, List<Integer> usedBatteries, List<List<MutablePair<Point, Integer>>> batteryExtracted){
        throw new UnsupportedOperationException("Operation not supported in current state");
    }

    @Override
    public List<Player> processPirates(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<Boolean> choices) {
        throw new UnsupportedOperationException("Operation not supported in current state");
    }

    @Override
    public void processPlanets(List<MutablePair<Integer, Integer>> choices, List<List<MutablePair<Point, List<Color>>>> cargoHold) {
        throw new UnsupportedOperationException("Operation not supported in current state");
    }

    @Override
    public void processSabotage(List<Integer> crew, int indexOfPlayer, List<Point> attempts) {
        throw new UnsupportedOperationException("Operation not supported in current state");
    }

    @Override
    public void processStarDust(List<MutablePair<Player, Integer>> exposedConnectors) {
        throw new UnsupportedOperationException("Operation not supported in current state");
    }

    @Override
    public void processCannonFire(List<CannonFire> cannonFires, List<Integer> dices, List<List<List<Point>>> lostComponents, List<List<MutablePair<Point, Point>>> shieldUsed, List<Player> players) {
        throw new UnsupportedOperationException("Operation not supported in current state");
    }

    @Override
    public void processSmugglers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, List<Color>>>> cargo, List<List<MutablePair<Point, Integer>>> batteries_cargo, List<Boolean> choices) {
        throw new UnsupportedOperationException("Operation not supported in current state");
    }

    @Override
    public void processSlavers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, Integer>>> astronauts, List<Boolean> choices) {
        throw new UnsupportedOperationException("Operation not supported in current state");
    }
}