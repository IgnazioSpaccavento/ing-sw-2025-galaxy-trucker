package org.example.AdventureCard;

import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Player;
import org.example.Ship.Ship;

import java.util.*;

public class Sabotage extends AdventureCard{
    public Sabotage(){
    }

    public void playCard(List<MutablePair<Player, Integer>> ranking) {
        int minCrew = Integer.MAX_VALUE;
        Player playerMinCrew = null;

        for(MutablePair<Player, Integer> pair : ranking) {
            int numCrew = pair.getKey().getShip().getNumAstronaut();
            if(numCrew < minCrew){
                minCrew = numCrew;
                playerMinCrew = pair.getKey();
            }
        }

        Ship shipMinCrew = playerMinCrew.getShip();
        Component[][] shipMatrix = shipMinCrew.getMatrix();

        int rows = shipMatrix.length;
        int cols = shipMatrix[0].length;

        for(int attempt = 0; attempt < 3; attempt++){
            int col = playerMinCrew.rollDice() + playerMinCrew.rollDice();
            int row = playerMinCrew.rollDice() + playerMinCrew.rollDice();

            if(row < rows && col < cols){
                Component component = shipMatrix[row][col];
                if(!(component instanceof Empty) && !(component instanceof NotPlaceble)){
                    shipMinCrew.removeComponent(row, col);
                    return;
                }
            }
        }
    }
}