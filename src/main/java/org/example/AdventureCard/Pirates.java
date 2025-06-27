package org.example.AdventureCard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import static org.example.EnumerationType.Dimension.BIG;
import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.States.DrawCardState;
import org.example.States.Pirates.BigCannonFireState;
import org.example.States.Pirates.ChooseToAttackState;
import org.example.States.Pirates.DeclareCannonPowerState;
import org.example.States.Pirates.SmallCannonFireState;

/**
 * Represents a Pirates adventure card in the game.
 * This card creates a pirate encounter where players must decide whether to attack or flee,
 * with potential rewards for defeating pirates and consequences for being defeated.
 */
public class Pirates extends AdventureCard {
    private Game game;
    private Deque<GameState> phases;
    private final int cannonStrength;
    private final int credit;
    private final List<CannonFire> fire;
    private final List<CannonFire> allCannonFires;
    private final int lostDays;
    private int currentPlayer;
    private final List<Player> defeatedPlayers;
    private int currentPlayerCannon;
    private int dices;

    /**
     * Constructs a new Pirates adventure card with the specified parameters.
     *
     * @param cannonStrength the strength of the pirate cannon
     * @param credit the credit reward for defeating the pirates
     * @param fire the list of cannon fires that the pirates will use
     * @param lostDays the number of days lost when completing this adventure
     * @param id the unique identifier for this adventure card
     * @param level the level/difficulty of this adventure card
     */
    public Pirates(int cannonStrength, int credit, List<CannonFire> fire, int lostDays, int id, int level){
        super(id, level);
        this.cannonStrength = cannonStrength;
        this.credit = credit;
        this.fire = fire;
        this.allCannonFires = new ArrayList<>(fire);
        this.lostDays = lostDays;
        this.currentPlayer = 0;
        this.defeatedPlayers = new ArrayList<>();
        this.phases = new ArrayDeque<>();
    }

    /**
     * Initiates the Pirates adventure by setting up the initial game state.
     * Creates the initial phases for the first player and begins the encounter.
     *
     * @param game the current game instance
     */
    @Override
    public void playCard(Game game) {
        this.game = game;
        phases.add(new DeclareCannonPowerState(game, this, currentPlayer, cannonStrength));
        phases.add(new ChooseToAttackState(game, this, currentPlayer, lostDays, credit));
        this.game.setNewGameState(this.phases.pop());
    }

    /**
     * Adds a player to the list of defeated players.
     *
     * @param player the player who was defeated
     */
    public void addDefeatPlayer(Player player) {this.defeatedPlayers.add(player);}

    /**
     * Sets the number of dice rolled for the current cannon fire.
     *
     * @param dices the number of dice
     */
    public void setDices(int dices) {this.dices = dices;}

    /**
     * Gets the number of dice rolled for the current cannon fire.
     *
     * @return the number of dice
     */
    public int getDices() {return this.dices;}

    /**
     * Transitions to the next game state in the pirates adventure.
     * Handles progression through different phases including cannon fire attacks
     * against defeated players and manages the overall encounter flow.
     */
    @Override
    public void nextState() {
        if (!this.phases.isEmpty()) {
            this.game.setNewGameState(this.phases.pop());
        } else if (defeatedPlayers.isEmpty()) {
            endCard();
        } else {
            for(CannonFire cannon :  fire) {
                if(cannon.getDimension().equals(BIG)) {
                    phases.add(new BigCannonFireState(game, this, currentPlayerCannon, cannon));
                }
                else {
                    phases.add(new SmallCannonFireState(game, this, currentPlayerCannon, cannon));
                }
            }
            phases.add(new DrawCardState(game));
            currentPlayerCannon = 0;
            dices = 0;
            this.game.setNewGameState(this.phases.pop());
        }
    }

    /**
     * Advances to the next player in the encounter sequence.
     * Creates new phases for the next player or ends the encounter if all players have been processed.
     */
    public void nextPlayer() {
        currentPlayer++;
        phases = new ArrayDeque<>();
        if (currentPlayer != game.getRanking().size()) {
            phases.add(new DeclareCannonPowerState(game, this, currentPlayer, cannonStrength));
            phases.add(new ChooseToAttackState(game, this, currentPlayer, lostDays, credit));
            this.game.setNewGameState(this.phases.pop());
        } else {
            nextState();
        }
    }

    /**
     * Advances to the next player for cannon fire attacks.
     * Manages the progression through defeated players during the cannon fire phase.
     */
    public void nextPlayerCannon() {
        if (currentPlayerCannon == defeatedPlayers.size()) {
            if (this.phases.isEmpty()) {
                endCard();
            } else {
                dices = 0;
                currentPlayerCannon = 0;
                this.game.setNewGameState(this.phases.pop());
            }
        }
    }

    /**
     * Checks if the specified player is the current player for cannon fire attacks.
     *
     * @param player the player to check
     * @return true if the player is the current cannon fire target, false otherwise
     */
    public boolean checkPlayerCannon(Player player) {
        if (currentPlayerCannon >= defeatedPlayers.size()) {
            return false;
        }
        Player allowedPlayer = defeatedPlayers.get(currentPlayerCannon);
        return(player.equals(allowedPlayer));
    }

    /**
     * Ends the pirates encounter and transitions to the next card.
     */
    public void endCard() {this.game.setNewGameState(new DrawCardState(game));}

    /**
     * Gets the current player index in the encounter sequence.
     *
     * @return the current player index
     */
    public int getCurrentPlayer() {return this.currentPlayer;}

    /**
     * Gets the current player index for cannon fire attacks.
     *
     * @return the current cannon fire player index
     */
    public int getCurrentPlayerCannon() {return this.currentPlayerCannon;}

    /**
     * Gets the list of players who were defeated by the pirates.
     *
     * @return the list of defeated players
     */
    public List<Player> getDefeatedPlayers() {return this.defeatedPlayers;}

    /**
     * Gets the list of cannon fires that the pirates will use.
     *
     * @return the list of cannon fires
     */
    public List<CannonFire> getFire() {return fire;}

    /**
     * Gets the strength of the pirate cannon.
     *
     * @return the cannon strength
     */
    public int getCannonStrength() {
        return cannonStrength;
    }

    /**
     * Gets the credit reward for defeating the pirates.
     *
     * @return the credit reward
     */
    public int getCredit() {
        return credit;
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
     * Gets the nicknames of all defeated players.
     *
     * @return a list of defeated player nicknames
     */
    public List<String> getDefeatPlayersNicknames() {
        List<String> nicks = new ArrayList<>();
        for (Player p : defeatedPlayers) {
            nicks.add(p.getNickname());
        }
        return nicks;
    }

    /**
     * Gets the list of all cannon fires that the pirates will use (original list).
     *
     * @return the complete list of cannon fires
     */
    public List<CannonFire> getAllCannonFires() {
        return new ArrayList<>(allCannonFires);
    }

    /**
     * Creates a map containing the specific data for this Pirates adventure.
     * Includes cannon strength, credit reward, lost days, and detailed cannon fire information.
     *
     * @return a map containing the adventure-specific data
     */
    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("cannonStrength", this.cannonStrength);
        specificData.put("credit", this.credit);
        specificData.put("lostDays", this.lostDays);

        List<Map<String, Object>> fireData = new ArrayList<>();
        for (CannonFire fire : this.allCannonFires) {
            Map<String, Object> fireMap = new HashMap<>();
            fireMap.put("dimension", fire.getDimension().toString());
            fireMap.put("direction", fire.getDirection().toString());
            fireData.add(fireMap);
        }
        specificData.put("fire", fireData);

        return specificData;
    }
}
