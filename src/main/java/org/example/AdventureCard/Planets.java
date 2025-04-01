//package org.example.AdventureCard;
//
//import java.awt.*;
//import java.util.*;
//import java.util.List;
//
//import org.example.Components.CargoHold;
//import org.example.DataStructures.MutablePair;
//import org.example.Game;
//import org.example.GameController;
//import org.example.Player;
//import org.example.States.PlanetsState;
//
//
//public class Planets extends AdventureCard {
//    private final List<HashMap<Color, Integer>> cargoPlanet;
//    private final int lostDays;
//
//    public Planets(int numPlanet, int lostDays, List<HashMap<Color, Integer>> cargoForPlanet){
//        this.lostDays = lostDays;
//        cargoPlanet = new ArrayList<>();
//        for (HashMap<Color, Integer> cargo : cargoForPlanet) {
//            HashMap<Color, Integer> planet = new HashMap<>(cargo);
//            cargoPlanet.add(planet);
//        }
//    }
//
//    public List<HashMap<Color, Integer>> getCargoPlanet(){
//        return cargoPlanet;
//    }
//
//    public void playCard(Game game, GameController controller) {
//        game.setNewGameState(new PlanetsState(game, controller));
//    }
//
//    public void addCargo(Player player, Color color, CargoHold c){
//        c.addCargo(color);
//    }
//
//    public void stepBack(List<MutablePair<Player, Integer>> ranking, Stack<Integer> players){
//        while (!players.isEmpty()) {
//            Integer p = players.pop();
//            int newPosition = ranking.get(p).getValue() - lostDays;
//            for(int i = p + 1; i < ranking.size(); i++){
//                if(ranking.get(i).getValue() >= newPosition){
//                    newPosition--;
//                }else{
//                    break;
//                }
//            }
//            ranking.get(p).setValue(newPosition);
//        }
//        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
//    }
//}
