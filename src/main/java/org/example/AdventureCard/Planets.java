package org.example.AdventureCard;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.Game;
import org.example.GameState;
import org.example.States.DrawCardState;
import org.example.States.Planets.LandPlanet;

/**
 * Represents a Planets adventure card in the game.
 * This card allows players to land on various planets, each offering different cargo rewards
 * but requiring time to be spent exploring.
 */
public class Planets extends AdventureCard {
    private final List<Map<Color, Integer>> cargoPlanet;
    private final int lostDays;
    private Deque<GameState> phases;

    /**
     * Constructs a new Planets adventure card with the specified parameters.
     * 
     * @param numPlanet the number of planets available for landing
     * @param lostDays the number of days lost when completing this adventure
     * @param cargoForPlanet the list of cargo maps for each planet, where each map contains color-quantity pairs
     * @param id the unique identifier for this adventure card
     * @param level the level/difficulty of this adventure card
     */
    public Planets(int numPlanet, int lostDays, List<HashMap<Color, Integer>> cargoForPlanet, int id, int level){
        super(id, level);
        this.lostDays = lostDays;
        cargoPlanet = new ArrayList<>();
        phases = new ArrayDeque<>();
        for (HashMap<Color, Integer> cargo : cargoForPlanet) {
            HashMap<Color, Integer> planet = new HashMap<>();
            for (Color color : cargo.keySet()) {
                planet.put(color, cargo.get(color));
            }
            cargoPlanet.add(planet);
        }
    }

    /**
     * Gets the list of cargo available on each planet.
     * Each map in the list represents a planet and contains color-quantity pairs for available cargo.
     * 
     * @return the list of cargo maps for each planet
     */
    public List<Map<Color, Integer>> getCargoPlanet(){
        return cargoPlanet;
    }

    /**
     * Initiates the Planets adventure by setting up the initial game state.
     * Creates a LandPlanet state and adds it to the phases queue, followed by a DrawCardState.
     * 
     * @param game the current game instance
     */
    public void playCard(Game game) {
        this.game = game;
        phases.addFirst(new LandPlanet(game, this));
        phases.add(new DrawCardState(game));
        nextState();
    }

    /**
     * Transitions to the next game state in the planets adventure.
     * If there are remaining phases, pops the next phase from the queue and sets it as the current game state.
     */
    @Override
    public void nextState() {
        if(this.phases.peek() != null)
            this.game.setNewGameState(this.phases.pop());
    }

    /**
     * Sets the queue of game phases for this adventure.
     * 
     * @param phases the deque containing the game phases to set
     */
    public void setPhases(Deque<GameState> phases) {
        this.phases = phases;
    }

    /**
     * Gets the queue of game phases for this adventure.
     * 
     * @return the deque containing the game phases
     */
    public Deque<GameState> getPhases() {
        return phases;
    }

    /**
     * Gets the number of days lost when completing this adventure.
     * 
     * @return the number of lost days
     */
    public int getLostDays() {
        return lostDays;
    }

    /**
     * Creates a map containing the specific data for this Planets adventure.
     * Includes the lost days and detailed cargo information for each planet.
     * 
     * @return a map containing the adventure-specific data
     */
    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("lostDays", this.lostDays);

        List<Map<String, Integer>> cargoData = new ArrayList<>();
        for (Map<Color, Integer> cargoMap : this.cargoPlanet) {
            Map<String, Integer> planetMap = new HashMap<>();
            for (Color color : cargoMap.keySet()) {
                planetMap.put(color.toString(), cargoMap.get(color));
            }
            cargoData.add(planetMap);
        }
        specificData.put("cargoPlanet", cargoData);
        
        return specificData;
    }
}
