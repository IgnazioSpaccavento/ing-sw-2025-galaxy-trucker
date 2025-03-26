package org.example.States;

import org.example.AdventureCard.Slavers;
import org.example.DataStructures.MutablePair;
import org.example.GameController;
import org.example.GameState;

import java.awt.Point;
import java.util.List;

public class SlaversState extends GameState {

    public SlaversState(GameController gameController) {
        super(gameController);
    }

    @Override
    public void processSlavers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, Integer>>> astronauts, List<Boolean> choices) {
        Slavers card = (Slavers) gameController.getCurrentCard();
        boolean defeat = false;
        for (int i = 0; i < cannons.size() && !defeat; i++) {
            double cannonPower = gameController.checkCannonStrength(i, cannons.get(i).getKey(), cannons.get(i).getValue());
            if (cannonPower > card.getCannonStrength() && gameController.checkAstronaut(i, astronauts.get(i))) {
                defeat = true;
                if (choices.get(i)) {
                    card.playCard(i, 1, cannons.get(i).getValue(), astronauts.get(i), gameController.getRanking());
                } else {
                    card.playCard(i, -1, cannons.get(i).getValue(), astronauts.get(i), gameController.getRanking());
                }
            } else if (cannonPower < card.getCannonStrength()) {
                card.playCard(i, 0, cannons.get(i).getValue(), astronauts.get(i), gameController.getRanking());
            }
        }
        gameController.setCurrentState(new WaitingCardState(gameController));
    }
}
