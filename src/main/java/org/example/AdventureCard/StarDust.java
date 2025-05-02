package org.example.AdventureCard;

import org.example.Components.Component;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.States.DrawCardState;
import org.example.States.NoActionState;

public class StarDust extends AdventureCard {

    public StarDust(int id, int level) {
        super(id, level);
    }

    @Override
    public void playCard(Game game) {
        this.game = game;

        game.setNewGameState(new NoActionState(game));

        for (int i = game.getRanking().size() - 1; i >= 0; i--) {
            Player player = game.getRanking().get(i).getKey();
            int exposed = countExposedConnectors(player.getShip());
            if (exposed > 0) {
                game.stepBack(player, exposed);
            }
        }

        nextState();
    }

    @Override
    public String showCard(){
        return "Stardust!";
    }

    @Override
    public String showInfo(){
        return "POI LO SISTEMO";
    }

    private int countExposedConnectors(Ship ship) {
        int exposed = 0;
        Component[][] matrix = ship.getShipMatrix();
        int rows = matrix.length;
        int cols = matrix[0].length;

        for (int r = 1; r < rows - 1; r++) {
            for (int c = 1; c < cols - 1; c++) {
                Component comp = matrix[r][c];

                if (isEmpty(comp)) {
                    if (!isEmpty(matrix[r][c + 1]) && isConnector(matrix[r][c + 1].getRight())) exposed++;
                    if (!isEmpty(matrix[r][c - 1]) && isConnector(matrix[r][c - 1].getLeft())) exposed++;
                    if (!isEmpty(matrix[r + 1][c]) && isConnector(matrix[r + 1][c].getFront())) exposed++;
                    if (!isEmpty(matrix[r - 1][c]) && isConnector(matrix[r - 1][c].getBack())) exposed++;
                }
            }
        }
        return exposed;
    }

    private boolean isEmpty(Component comp) {
        int id = comp.getId();
        return id == -1 || id == -2;
    }

    private boolean isConnector(ConnectionType type) {
        return type == ConnectionType.SINGLE
                || type == ConnectionType.DOUBLE
                || type == ConnectionType.UNIVERSAL;
    }

    @Override
    public void nextState() {
        game.setNewGameState(new DrawCardState(this.game));
    }
}
