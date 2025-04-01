//package org.example.AdventureCard;
//
//import org.example.Components.Cabine;
//import org.example.DataStructures.MutablePair;
//import org.example.Game;
//import org.example.GameController;
//import org.example.Player;
//import org.example.States.SlaversState;
//
//
//import java.util.Collections;
//import java.util.Comparator;
//import java.util.List;
//
//public class Slavers extends AdventureCard {
//    private int numLostAstronauts;
//    private int lostDays;
//    private int credit;
//    private int cannonStrength;
//
//    public Slavers(int numLostAstronauts, int lostDays, int credit, int cannonStrength){
//        if (lostDays < 1) {
//            throw new IllegalArgumentException("Lost days cannot be less than 1");
//        }
//        this.numLostAstronauts = numLostAstronauts;
//        this.lostDays = lostDays;
//        this.credit = credit;
//        this.cannonStrength = cannonStrength;
//    }
//
//    public void playCard(Game game, GameController controller) {game.setNewGameState(new SlaversState(game, controller));}
//
//    public int getCannonStrength() {
//        return cannonStrength;
//    }
//
//    public int getNumLostAstronauts() {
//        return numLostAstronauts;
//    }
//
//    public void removeAstronaut(Player player, Cabine cabine) {cabine.removeAstronaut(1);}
//
//    public void giveCredit(Player player) {player.setCredit(player.getCredit() + credit);}
//
//    public void stepBack(int index, List<MutablePair<Player, Integer>> ranking) {
//        int newPosition = ranking.get(index).getValue() - lostDays;
//        for(int i = index + 1; i < ranking.size(); i++){
//            if(ranking.get(i).getValue() >= newPosition){
//                newPosition--;
//            }
//            else{
//                break;
//            }
//        }
//        ranking.get(index).setValue(newPosition);
//        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
//    }
//}