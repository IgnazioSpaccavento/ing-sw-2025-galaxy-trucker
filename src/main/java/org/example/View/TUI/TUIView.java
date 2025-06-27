package org.example.View.TUI;

import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;

/**
 * Main view class for the Text User Interface (TUI) in the game.
 * Responsible for rendering the player's ship and integrating with the overall game and player context.
 * Used by TUIRenderer to display the main game view.
 */
public class TUIView {
    /**
     * The view for rendering the player's ship.
     */
    private final ShipTUIView shipView;
    /**
     * The current game instance.
     */
    private final Game game;
    /**
     * The current player instance.
     */
    private final Player player;

    /**
     * Constructs a TUIView for the given game and player.
     *
     * @param game    the game instance
     * @param player  the player instance
     */
    public TUIView(Game game, Player player) {
        this.game = game;
        this.player = player;
        Ship ship = player.getShip();
        this.shipView = new ShipTUIView(ship);
        ship.addPropertyChangeListener(shipView);
    }

    /**
     * Renders the main game view, including the player's ship.
     *
     * @return a string representation of the rendered game view
     */
    public String renderGame() {
        StringBuilder sb = new StringBuilder();
        try {
            if (shipView != null) {
                sb.append(shipView.renderShip()).append("\n");
            }
        } catch (Exception e) {
            sb.append("Error rendering game: ").append(e.getMessage()).append("\n");
            sb.append("Unable to render game view due to an error.\n");
        }
        return sb.toString();
    }

}
