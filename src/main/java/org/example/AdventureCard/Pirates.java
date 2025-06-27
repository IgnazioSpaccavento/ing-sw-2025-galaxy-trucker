package org.example.AdventureCard;

import java.util.*;
import java.util.List;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.States.DrawCardState;
import org.example.States.Pirates.BigCannonFireState;
import org.example.States.Pirates.ChooseToAttackState;
import org.example.States.Pirates.DeclareCannonPowerState;
import org.example.States.Pirates.SmallCannonFireState;

import static org.example.EnumerationType.Dimension.BIG;

public class Pirates extends AdventureCard {
    private Game game;
    private Deque<GameState> phases;
    private final int cannonStrength;
    private final int credit;
    private final List<CannonFire> fire;
    private final int lostDays;
    private int currentPlayer;
    private final List<Player> defeatedPlayers;
    private int currentPlayerCannon;
    private int dices;

    public Pirates(int cannonStrength, int credit, List<CannonFire> fire, int lostDays, int id, int level){
        super(id, level);
        this.cannonStrength = cannonStrength;
        this.credit = credit;
        this.fire = fire;
        this.lostDays = lostDays;
        this.currentPlayer = 0;
        this.defeatedPlayers = new ArrayList<>();
        this.phases = new ArrayDeque<>();
    }

    @Override
    public void playCard(Game game) {
        this.game = game;
        phases.add(new DeclareCannonPowerState(game, this, currentPlayer, cannonStrength));
        phases.add(new ChooseToAttackState(game, this, currentPlayer, lostDays, credit));
        this.game.setNewGameState(this.phases.pop());
    }

    public void addDefeatPlayer(Player player) {this.defeatedPlayers.add(player);}
    public void setDices(int dices) {this.dices = dices;}
    public int getDices() {return this.dices;}

    @Override
    public void nextState() {
        if (!this.phases.isEmpty()) {
            this.game.setNewGameState(this.phases.pop());
        } else if (defeatedPlayers.isEmpty()) {
            endCard();
        } else {
            for (Player player : this.defeatedPlayers) {
                System.out.println("Player persi: " + player.getNickname());
            }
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

    public boolean checkPlayerCannon(Player player) {
        if (currentPlayerCannon >= defeatedPlayers.size()) {
            return false;
        }
        Player allowedPlayer = defeatedPlayers.get(currentPlayerCannon);
        return(player.equals(allowedPlayer));
    }

    public void endCard() {this.game.setNewGameState(new DrawCardState(game));}

    public int getCurrentPlayer() {return this.currentPlayer;}

    public int getCurrentPlayerCannon() {return this.currentPlayerCannon;}

    public List<Player> getDefeatedPlayers() {return this.defeatedPlayers;}

    public List<CannonFire> getFire() {return fire;}

    public int getCannonStrength() {
        return cannonStrength;
    }

    public int getCredit() {
        return credit;
    }

    public int getLostDays() {
        return lostDays;
    }

    public List<String> getDefeatPlayersNicknames() {
        List<String> nicks = new ArrayList<>();
        for (Player p : defeatedPlayers) {
            nicks.add(p.getNickname());
        }
        return nicks;
    }

    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("cannonStrength", this.cannonStrength);
        specificData.put("credit", this.credit);
        specificData.put("lostDays", this.lostDays);

        // Converte la lista di CannonFire in una rappresentazione serializzabile
        List<Map<String, Object>> fireData = new ArrayList<>();
        for (CannonFire fire : this.fire) {
            Map<String, Object> fireMap = new HashMap<>();
            fireMap.put("dimension", fire.getDimension().toString());
            fireMap.put("direction", fire.getDirection().toString());
            fireData.add(fireMap);
        }
        specificData.put("fire", fireData);

        return specificData;
    }
}
