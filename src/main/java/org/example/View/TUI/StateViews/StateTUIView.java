package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;

/**
 * Interfaccia comune per tutte le view degli stati TUI.
 * Definisce i metodi standard per il rendering nel buffer dello schermo.
 */
public interface StateTUIView {
    
    /**
     * Renderizza le informazioni specifiche dello stato nel buffer dello schermo
     * @param buffer Il buffer dello schermo dove scrivere
     * @param game L'istanza del gioco corrente
     * @param player Il giocatore corrente
     * @param startY La riga di inizio dove iniziare a scrivere
     * @param maxHeight L'altezza massima disponibile per il rendering
     */
    void render(TUIScreenBuffer buffer, Game game, Player player, int startY, int maxHeight);
    
    /**
     * Restituisce una stringa con i comandi disponibili per questo stato
     * @return Stringa formattata con i comandi disponibili
     */
    String renderAvailableCommands();
    
    /**
     * Restituisce il titolo/descrizione dello stato
     * @return Stringa con il titolo dello stato
     */
    String getStateTitle();
} 