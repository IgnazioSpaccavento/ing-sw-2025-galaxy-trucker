package org.example;

import org.example.AdventureCard.*;
import org.example.DataStructures.MutablePair;

import java.awt.Point;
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

    // Implementa gli altri metodi che delegano ai rispettivi stati specifici
    // Esempio per CombatZone
    @Override
    public void processCombatZoneOne(List<Integer> crew, int playerMinCrew) {
        if (gameController.getCurrentCard() instanceof CombatZone) {
            gameController.setCurrentState(new CombatZoneState(gameController));
            gameController.processCombatZoneOne(crew, playerMinCrew);
        } else {
            throw new IllegalStateException("Current card is not CombatZone");
        }
    }

    // Puoi implementare tutti gli altri metodi in modo simile, verificando
    // il tipo di carta e cambiando in uno stato appropriato
}