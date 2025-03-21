package org.example;

import org.example.AdventureCard.Smugglers;
import org.example.DataStructures.MutablePair;

import java.awt.Point;
import java.awt.Color;
import java.util.List;


public class SmugglersState extends BaseGameState {

    public SmugglersState(GameController gameController) {
        super(gameController);
    }

    @Override
    public void processSmugglers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, List<Color>>>> cargo, List<MutablePair<Point, Integer>> batteries_cargo, List<Boolean> choices) {
        Smugglers card = (Smugglers) gameController.getCurrentCard();
        boolean defeat = false;
        for (int i = 0; i < cannons.size() && !defeat; i++) {
            double cannonPower = gameController.checkCannonStrength(i, cannons.get(i).getKey(), cannons.get(i).getValue());
            if (cannonPower > card.getCannonStrength() && choices.get(i)) {
                gameController.checkAddCargo(i, cargo.get(i));
                card.playCard(i, 1, cannons.get(i).getValue(), cargo.get(i), batteries_cargo, gameController.getRanking());
                defeat = true;
            } else if (cannonPower < card.getCannonStrength()) {
                gameController.checkBatteries(i, batteries_cargo);
                gameController.checkRemovedCargo(i, cargo.get(i));
                card.playCard(i, 0, cannons.get(i).getValue(), cargo.get(i), batteries_cargo, gameController.getRanking());
            }
        }
        gameController.setCurrentState(new WaitingCardState(gameController));
    }
}
