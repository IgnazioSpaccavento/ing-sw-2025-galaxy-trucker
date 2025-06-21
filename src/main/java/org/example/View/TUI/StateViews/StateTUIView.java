package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;

/**
 * Interface that defines the rendering methods for specific TUI game states.
 * Each game state can have its own implementation to show specific content.
 */
public interface StateTUIView {
    
    /**
     * Renders the specific state information in the screen buffer
     * @param buffer The screen buffer to write to
     * @param game The current game instance
     * @param player The current player
     * @param startY The starting Y coordinate for rendering
     * @param maxHeight The maximum height available for rendering
     */
    void render(TUIScreenBuffer buffer, Game game, Player player, int startY, int maxHeight);
    
    String renderAvailableCommands();

    /**
     * Returns the title/description of the state
     * @return String with the state title
     */
    String getStateTitle();
} 