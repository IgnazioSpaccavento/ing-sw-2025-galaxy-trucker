package org.example.AdventureCard;

import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Player;
import org.example.States.DrawCardState;
import org.example.States.EpidemicState;
import org.example.States.NoActionState;

import java.awt.*;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class Epidemic extends AdventureCard {

    public Epidemic(int id, int level) {
        super(id, level);
    }

    @Override
    public void playCard(Game game) {
        System.out.println("entrato in epidemic!!!!");
        System.out.println(game.getRanking());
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

    public boolean connectionMatch(ConnectionType conn1, ConnectionType conn2) {
        if (conn1 == ConnectionType.UNIVERSAL && conn2 == ConnectionType.SINGLE)
            return true;

        if (conn1 == ConnectionType.UNIVERSAL && conn2 == ConnectionType.DOUBLE)
            return true;

        if (conn1 == ConnectionType.SINGLE && conn2 == ConnectionType.SINGLE)
            return true;

        return conn1 == ConnectionType.DOUBLE && conn2 == ConnectionType.DOUBLE;
    }

    @Override
    public void nextState() {
        game.setNewGameState(new DrawCardState(this.game));
    }

    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("type", "epidemic");
        specificData.put("description", "Epidemic causing crew loss");
        return specificData;
    }
}
