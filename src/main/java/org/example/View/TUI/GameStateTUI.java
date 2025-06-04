package org.example.View.TUI;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class GameStateTUI implements PropertyChangeListener {

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        System.out.println("[TUI] Stato del gioco cambiato:");
        System.out.println(" -> Da: " + evt.getOldValue().getClass().getSimpleName());
        System.out.println(" -> A:  " + evt.getNewValue().getClass().getSimpleName());
    }
}
