package org.example.States.Planets;

import java.beans.PropertyChangeSupport;
import java.util.HashMap;

import org.example.AdventureCard.Planets;
import org.example.Game;
import org.example.GameState;
import org.example.Player;

public abstract class PlanetsState extends GameState {
    protected HashMap<Player, Integer> choices;
    protected Planets card;
    protected PropertyChangeSupport propertyChangeSupport;

    public PlanetsState(Game game, Planets card) {
        super(game);
        this.card = card;
        this.propertyChangeSupport = new PropertyChangeSupport(this);
    }

    public void setChoices(HashMap<Player, Integer> choices) {
        this.choices = choices;
    }

    public HashMap<Player, Integer> getChoices() {
        return choices;
    }

    public PropertyChangeSupport getPropertyChangeSupport() {
        return propertyChangeSupport;
    }
}
