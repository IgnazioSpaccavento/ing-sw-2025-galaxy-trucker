package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.StarDustState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.StardustTUIView;
import org.example.AdventureCard.StarDust;

import java.util.List;
import java.util.stream.Collectors;

public class StarDustStateTUIView implements StateTUIView{
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public StarDustStateTUIView(Game game) {
        this.game = game;
        this.gameSnapshot = null;
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;
        int screenWidth = buffer.getWidth();

        int leftCol = startX;
        int y = currentY;
        buffer.writeString(leftCol, y++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        y++;
        buffer.writeString(leftCol, y++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] playerShipArt = playerShipView.renderShip().split("\r?\n");
        for (String line : playerShipArt) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;
        buffer.writeString(leftCol, y++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
        List<Player> enemies = game.getPlayers().stream()
                .filter(p -> !p.getNickname().equals(player.getNickname()))
                .collect(Collectors.toList());
        for (Player enemy : enemies) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, enemy.getNickname() + "'s Ship", TUIRenderer.COLOR_YELLOW);
            ShipTUIView enemyShipView = new ShipTUIView(enemy.getShip());
            String[] enemyShipArt = enemyShipView.renderCompactEnemyShip(enemy).split("\r?\n");
            for (String line : enemyShipArt) {
                if (y >= maxY) break;
                buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
            }
            y++;
        }
        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\r?\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // Colonna destra: stampa la carta StarDust da snapshot o stato
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;
        if (gameSnapshot != null && gameSnapshot.getStarDustCard() != null) {
            ry = renderCardFromSnapshot(buffer, rightCol, ry, maxY, gameSnapshot.getStarDustCard());
        } else if (game != null && game.getCurrState() instanceof StarDustState) {
            StarDustState state = (StarDustState) game.getCurrState();
            ry = renderCardFromState(buffer, rightCol, ry, maxY, state);
        }
    }

    private int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, AdventureCardData cardData) {
        if (cardData != null && "StarDust".equals(cardData.getCardType())) {
            StardustTUIView cardView = new StardustTUIView();
            String cardArt = cardView.renderCardData(cardData);
            String[] cardLines = cardArt.split("\r?\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
            return cardStartY + cardLines.length;
        }
        return cardStartY;
    }

    private int renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, StarDustState state) {
        if(state != null && state.getCard() != null){
            StardustTUIView cardView = new StardustTUIView();
            String cardArt = cardView.renderCard(state.getCard());
            String[] cardLines = cardArt.split("\r?\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
            return cardStartY + cardLines.length;
        }
        return cardStartY;
    }

    @Override
    public String renderAvailableCommands() {
        return "quit - Exit the game\n";
    }

    @Override
    public String getStateTitle() {
        return "\u2728 STAR DUST STATE \u2728";
    }
}
