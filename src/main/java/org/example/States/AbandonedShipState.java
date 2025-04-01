//package org.example.States;
//
//import java.awt.Color;
//import java.awt.Point;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//import java.util.Stack;
//
//import org.example.AdventureCard.AbandonedShip;
//import org.example.Components.*;
//import org.example.DataStructures.MutablePair;
//import org.example.Game;
//import org.example.GameState;
//import org.example.Player;
//
///**
// * Represents the game state when an Abandoned Ship card is played.
// * This state manages the phases of landing on the abandoned ship and
// * removing astronauts as required by the card.
// */
//public class AbandonedShipState extends GameState{
//
//    /** Stack of phases for this state, in reverse order of execution. */
//    private Stack<String> phases;
//
//    /** Index of the current player in the game's ranking. */
//    private int currentPlayer;
//
//    /** List of players who have completed their actions and are ready. */
//    private List<Player> playersReady;
//
//    /** Number of astronauts that still need to be removed. */
//    private int numAstronautToRemove;
//
//    /** The Abandoned Ship card that triggered this state. */
//    private AbandonedShip card;
//
//    /**
//     * Constructs a new AbandonedShipState with the specified game and controller.
//     * Initializes the phases stack and sets up the state based on the current card.
//     *
//     * @param game The current game instance
//     */
//    public AbandonedShipState(Game game) {
//        super(game);
//        this.phases = new Stack<>();
//        phases.addAll(Arrays.asList("Land", "Lost Astronaut"));
//        this.currentPlayer = 0;
//        playersReady = new ArrayList<>();
//        card = (AbandonedShip) game.getDeck().peek();
//        numAstronautToRemove = card.getNumNeededAstronaut();
//    }
//
//    /**
//     * Handles a player's decision to land on the abandoned ship or pass.
//     * If the player lands, the state advances to the next phase.
//     * If the player passes, the turn moves to the next player.
//     *
//     * @param player The player making the decision
//     * @param land True if the player chooses to land, false otherwise
//     * @throws IllegalStateException If it's not the landing phase or not the player's turn
//     */
//    @Override
//    public void chooseToLand(Player player, boolean land) {
//        if(!phases.peek().equals("Land")){
//            throw new IllegalStateException(player.getNickname() + " isn't the moment to land");
//        }
//        Player p = game.getRanking().get(currentPlayer).getKey();
//        if(!p.equals(player)) {
//            throw new IllegalStateException(player.getNickname() + " isn't your turn now");
//        }
//        if(land){
//            phases.pop();
//        }else{
//            currentPlayer++;
//        }
//    }
//
//
//    @Override
//    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {
//
//    }
//
//    /**
//     * Handles the removal of an astronaut from a player's ship.
//     * The player must have landed on the ship and selected valid astronauts.
//     * When an astronaut is removed, the player receives credit from the card.
//     *
//     * @param player The player removing the astronaut
//     * @param cabine The cabin from which to remove the astronaut
//     * @throws IllegalStateException If it's not the correct phase, not the player's turn,
//     *                              invalid astronaut selection, or no more astronauts need to be removed
//     */
//    @Override
//    public void removeAstronaut(Player player, Cabine cabine){
//        if(!phases.peek().equals("Lost Astronaut")){
//            throw new IllegalStateException(player.getNickname() + " isn't the moment to remove astronaut");
//        }
//        if(!game.getRanking().get(currentPlayer).getKey().equals(player)){
//            throw new IllegalStateException(player.getNickname() + ", you didn't land");
//        }
//        if(!controller.checkAstronaut(player, cabine)){
//            throw new IllegalStateException(player.getNickname() + ", you didn't select the correct astronauts");
//        }
//        if(numAstronautToRemove == 0){
//            throw new IllegalStateException(player.getNickname() + ", you have already removed enough astronauts");
//        }
//        card.giveCredit(player);
//        card.removeAstronaut(player, cabine);
//        numAstronautToRemove--;
//    }
//
//    /**
//     * Marks a player as ready to proceed to the next state.
//     * When all players are ready, the game transitions to the DrawCardState.
//     *
//     * @param player The player who is ready
//     * @throws IllegalStateException If the player is already marked as ready
//     */
//    @Override
//    public void ready(Player player) {
//        if(this.playersReady.contains(player)){
//            throw new IllegalStateException(player.getNickname() + " is already ready");
//        }
//        this.playersReady.add(player);
//        if(this.playersReady.size() == game.getRanking().size()){
//            game.setNewGameState(new DrawCardState(game, controller));
//        }
//    }
//
//    // The following methods are not used in this state and have empty implementations
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void drawCard(Player player){}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void declareCabines(Player player, List<Point> hitCabin){}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void declareCannonPower(Player player){}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void declareEnginePower(Player player, List<Point> engine){}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void chooseEngineComponent(Player player, List<Point> engines){}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void choosePlanet(Player player, int indexOfPlanet){}
//
//    @Override
//    public void chooseSingleEngine(Player player, SingleEngine singleEngine) {
//
//    }
//
//    @Override
//    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {
//
//    }
//
//    @Override
//    public void chooseBrownAlien(Player player, Cabine chosenCabine) {
//
//    }
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void addCargo(Player player, Color color, CargoHold c){}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void goBack(Player player) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void finishAction(Player player) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents){}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void useShield(Player player, Point coordinates) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void selectSmooth(Player player, Point coordinates) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void declareSingleCannon(Player player, SingleCannon cannon) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void declarePurpleAlien(Player player, Cabine cabine) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void removeBattery(Player player, BatteryComponent battery) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void removeCargo(Player player, Color color, CargoHold cargoHold) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void chooseToAttack(Player player, boolean choice) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void endCard(Player player) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void putComponent(Player player, int x, int y, int idComponent) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void shiftClockWise90(Player player, int idComponent) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void takeComponent(Player player, int idComponent) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void bookComponent(Player player, int idComponent) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void uncoverComponent(Player player, int idComponent) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void pickDeck(Player player, int deckIndex) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {}
//
//
//    @Override
//    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {
//
//    }
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void chooseCargoToAdd(Player player, Color cargo) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {}
//
//    /**
//     * Not used in this state.
//     */
//    @Override
//    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {}
//}