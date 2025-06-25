package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.example.States.DrawCardState;
import org.example.States.NoActionState;
import org.example.States.StarDustState;

import javax.print.attribute.standard.PrintQuality;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StarDust extends AdventureCard {

    HashMap<Integer, Integer> retroFront;

    public StarDust(int id, int level) {
        super(id, level);
        retroFront = new HashMap<>();
    }

    @Override
    public void playCard(Game game) {
        this.game = game;

        game.setNewGameState(new StarDustState(game, this));

        for (int i = game.getRanking().size() - 1; i >= 0; i--) {
            Player player = game.getRanking().get(i).getKey();
            int exposed = player.getShip().getExposedConnectors();
            if (exposed > 0) {
                retroFront.put(i, exposed);
            }
        }
        stepBackGroup();
    }

    public void stepBackGroup(){
        for(int i = game.getRanking().size() - 1; i >= 0; i--){
            if(retroFront.containsKey(i)){
                stepBack(i, retroFront.get(i));
            }
        }
    }

    public void stepBack(int indexOfPlayer, int lostDays){
        List<MutablePair<Player, Integer>> ranking = game.getRanking();
        int newPosition = ranking.get(indexOfPlayer).getValue() - lostDays;
        for(int i = indexOfPlayer + 1; i < ranking.size(); i++){
            if(ranking.get(i).getValue() >= newPosition){
                newPosition--;
            }else{
                break;
            }
        }
        game.getRanking().get(indexOfPlayer).setValue(newPosition);
    }

    /*
    public void stepBack(Player player, int lostDays){
        processPlayerAction(player.getNickname(), "stepBack", () -> {
            int indexOfPlayer = getPlayerIndex(player);
            int newPosition = ranking.get(indexOfPlayer).getValue() - lostDays;
            for(int i = indexOfPlayer + 1; i < ranking.size(); i++){
                if(ranking.get(i).getValue() >= newPosition){
                    newPosition--;
                }else{
                    break;
                }
            }
            ranking.get(indexOfPlayer).setValue(newPosition);
            ranking.sort(Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());

            int num = 18;
            if(level == 2) {num = 24;}
            if (newPosition + num < ranking.get(0).getValue()){
                lostPlayer(player);
                ranking.remove(getPlayerIndex(player));
            }
        });
    }
    */

    @Override
    public void nextState() {
        game.setNewGameState(new DrawCardState(game));
    }

    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("type", "starDust");
        specificData.put("description", "Cosmic phenomena affecting exposed connectors");
        return specificData;
    }
}
