package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.Components.*;
import org.example.EnumerationType.ConnectionType;

import java.util.*;

public class StarDust extends AdventureCard {


    public StarDust() {

    }

    public void playCard(List<MutablePair<Player, Integer>> ranking) {
        Stack<Integer> playersWhoMoveBack = new Stack<>();

        // ordino i giocatori in ordine inverso di rotta
        for (int i = 0; i < ranking.size(); i++) {
            Player player = ranking.get(i).getKey();
            int exposedConnectors = numExposedConnectors(player.getShip());
            if (exposedConnectors > 0) {
                playersWhoMoveBack.push(i);
            }
        }

        stepBack(playersWhoMoveBack, ranking);
    }

    private int numExposedConnectors(Ship ship) {
        int exposedComp = 0;
        Component[][] shipMatrix = ship.getMatrix();

        int rows = shipMatrix.length;
        int cols = shipMatrix[0].length;

        for (int r = 1; r < rows-1; r++) {
            for (int c = 1; c < cols -1; c++) {

                Component comp = shipMatrix[r][c];

                if (comp instanceof Empty || comp instanceof NotPlaceble) {
                    if(!(shipMatrix[r][c+1] instanceof Empty) && !(shipMatrix[r][c+1] instanceof NotPlaceble)) {
                        if(shipMatrix[r][c+1].getRight() == ConnectionType.SINGLE || shipMatrix[r][c+1].getRight() == ConnectionType.DOUBLE || shipMatrix[r][c+1].getRight() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                    if(!(shipMatrix[r][c-1] instanceof Empty) && !(shipMatrix[r][c-1] instanceof NotPlaceble)) {
                        if(shipMatrix[r][c-1].getLeft() == ConnectionType.SINGLE || shipMatrix[r][c-1].getLeft() == ConnectionType.DOUBLE || shipMatrix[r][c-1].getLeft() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                    if(!(shipMatrix[r+1][c] instanceof Empty) && !(shipMatrix[r+1][c] instanceof NotPlaceble)) {
                        if(shipMatrix[r+1][c].getFront() == ConnectionType.SINGLE || shipMatrix[r+1][c].getFront() == ConnectionType.DOUBLE || shipMatrix[r+1][c].getFront() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                    if(!(shipMatrix[r-1][c] instanceof Empty) && !(shipMatrix[r-1][c] instanceof NotPlaceble)) {
                        if(shipMatrix[r-1][c].getBack() == ConnectionType.SINGLE || shipMatrix[r-1][c].getBack() == ConnectionType.DOUBLE || shipMatrix[r-1][c].getBack() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                }
            }
        }
        return exposedComp;
    }

    public void stepBack(Stack<Integer> players, List<MutablePair<Player, Integer>> ranking) {
        while (!players.isEmpty()) {
            Integer p = players.pop();
            Player player = ranking.get(p).getKey();
            int exposedConnectors = numExposedConnectors(player.getShip());
            int newPosition = ranking.get(p).getValue() - exposedConnectors;

            for (int i = p + 1; i < ranking.size(); i++) {
                if (ranking.get(i).getValue() >= newPosition) {
                    newPosition--;
                } else {
                    break;
                }
            }
            ranking.get(p).setValue(newPosition);
        }
        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
    }

}