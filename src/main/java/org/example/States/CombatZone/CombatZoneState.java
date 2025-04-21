package org.example.States.CombatZone;

import org.example.AdventureCard.CombatZone;
import org.example.Game;
import org.example.GameState;

public abstract class CombatZoneState extends GameState{

    public CombatZone card;

    public CombatZoneState(Game game, CombatZone card){
        super(game);
        this.card = card;
    }
}
