package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.Smugglers.DeclareCannonPowerState;
import org.example.States.Smugglers.SmugglersState;
import org.example.States.Smugglers.ChooseToAttackState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.SmugglersTUIView;
import org.example.AdventureCard.Smugglers;

import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class ChooseToAttackStateSmugglersTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public ChooseToAttackStateSmugglersTUIView(Game game) {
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

        // Colonna sinistra
        int leftCol = startX;
        int y = currentY;
        buffer.writeString(leftCol, y++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        y++;
        buffer.writeString(leftCol, y++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
        for (String line : playerShipArt) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;
        buffer.writeString(leftCol, y++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
        List<Player> enemies = game.getPlayers().stream()
                .filter(p -> !p.getNickname().equals(player.getNickname()))
                .collect(java.util.stream.Collectors.toList());
        for (Player enemy : enemies) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, enemy.getNickname() + "'s Ship", TUIRenderer.COLOR_YELLOW);
            ShipTUIView enemyShipView = new ShipTUIView(enemy.getShip());
            String[] enemyShipArt = enemyShipView.renderCompactEnemyShip(enemy).split("\\r?\\n");
            for (String line : enemyShipArt) {
                if (y >= maxY) break;
                buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
            }
            y++;
        }
        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }

        // --- TURNO E STATO ---
        String currentPlayerNick = gameSnapshot != null && gameSnapshot.getRanking() != null && gameSnapshot.getCurrentPlayerIndex() >= 0 && gameSnapshot.getCurrentPlayerIndex() < gameSnapshot.getRanking().size() ? gameSnapshot.getRanking().get(gameSnapshot.getCurrentPlayerIndex()).getKey().getNickname() : null;
        int myIndex = -1;
        if (gameSnapshot != null && gameSnapshot.getRanking() != null) {
            for (int i = 0; i < gameSnapshot.getRanking().size(); i++) {
                if (gameSnapshot.getRanking().get(i).getKey().getNickname().equals(player.getNickname())) {
                    myIndex = i;
                    break;
                }
            }
        }
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;
        if (currentPlayerNick != null) {
            buffer.writeString(rightCol, ry++, "🎯 " + currentPlayerNick + "'s turn", TUIRenderer.COLOR_BRIGHT_YELLOW);
            ry++;
        }
        // Mostra dettagli SOLO se è il tuo turno
        if (gameSnapshot != null && myIndex == gameSnapshot.getCurrentPlayerIndex()) {
            buffer.writeString(rightCol, ry++, "It's your turn to choose whether to attack the smugglers!", TUIRenderer.COLOR_BRIGHT_CYAN);
        } else {
            buffer.writeString(rightCol, ry++, "Waiting for " + (currentPlayerNick != null ? currentPlayerNick : "player") + " to choose...", TUIRenderer.COLOR_BRIGHT_CYAN);
        }

        // Info di stato (sposto qui tutte le info che erano già stampate a schermo, se presenti)
        if (gameSnapshot != null) {
            String statusMsg = getBattleStatusMessage(gameSnapshot, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
        }
    }

    public int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY){
        AdventureCardData cardData = gameSnapshot.getSmugglersCard();
        if (cardData != null && "Smugglers".equals(cardData.getCardType())) {
            Smugglers tempCard = new Smugglers(
                    cardData.getLostCargo(),
                    cardData.getLostDays(),
                    new ArrayList<>(cardData.getCargo()),
                    cardData.getCannonStrength(),
                    cardData.getId(),
                    cardData.getLevel()
            );
            SmugglersTUIView cardView = new SmugglersTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            int linesRendered = 0;
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
                linesRendered++;
            }
            return linesRendered;
        }
        return 0;
    }

    public int renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, ChooseToAttackState state){
        Smugglers card = state.getCard();
        if(card != null){
            SmugglersTUIView cardView = new SmugglersTUIView();
            String cardArt = cardView.renderCard(card);
            String[] cardLines = cardArt.split("\\r?\\n");
            int linesRendered = 0;
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                linesRendered++;
            }
            return linesRendered;
        }
        return 0;
    }

    private String getBattleStatusMessage(GameStateSnapshot gameSnapshot, Player player) {
        Player currentPlayer = gameSnapshot.getRanking() != null && gameSnapshot.getCurrentPlayerIndex() >= 0 && gameSnapshot.getCurrentPlayerIndex() < gameSnapshot.getRanking().size() ? gameSnapshot.getRanking().get(gameSnapshot.getCurrentPlayerIndex()).getKey() : null;

        if (currentPlayer != null && currentPlayer.equals(player)) {
            return "🎯 YOUR TURN: Choose to attack the smugglers or flee!";
        } else if (currentPlayer != null) {
            return "⏳ Waiting for " + currentPlayer.getNickname() + " to decide whether to attack...";
        }
        return "";
    }

    public String renderAvailableCommands() {
        return """
                quit                   - Exit the game
                pass
                ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "⚔️ SMUGGLERS ATTACK - Choose to fight or flee! ⚔️";
    }
}
