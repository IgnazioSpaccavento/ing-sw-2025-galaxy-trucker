package org.example.View.TUI.StateViews;

import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;

/**
 * Interface for TUI views representing different game states.
 * Defines methods for rendering the state, available commands, and the state title.
 */
public interface StateTUIView {
    /**
     * Renders the current state view to the TUI screen buffer for the given player.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param player   the player for whom the view is rendered
     * @param startY   the starting Y position for rendering
     * @param maxHeight the maximum height available for rendering
     */
    void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight);

    /**
     * Returns a string listing the available commands in the current state.
     *
     * @return the available commands as a string
     */
    String renderAvailableCommands();

    /**
     * Returns the title of the current state for display in the TUI.
     *
     * @return the state title string
     */
    String getStateTitle();
} 