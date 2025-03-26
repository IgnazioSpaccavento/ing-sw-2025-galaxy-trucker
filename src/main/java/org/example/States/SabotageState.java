package org.example.States;

import org.example.AdventureCard.Sabotage;
import org.example.Components.Empty;
import org.example.Components.NotPlaceble;
import org.example.GameController;
import org.example.GameState;
import org.example.Player;

import java.awt.*;
import java.util.List;

public class SabotageState extends GameState {

    public SabotageState(GameController gameController) {
        super(gameController);
    }

    @Override
    public void processSabotage(List<Integer> crew, int indexOfPlayer, List<Point> attempts) {
        Sabotage card = (Sabotage) gameController.getCurrentCard();
        gameController.checkCrewComponent(crew);
        if (!gameController.checkShipMinCrew(indexOfPlayer)) {
            throw new IllegalArgumentException("not player with minimum crew");
        }

        if (attempts.size() > 3) {
            throw new IllegalArgumentException("too many attempts");
        }
        Player player = gameController.getRanking().get(indexOfPlayer).getKey();
        for (int i = 0; i < attempts.size(); i++) {
            Point attempt = attempts.get(i);
            int row = attempt.x;
            int col = attempt.y;

            if (!(player.getShip().getComponent(row, col) instanceof Empty) && !(player.getShip().getComponent(row, col) instanceof NotPlaceble)) {
                throw new IllegalArgumentException("attempt " + (i + 1) + " is already sabotage");
            }
        }

        int row = attempts.get(attempts.size() - 1).x;
        int col = attempts.get(attempts.size() - 1).y;

        card.playCard(player, row, col);
        gameController.setCurrentState(new WaitingCardState(gameController));

    }
}
