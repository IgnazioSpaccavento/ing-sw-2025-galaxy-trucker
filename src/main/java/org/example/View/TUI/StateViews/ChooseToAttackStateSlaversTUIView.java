package org.example.View.TUI.StateViews;

import org.example.AdventureCard.Smugglers;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.Slavers.DefeatSlaversState;
import org.example.States.Slavers.SlaversState;
import org.example.States.Slavers.ChooseToAttackState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.SlaversTUIView;
import org.example.AdventureCard.Slavers;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ChooseToAttackStateSlaversTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public ChooseToAttackStateSlaversTUIView() {
        this.game = null;
        this.gameSnapshot = null;
    }

    public ChooseToAttackStateSlaversTUIView(Game game) {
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
            buffer.writeString(rightCol, ry++, "It's your turn to choose whether to attack the slavers!", TUIRenderer.COLOR_BRIGHT_CYAN);
        } else {
            buffer.writeString(rightCol, ry++, "Waiting for " + (currentPlayerNick != null ? currentPlayerNick : "player") + " to choose...", TUIRenderer.COLOR_BRIGHT_CYAN);
        }

        // State info:
        if (gameSnapshot != null && gameSnapshot.getSlaversCard() != null) {
            String statusMsg = getAttackDecisionStatusMessage(gameSnapshot, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderAttackDecisionInfo(buffer, rightCol, ry, maxY, gameSnapshot, player);
        }

    }

    private String getAttackDecisionStatusMessage(GameStateSnapshot gameSnapshot, Player player) {
        Player currentPlayer = gameSnapshot.getRanking() != null && gameSnapshot.getCurrentPlayerIndex() >= 0 && gameSnapshot.getCurrentPlayerIndex() < gameSnapshot.getRanking().size() ? gameSnapshot.getRanking().get(gameSnapshot.getCurrentPlayerIndex()).getKey() : null;

        if (currentPlayer != null && currentPlayer.equals(player)) {
            return "⚔️ YOUR TURN: Choose to attack the slavers or flee!";
        } else if (currentPlayer != null) {
            return "⏳ Waiting for " + currentPlayer.getNickname() + " to decide whether to attack or flee...";
        }
        return "";
    }

    private int renderAttackDecisionInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, GameStateSnapshot gameSnapshot, Player player) {
        if (currentY >= maxY - 10) return currentY;

        buffer.writeString(startX, currentY++, "⚔️ Attack Decision:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        // Opzioni disponibili
        buffer.writeString(startX + 2, currentY++, "📊 Your Options:", TUIRenderer.COLOR_CYAN);
        currentY++;

        // Opzione 1: Fuggire (pass)
        buffer.writeString(startX + 4, currentY++, "🏃 FLEE (pass):", TUIRenderer.COLOR_YELLOW);
        buffer.writeString(startX + 6, currentY++, "• Avoid the fight", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 6, currentY++, "• No rewards or penalties", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 6, currentY++, "• Continue your journey safely", TUIRenderer.COLOR_WHITE);
        currentY++;

        // Opzione 2: Attaccare (ready)
        buffer.writeString(startX + 4, currentY++, "⚔️ ATTACK (ready):", TUIRenderer.COLOR_RED);

        int credit = gameSnapshot.getSlaversCard() != null ? gameSnapshot.getSlaversCard().getCredit() : 0;
        int lostDays = gameSnapshot.getSlaversCard() != null ? gameSnapshot.getSlaversCard().getLostDays() : 0;

        buffer.writeString(startX + 6, currentY++, String.format("• Gain %d credit(s)", credit), TUIRenderer.COLOR_GREEN);
        buffer.writeString(startX + 6, currentY++, String.format("• Lose %d day(s)", lostDays), TUIRenderer.COLOR_RED);
        buffer.writeString(startX + 6, currentY++, "• Take the risk for rewards!", TUIRenderer.COLOR_WHITE);
        currentY++;

        // Informazioni sui slavers
        if (gameSnapshot.getSlaversCard() != null) {
            AdventureCardData cardData = gameSnapshot.getSlaversCard();
            buffer.writeString(startX + 2, currentY++, "👥 Slavers Information:", TUIRenderer.COLOR_CYAN);

            if (cardData.getCannonStrength() != null && cardData.getCannonStrength() > 0) {
                buffer.writeString(startX + 4, currentY++,
                        String.format("• Cannon Strength: %d", cardData.getCannonStrength()), TUIRenderer.COLOR_WHITE);
            }

            if (cardData.getNumLostAstronauts() != null && cardData.getNumLostAstronauts() > 0) {
                buffer.writeString(startX + 4, currentY++,
                        String.format("• Astronauts at risk: %d", cardData.getNumLostAstronauts()), TUIRenderer.COLOR_RED);
            }
        }

        // Raccomandazione strategica
        currentY++;
        buffer.writeString(startX + 2, currentY++, "💡 Strategic Considerations:", TUIRenderer.COLOR_YELLOW);
        buffer.writeString(startX + 4, currentY++, "• Do you need the credits?", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, "• Can you afford the time loss?", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, "• Is it worth the risk?", TUIRenderer.COLOR_WHITE);

        return currentY + 1;
    }

    public int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY){
        AdventureCardData cardData = gameSnapshot.getSlaversCard();
        if (cardData != null && "Slavers".equals(cardData.getCardType())) {
            Smugglers tempCard = new Smugglers(
                    cardData.getLostCargo(),
                    cardData.getLostDays(),
                    cardData.getCargos(),
                    cardData.getCannonStrength(),
                    cardData.getId(),
                    cardData.getLevel()
            );
            SlaversTUIView cardView = new SlaversTUIView();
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
        Slavers card = state.getCard();
        if(card != null){
            SlaversTUIView cardView = new SlaversTUIView();
            String cardArt = cardView.renderCard(card);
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

    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                pass - Flee from the slavers (avoid fight)
                ready - Attack the slavers (gain credit, lose days)
                """;
    }

    @Override
    public String getStateTitle() {
        return "⚔️ SLAVERS ENCOUNTER - Choose to fight or flee! ⚔️";
    }
}
