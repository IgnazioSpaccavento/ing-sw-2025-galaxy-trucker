package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameController;
import org.example.Player;

import java.util.*;

public class StarDust extends AdventureCard {


    public StarDust() {
    }


    public void stepBack(List<MutablePair<Player, Integer>> exposedConnectors, List<MutablePair<Player, Integer>> ranking) {
        for (int i = 0; i < exposedConnectors.size(); i++) {
            Player player = exposedConnectors.get(i).getKey();
            int newPosition = 0, indexOfPlayer = -1;
            for (int j = 0; j < ranking.size(); j++) {
                if (ranking.get(j).getKey().equals(player)) {
                    newPosition = ranking.get(i).getValue() - exposedConnectors.get(i).getValue();
                    indexOfPlayer = j;
                    break;
                }
            }
            for (int j = indexOfPlayer + 1; j < ranking.size(); j++) {
                if (ranking.get(j).getValue() >= newPosition) {
                    newPosition--;
                } else {
                    break;
                }
            }
            ranking.get(indexOfPlayer).setValue(newPosition);
        }
        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
    }

    @Override
    public void playCard(Game game) {

    }

    @Override
    public void nextState() {

    }

    @Override
    public void playerWhoChose(int playerWhoChose) {

    }

    @Override
    public void endCard() {

    }

    @Override
    public void stepBack(Player player) {

    }
}