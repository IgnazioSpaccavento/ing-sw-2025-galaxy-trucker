package org.example.States.Slavers;

import java.beans.PropertyChangeSupport;

import org.example.Game;
import org.example.GameState;

public abstract class SlaversState extends GameState {
    protected PropertyChangeSupport support = new PropertyChangeSupport(this);

    public SlaversState(Game game) {
        super(game);
    }

    public PropertyChangeSupport getSupport() {
        return support;
    }
}