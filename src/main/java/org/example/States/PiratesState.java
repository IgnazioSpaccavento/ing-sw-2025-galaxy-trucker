package org.example.States;

import org.example.AdventureCard.Pirates;
import org.example.DataStructures.MutablePair;
import org.example.GameController;
import org.example.GameState;
import org.example.Player;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class PiratesState extends GameState {

    public PiratesState(GameController gameController) {
        super(gameController);
    }

    @Override
    public List<Player> processPirates(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<Boolean> choices) {
        Pirates card = (Pirates) gameController.getCurrentCard();
        boolean defeat = false;
        List<Player> defeated = new ArrayList<Player>();
        for (int i = 0; i < cannons.size() && !defeat; i++) {
            double cannonPower = gameController.checkCannonStrength(i, cannons.get(i).getKey(), cannons.get(i).getValue());
            if (cannonPower > card.getCannonStrength()) {
                defeat = true;
                if (choices.get(i)) {
                    card.playCard(i, 1, cannons.get(i).getValue(), gameController.getRanking());
                }
                else {
                    card.playCard(i, -1, cannons.get(i).getValue(), gameController.getRanking());
                }
            } else if (cannonPower < card.getCannonStrength()) {
                card.playCard(i, 0, cannons.get(i).getValue(), gameController.getRanking());
                defeated.add(gameController.getRanking().get(i).getKey());
            }
        }
        return defeated;
    }
}
