package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ComponentType;
import org.example.Player;
import java.util.List;

public class OpenSpace extends AdventureCard{

    public void playCard(List<MutablePair<Player, Integer>> ranking) {
        Player leader = ranking.getFirst().getKey();
        for (MutablePair<Player, Integer> pair : ranking) {
            int numSingleEngine = pair.getKey().getShip().findComponentByType(ComponentType.SINGLEENGINE).size();
            int numDoubleEngine = pair.getKey().getShip().findComponentByType(ComponentType.DOUBLEENGINE).size();
            int usedBatteries = 0; // a 0 perchè altrimenti dà errore

            /*
            Ask the player how many batteries he wants to use
            usable batteries <= numDoubleEngine
             */
            for (int i = 0; i < numSingleEngine + usedBatteries; i++) {
                pair.setValue(pair.getValue() + 1);
                for (MutablePair<Player, Integer> playerIntegerMutablePair : ranking) {
                    if (!pair.getKey().equals(leader) && !pair.getKey().equals(ranking.get(i).getKey()) && pair.getValue().equals(ranking.get(i).getValue()))
                        pair.setValue(pair.getValue() + 1);
                    else if (pair.getKey().equals(leader) && !pair.getKey().equals(ranking.get(i).getKey()) && pair.getValue().equals(ranking.get(i).getValue())) {
                        pair.setValue(pair.getValue() + 1);
                        /* se il leader supera un giocatore, vuol dire che quest'ultimo è stato doppiato
                            ESPELLIDALGIOCO(ranking.get(j).getKey()) */
                    }
                }
            }
        }
    }
}
