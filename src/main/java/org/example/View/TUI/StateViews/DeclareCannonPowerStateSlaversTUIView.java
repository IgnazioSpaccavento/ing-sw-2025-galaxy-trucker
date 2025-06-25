package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.SlaversTUIView;
import org.example.AdventureCard.Slavers;
import java.util.List;
import org.example.View.TUI.CircularGameBoardTUIView;

public class DeclareCannonPowerStateSlaversTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;


    public DeclareCannonPowerStateSlaversTUIView(Game game) {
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

        // Colonna destra
        int rightCol = screenWidth / 2 - 30; // Moved further left to avoid flight dashboard overlap
        int ry = startY + 1;

        // Carta (a sinistra)
        int cardStartX = rightCol;
        int cardHeight = 0;
        if (gameSnapshot != null && gameSnapshot.getSlaversCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, cardStartX, ry, maxY);
        }

        // Comandi disponibili (a destra della carta)
        int commandsStartX = cardStartX + 35; // Posiziona i comandi a destra della carta
        int commandsY = ry; // Inizia alla stessa altezza della carta
        buffer.writeString(commandsStartX, commandsY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(commandsStartX + 2, commandsY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }

        // Informazioni di stato (sotto carta e comandi)
        int infoStartY = Math.max(ry + cardHeight, commandsY) + 2; // Prende il massimo tra fine carta e fine comandi + 2 righe
        Double currentCannonPower = gameSnapshot.getCannonPower();
        String currentPlayerNick = gameSnapshot.getCurrentPlayer().getNickname();
        String terminalPlayer = player.getNickname();

        if (currentPlayerNick != null && !player.getNickname().equals(currentPlayerNick)) {
            buffer.writeString(cardStartX, infoStartY++, "🎯 " + currentPlayerNick + "'s turn", TUIRenderer.COLOR_BRIGHT_BLUE);
        }
        else if (currentPlayerNick.equals(terminalPlayer)){
            buffer.writeString(cardStartX, infoStartY++, "🎯 It's your turn!", TUIRenderer.COLOR_BRIGHT_GREEN);
        }

        if (currentPlayerNick.equals(terminalPlayer)) {
            int enemyPower = gameSnapshot.getEnemyPower();
            int singlePower = player.getShip().getSingleEngineStrength();
            currentCannonPower += singlePower;
            buffer.writeString(cardStartX, infoStartY++, String.format("🎯 Cannon Power: (%.1f / %d)", currentCannonPower, enemyPower), TUIRenderer.COLOR_BRIGHT_CYAN);
            buffer.writeString(cardStartX, infoStartY++, String.format("🔋 Batteries needed: %d", gameSnapshot.getNeededBatteries()), TUIRenderer.COLOR_BRIGHT_CYAN);
        }

        // Render game board and color legend using the dedicated class
        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    public int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY){
        AdventureCardData cardData = gameSnapshot.getSlaversCard();
        if (cardData != null && "Slavers".equals(cardData.getCardType())) {
            Slavers tempCard = new Slavers(
                    cardData.getLostCargo() != null ? cardData.getLostCargo().intValue() : 0,
                    cardData.getLostDays() != null ? cardData.getLostDays().intValue() : 0,
                    cardData.getCredit() != null ? cardData.getCredit().intValue() : 0,
                    cardData.getCannonStrength() != null ? cardData.getCannonStrength().intValue() : 0,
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

    public String renderAvailableCommands() {
        return """
                choose battery <row> <col>             - Select/deselect battery for cannon power
                declare double cannon <row> <col>      - Select/deselect double cannon
                ready                                  - Finish
                quit                                   - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "🔫 SLAVERS CANNON POWER 🔫";
    }
}
