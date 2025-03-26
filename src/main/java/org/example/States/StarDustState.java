package org.example.States;

import org.example.AdventureCard.StarDust;
import org.example.DataStructures.MutablePair;
import org.example.GameController;
import org.example.GameState;
import org.example.Player;

import java.util.List;


public class StarDustState extends GameState {

    public StarDustState(GameController gameController){
        super(gameController);
    }

    public void processStarDust(List<MutablePair<Player, Integer>> exposedConnectors) {
        StarDust card = (StarDust) gameController.getCurrentCard();
            for (int i = 0; i < exposedConnectors.size(); i++) {
                Player player = exposedConnectors.get(i).getKey();
                if (exposedConnectors.get(i).getValue() != (gameController.numExposedConnectors(player.getShip()))) {
                    throw new IllegalArgumentException("exposed connectors do not match");
                }
            }

            int exposedConnectorsIndex = 0;
            for (int i = gameController.getRanking().size() - 1; i >= 0 && exposedConnectorsIndex < exposedConnectors.size(); i--) {
                Player player = gameController.getRanking().get(i).getKey();
                int numExposedConnectors = gameController.numExposedConnectors(player.getShip());
                if (numExposedConnectors > 0) {
                    Player rightPlayer = exposedConnectors.get(exposedConnectorsIndex).getKey();
                    if (!rightPlayer.equals(player)) {
                        throw new IllegalArgumentException("players are not in reversed order");
                    }
                    exposedConnectorsIndex++;
                }
            }
            card.playCard(exposedConnectors, gameController.getRanking());
            gameController.setCurrentState(new WaitingCardState(gameController));
    }
}
