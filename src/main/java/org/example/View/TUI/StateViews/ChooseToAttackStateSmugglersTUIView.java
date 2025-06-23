package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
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

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;
        // Comandi disponibili
        buffer.writeString(rightCol, ry++, "\uD83D\uDCA1 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;
        // Info di stato (sposto qui tutte le info che erano già stampate a schermo, se presenti)
        // Ad esempio: dettagli attacco, messaggi, ecc. (aggiungi qui la logica specifica del tuo stato)
        buffer.writeString(rightCol, ry++, "[State details coming soon]", TUIRenderer.COLOR_BRIGHT_YELLOW);
    }

    private String getBattleStatusMessage(ChooseToAttackState attackState, Player player) {
        Player currentPlayer = attackState.getCurrentPlayerObject();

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
