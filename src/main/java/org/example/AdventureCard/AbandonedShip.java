//package org.example.AdventureCard;
//
//import org.example.Components.Cabine;
//import org.example.Game;
//import org.example.GameState;
//import org.example.Player;
//import org.example.Ship.Ship;
//import org.example.States.LandState;
//import org.example.States.DrawCardState;
//
//import java.util.*;
//
///**
// * Represents an Abandoned Ship adventure card in the game.
// * This card requires players to send astronauts to explore an abandoned ship,
// * potentially earning rewards but also risking losing days of travel.
// */
//public class AbandonedShip extends AdventureCard {
//    Deque<GameState> phases;
//    Game game;
//    List<Integer> enoughAstroPlayers;
//
//
//    /** The immutable number of astronauts required to explore the abandoned ship. */
//    private final int numNeededAstronaut;
//
//    /** The immutable credit reward for successfully exploring the abandoned ship. */
//    private final int reward;
//
//    /** The immutable number of days lost when exploring the abandoned ship. */
//    private final int lostDays;
//
//    /**
//     * Returns the number of astronauts needed for this mission.
//     *
//     * @return The number of astronauts required
//     */
//    public int getNumNeededAstronaut() {
//        return numNeededAstronaut;
//    }
//
//    /**
//     * Constructs a new AbandonedShip card with specified parameters.
//     *
//     * @param numNeededAstronaut The number of astronauts required for the mission
//     * @param reward The credit reward for completing the mission
//     * @param lostDays The number of days lost when undertaking this mission
//     */
//    public AbandonedShip(int numNeededAstronaut, int reward, int lostDays){
//        this.numNeededAstronaut = numNeededAstronaut;
//        this.lostDays = lostDays;
//        this.reward = reward;
//        this.enoughAstroPlayers = new ArrayList<>();
//        for(int i = 0; i < game.getRanking().size(); i++){
//            if(game.getRanking().get(i).getKey().getShip().getNumAstronaut() >= this.numNeededAstronaut)
//                enoughAstroPlayers.add(i, 1);
//            else enoughAstroPlayers.add(i, 0);
//        }
//    }
//
//    /**
//     * Activates this card when played, transitioning the game to the AbandonedShipState.
//     *
//     * @param game The current game instance
//     */
//    public void playCard(Game game) {
//        this.game = game;
//        phases.add(new LandState(game, this, enoughAstroPlayers));
//        /*
//        phases = new ArrayDeque<>();
//        phases.add(new DrawCardState(game));
//        phases.add(new LandState(game, this));
//        */
//
//        nextState();
//    }
//
//    public void nextState(){
//        this.game.setNewGameState(this.phases.pop());
//    }
//
//
//    @Override
//    public void endCard() {
//
//    }
//
//    /**
//     * Awards the specified player with credits as a reward for completing the mission.
//     *
//     * @param player The player who receives the reward
//     */
//    public void giveCredit(Player player){
//        player.setCredit(player.getCredit() + reward);
//    }
//
//    /**
//     * Removes an astronaut from the player's ship.
//     * This method decrements the astronaut count on the player's ship by one.
//     *
//     * @param player The player whose astronaut is being removed
//     * @param cabine The cabin from which to remove the astronaut
//     */
//    public void removeAstronaut(Player player, Cabine cabine){
//        Ship ship = player.getShip();
//        ship.setNumAstronaut(ship.getNumAstronaut() - 1);
//    }
//}
