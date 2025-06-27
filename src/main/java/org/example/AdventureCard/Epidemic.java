package org.example.AdventureCard;

import java.awt.Point;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Player;
import org.example.States.DrawCardState;
import org.example.States.EpidemicState;

/**
 * Represents an Epidemic adventure card in the game.
 * This card simulates a disease outbreak that spreads through connected cabins,
 * causing astronauts to be removed from infected cabins.
 */
public class Epidemic extends AdventureCard {

    /**
     * Constructs a new Epidemic adventure card with the specified parameters.
     * 
     * @param id the unique identifier for this adventure card
     * @param level the level/difficulty of this adventure card
     */
    public Epidemic(int id, int level) {
        super(id, level);
    }

    /**
     * Initiates the Epidemic adventure by setting up the initial game state.
     * Creates an EpidemicState and processes the infection spread through all players' ships.
     * The epidemic spreads through connected cabins that contain astronauts.
     * 
     * @param game the current game instance
     */
    @Override
    public void playCard(Game game) {
        this.game = game;
        game.setNewGameState(new EpidemicState(game, this));

        List<MutablePair<Player, Integer>> ranking = game.getRanking();

        for (MutablePair<Player, Integer> pair : ranking) {
            Player player = pair.getKey();
            List<MutablePair<Component, Point>> cabineList = player.getShip().getComponentType(Cabine.class);
            boolean[][] hit = new boolean[11][12];

            for (MutablePair<Component, Point> cabines : cabineList) {
                Cabine cab1 = (Cabine) cabines.getKey();
                int r1 = cabines.getValue().x;
                int c1 = cabines.getValue().y;

                infectNeighbour(player, cab1, r1, c1, r1, c1 + 1, hit);
                infectNeighbour(player, cab1, r1, c1, r1, c1 - 1, hit);
                infectNeighbour(player, cab1, r1, c1, r1 + 1, c1, hit);
                infectNeighbour(player, cab1, r1, c1, r1 - 1, c1, hit);
            }
        }
    }

    /**
     * Attempts to infect a neighboring cabin if it meets the infection criteria.
     * The infection spreads between connected cabins that both contain astronauts.
     * 
     * @param player the player whose ship is being checked
     * @param cab1 the first cabin being checked
     * @param r1 the row coordinate of the first cabin
     * @param c1 the column coordinate of the first cabin
     * @param r2 the row coordinate of the neighboring cabin
     * @param c2 the column coordinate of the neighboring cabin
     * @param hit a 2D boolean array tracking which cabins have already been infected
     */
    public void infectNeighbour(Player player, Cabine cab1, int r1, int c1, int r2, int c2, boolean[][] hit) {
        boolean validPosition = true;
        boolean isConnected = false;
        boolean cab1Has = false;
        boolean cab2Has = false;
        boolean infectCabin1 = false;
        boolean infectCabin2 = false;
        Cabine cab2 = null;

        if (r2 < 0 || r2 >= 11 || c2 < 0 || c2 >= 12) {
            validPosition = false;
        }

        if (validPosition) {
            List<MutablePair<Component, Point>> cabins = player.getShip().getComponentType(Cabine.class);
            boolean isCabin = false;

            for (MutablePair<Component, Point> cabin : cabins) {
                if (cabin.getValue().equals(new Point(r2, c2))) {
                    isCabin = true;
                    cab2 = (Cabine) cabin.getKey();
                    break;
                }
            }

            if (isCabin) {
                isConnected = areConnected(cab1, cab2, r1, c1, r2, c2);

                cab1Has = cab1.getNumAstronauts() > 0;
                cab2Has = cab2.getNumAstronauts() > 0;

                if (cab1Has && cab2Has && isConnected) {
                    infectCabin1 = !hit[r1][c1];
                    infectCabin2 = !hit[r2][c2];
                }
            } else {
                validPosition = false;
            }
        }

        if (validPosition && isConnected && cab1Has && cab2Has) {
            if (infectCabin1) {
                cab1.removeAstronaut(1);
                hit[r1][c1] = true;
            }
            if (infectCabin2) {
                cab2.removeAstronaut(1);
                hit[r2][c2] = true;
            }
        }
    }

    /**
     * Checks if two cabins are connected based on their positions and connection types.
     * 
     * @param cab1 the first cabin
     * @param cab2 the second cabin
     * @param r1 the row coordinate of the first cabin
     * @param c1 the column coordinate of the first cabin
     * @param r2 the row coordinate of the second cabin
     * @param c2 the column coordinate of the second cabin
     * @return true if the cabins are connected, false otherwise
     */
    public boolean areConnected(Cabine cab1, Cabine cab2, int r1, int c1, int r2, int c2) {
        if (r1 == r2 && c1 + 1 == c2) {
            return connectionMatch(cab1.getRight(), cab2.getLeft());
        } else if (r1 == r2 && c1 - 1 == c2) {
            return connectionMatch(cab1.getLeft(), cab2.getRight());
        } else if (c1 == c2 && r1 + 1 == r2) {
            return connectionMatch(cab1.getBack(), cab2.getFront());
        } else if (c1 == c2 && r1 - 1 == r2) {
            return connectionMatch(cab1.getFront(), cab2.getBack());
        }
        return false;
    }

    /**
     * Checks if two connection types are compatible for cabin connection.
     * 
     * @param conn1 the first connection type
     * @param conn2 the second connection type
     * @return true if the connections are compatible, false otherwise
     */
    public boolean connectionMatch(ConnectionType conn1, ConnectionType conn2) {
        if (conn1 == ConnectionType.UNIVERSAL && conn2 == ConnectionType.SINGLE)
            return true;

        if (conn1 == ConnectionType.UNIVERSAL && conn2 == ConnectionType.DOUBLE)
            return true;

        if (conn1 == ConnectionType.SINGLE && conn2 == ConnectionType.SINGLE)
            return true;

        return conn1 == ConnectionType.DOUBLE && conn2 == ConnectionType.DOUBLE;
    }

    /**
     * Transitions to the next game state after the epidemic has been processed.
     * Moves to a DrawCardState to end the adventure.
     */
    @Override
    public void nextState() {
        game.setNewGameState(new DrawCardState(this.game));
    }

    /**
     * Creates a map containing the specific data for this Epidemic adventure.
     * 
     * @return a map containing the adventure-specific data
     */
    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("type", "epidemic");
        specificData.put("description", "Epidemic causing crew loss");
        return specificData;
    }
}
