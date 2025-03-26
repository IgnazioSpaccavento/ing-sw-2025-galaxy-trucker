package org.example.States;

import org.example.AdventureCard.AbandonedShip;
import org.example.DataStructures.MutablePair;
import org.example.GameController;
import org.example.GameState;
import org.example.Player;

import java.awt.Point;
import java.util.List;

public class AbandonedShipState extends GameState {

    GameController gameController;

    public AbandonedShipState(GameController gameController) {
        this.gameController = gameController;
    }

    public void processAbandonedShip(List<Integer> choices, List<List<MutablePair<Point, Integer>>> cabineRemoved) {
        AbandonedShip card = (AbandonedShip) gameController.getCurrentCard();
        int necessaryNumAstronaut = card.getNumNeededAstronaut();

        for (int i = 0; i < choices.size(); i++) {
            Player p = gameController.getRanking().get(i).getKey();
            if (choices.get(i) == -1) {
                break;
            }
            if (choices.get(i) == 1 && gameController.checkAstronaut(i, cabineRemoved.get(i))) {
                card.playCard(gameController.getRanking(), i, cabineRemoved.get(i));
                break;
            }
        }

        // Una volta completata l'azione, torna allo stato di attesa
        gameController.setCurrentState(new WaitingCardState(gameController));
    }
}