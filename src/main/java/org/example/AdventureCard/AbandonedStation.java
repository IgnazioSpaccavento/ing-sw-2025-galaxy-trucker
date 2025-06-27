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
import org.example.States.AbandonedStation.CargoStation;
import org.example.States.AbandonedStation.LandStation;
import org.example.States.DrawCardState;

/**
 * Represents an Abandoned Station adventure card in the game.
 * This card allows players to land on an abandoned station, potentially gaining cargo rewards
 * but requiring a certain number of astronauts to be present on the ship.
 */
public class AbandonedStation extends AdventureCard {
    private final int neededAstros;
    private final int lostDays;
    private final List<Color> cargos ;
    private final Deque<GameState> phases;
    private final Deque<Integer> enoughAstroPlayers;
    private int currentLandingPlayer = -1;

    /**
     * Sets the current player who is landing on the station.
     * 
     * @param player the player index who is currently landing
     */
    public void setCurrentLandingPlayer(int player) { this.currentLandingPlayer = player; }
    
    /**
     * Gets the current player who is landing on the station.
     * 
     * @return the player index who is currently landing, or -1 if no player is landing
     */
    public int getCurrentLandingPlayer() { return this.currentLandingPlayer; }

    /**
     * Constructs a new AbandonedStation adventure card with the specified parameters.
     * 
     * @param neededAstros the number of astronauts required to land on the station
     * @param lostDays the number of days lost when completing this adventure
     * @param cargos the list of cargo colors available at this station
     * @param id the unique identifier for this adventure card
     * @param level the level/difficulty of this adventure card
     */
    public AbandonedStation(int neededAstros, int lostDays, List<Color> cargos, int id, int level){
        super(id, level);
        this.neededAstros = neededAstros;
        this.lostDays = lostDays;
        this.cargos = new ArrayList<>();
        this.cargos.addAll(cargos);
        this.phases = new ArrayDeque<>();
        this.enoughAstroPlayers = new ArrayDeque<>();
    }

    /**
     * Initiates the Abandoned Station adventure by setting up the initial game state.
     * Checks which players have enough astronauts to land on the station and creates
     * the appropriate game phases (LandStation and CargoStation) if any players qualify.
     * 
     * @param game the current game instance
     */
    @Override
    public void playCard(Game game) {
        this.game = game;

        for(int i = 0; i < game.getRanking().size(); i++) {
            if (game.getRanking().get(i).getKey().getShip().getNumAstronaut() >= this.neededAstros)
                this.enoughAstroPlayers.add(i);
        }

        if(!enoughAstroPlayers.isEmpty()){
            phases.add(new LandStation(game, this, enoughAstroPlayers));
            phases.add(new CargoStation(game, this, cargos));
        }
        nextState();
    }

    /**
     * Transitions to the next game state in the adventure.
     * If there are remaining phases, pops the next phase from the queue and sets it as the current game state.
     * If no phases remain, transitions to a DrawCardState to end the adventure.
     */
    @Override
    public void nextState() {
        if(this.phases.peek() != null){
            this.game.setNewGameState(this.phases.pop());
        }
        else game.setNewGameState(new DrawCardState(this.game));
    }

    /**
     * Gets the list of cargo colors available at this abandoned station.
     * 
     * @return the list of cargo colors
     */
    public List<Color> getCargoList(){return this.cargos;}
    
    /**
     * Gets the number of days lost when completing this adventure.
     * 
     * @return the number of lost days
     */
    public int getLostDays(){return this.lostDays;}

    /**
     * Gets the number of astronauts required to land on this station.
     * 
     * @return the number of required astronauts
     */
    public int getNeededAstros() {
        return this.neededAstros;
    }

    /**
     * Creates a map containing the specific data for this Abandoned Station adventure.
     * Includes the number of needed astronauts, lost days, and cargo colors.
     * 
     * @return a map containing the adventure-specific data
     */
    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("neededAstros", this.neededAstros);
        specificData.put("lostDays", this.lostDays);

        List<String> cargoNames = new ArrayList<>();
        for (Color color : this.cargos) {
            cargoNames.add(color.toString());
        }
        specificData.put("cargos", cargoNames);
        
        return specificData;
    }
}
