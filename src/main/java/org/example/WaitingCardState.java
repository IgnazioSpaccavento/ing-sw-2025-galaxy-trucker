package org.example;

import org.example.AdventureCard.*;
import org.example.DataStructures.MutablePair;

import java.awt.*;
import java.util.List;

public class WaitingCardState extends BaseGameState {

    public WaitingCardState(GameController gameController) {
        super(gameController);
    }

    @Override
    public void processAbandonedShip(List<Integer> choices, List<List<MutablePair<Point, Integer>>> cabineRemoved) {
        // Verifica che la carta corrente sia del tipo corretto
        if (gameController.getCurrentCard() instanceof AbandonedShip) {
            gameController.setCurrentState(new AbandonedShipState(gameController));
            gameController.processAbandonedShip(choices, cabineRemoved);
        } else {
            throw new IllegalStateException("Current card is not AbandonedShip");
        }
    }

    @Override
    public void processCombatZoneOne(List<Integer> crew, int playerMinCrew) {
        if (gameController.getCurrentCard() instanceof CombatZone) {
            gameController.setCurrentState(new CombatZoneState(gameController));
            gameController.processCombatZoneOne(crew, playerMinCrew);
        } else {
            throw new IllegalStateException("Current card is not CombatZone");
        }
    }

    @Override
    public void processSmugglers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, List<Color>>>> cargo, List<MutablePair<Point, Integer>> batteries_cargo, List<Boolean> choices) {
        if (gameController.getCurrentCard() instanceof Smugglers) {
            gameController.setCurrentState(new CombatZoneState(gameController));
            gameController.processSmugglers(cannons, cargo, batteries_cargo, choices);
        } else {
            throw new IllegalStateException("Current card is not CombatZone");
        }
    }

    // aggiungere altri metodi
}