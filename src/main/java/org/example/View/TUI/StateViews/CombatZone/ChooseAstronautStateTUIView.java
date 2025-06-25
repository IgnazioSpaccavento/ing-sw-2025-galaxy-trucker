package org.example.View.TUI.StateViews.CombatZone;

import java.awt.Point;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.CombatZoneTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.StateViews.StateTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class ChooseAstronautStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    public ChooseAstronautStateTUIView() {
        this.gameSnapshot = null;
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            buffer.writeString(2, startY + 1, "Waiting for game data...", TUIRenderer.COLOR_WHITE);
            return;
        }

        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;

        // Colonna sinistra - Navi
        int leftCol = startX;
        int y = currentY;
        buffer.writeString(leftCol, y++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        y++;

        // Nave del giocatore
        buffer.writeString(leftCol, y++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
        for (String line : playerShipArt) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;

        // Navi nemiche
        buffer.writeString(leftCol, y++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
        if (gameSnapshot.getOtherPlayersShips() != null) {
            for (Map.Entry<String, PlayerShipData> entry : gameSnapshot.getOtherPlayersShips().entrySet()) {
                if (y >= maxY) break;
                String enemyNickname = entry.getKey();
                PlayerShipData enemyShipData = entry.getValue();
                buffer.writeString(leftCol, y++, enemyNickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                String[] enemyShipArt = renderCompactEnemyShipFromData(enemyShipData).split("\\r?\\n");
                for (String line : enemyShipArt) {
                    if (y >= maxY) break;
                    buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
                }
                y++;
            }
        }

        // Dettagli nave
        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // Colonna centrale - Informazioni
        int infoCol = leftCol + 60;
        int infoY = startY + 1;

        // Comandi disponibili
        infoY++;
        buffer.writeString(infoCol, infoY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(infoCol + 2, infoY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        infoY++;

        // Stato attuale
        String statusMsg = getAstronautSelectionStatusMessage(player);
        if (!statusMsg.isEmpty()) {
            buffer.writeString(infoCol, infoY++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
            infoY++;
        }
        infoY = renderAstronautSelectionInfo(buffer, infoCol, infoY, maxY, player);

        // --- STAMPA CARTA COMBAT ZONE ---
        AdventureCardData combatZoneCardData = gameSnapshot.getCombatZoneCard();
        int cardCol = infoCol + 90;
        int cardY = startY + 1;
        if (combatZoneCardData != null) {
            CombatZoneTUIView cardView = new CombatZoneTUIView();
            String cardArt = cardView.renderCardData(combatZoneCardData);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (String line : cardLines) {
                if (cardY >= maxY) break;
                buffer.writeString(cardCol, cardY++, line, TUIRenderer.COLOR_BRIGHT_RED);
            }
        }
    }

    private String getAstronautSelectionStatusMessage(Player player) {
        if (gameSnapshot == null) {
            return "👨‍🚀 Astronaut selection in progress...";
        }

        try {
            if (isPlayerTurn(player)) {
                int remaining = getRemainingAstronautsToSelect();
                if (remaining > 0) {
                    return String.format("💀 ZONE 2 PENALTY: Select %d more astronaut(s) for removal!", remaining);
                } else {
                    return "✅ Ready to confirm astronaut removal!";
                }
            } else {
                String weakPlayerName = gameSnapshot.getAstronautWeakPlayer();
                if (weakPlayerName != null) {
                    return String.format("⏳ WAITING: %s is selecting astronauts for removal", weakPlayerName);
                } else {
                    return "⏳ WAITING: Another player is selecting astronauts for removal";
                }
            }
        } catch (Exception e) {
            return "👨‍🚀 Astronaut selection in progress...";
        }
    }

    private int renderAstronautSelectionInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "👨‍🚀 Astronaut Removal Penalty:", TUIRenderer.COLOR_BRIGHT_RED);
        currentY++;

        // Informazioni generali sulla penalità
        String weakPlayerName = gameSnapshot.getAstronautWeakPlayer();
        if (weakPlayerName != null) {
            buffer.writeString(startX + 2, currentY++, String.format("Penalized Player: %s", weakPlayerName), TUIRenderer.COLOR_RED);
        }

        // Progresso rimozione astronauti
        int required = getAstronautsToRemove();
        int selected = getAstronautsRemoved();
        String progressColor = selected >= required ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_YELLOW;

        buffer.writeString(startX + 2, currentY++, String.format("Astronauts to remove: %d", required), TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 2, currentY++, String.format("Progress: %d/%d selected", selected, required), progressColor);
        currentY++;

        // Stato delle cabine e astronauti
        if (isPlayerTurn(player)) {
            currentY = renderPlayerCabins(buffer, startX, currentY, maxY, player);
        }

        // Istruzioni
        if (isPlayerTurn(player) && currentY < maxY - 3) {
            currentY = renderAstronautInstructions(buffer, startX, currentY, maxY);
        }

        return currentY;
    }

    private int renderPlayerCabins(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 10) return currentY;

        buffer.writeString(startX + 2, currentY++, "🏠 Your Cabins and Astronauts:", TUIRenderer.COLOR_CYAN);

        List<MutablePair<Component, Point>> cabins = player.getShip().getComponentType(Cabine.class);
        Map<String, Integer> tempSelections = getPlayerTempSelections(player.getNickname());

        if (cabins.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "• No cabins on your ship", TUIRenderer.COLOR_BRIGHT_BLACK);
        } else {
            for (int i = 0; i < cabins.size() && currentY < maxY - 3; i++) {
                Cabine cabin = (Cabine) cabins.get(i).getKey();
                Point position = cabins.get(i).getValue();

                int totalAstronauts = cabin.getNumAstronauts();
                String cabinKey = position.x + "," + position.y;
                int selectedForRemoval = tempSelections.getOrDefault(cabinKey, 0);
                int remaining = totalAstronauts - selectedForRemoval;

                String cabinInfo = String.format("Cabin %d at (%d,%d):", i + 1, position.x, position.y);
                buffer.writeString(startX + 4, currentY++, cabinInfo, TUIRenderer.COLOR_WHITE);

                String astronautInfo;
                String statusColor;
                if (selectedForRemoval > 0) {
                    astronautInfo = String.format("  Astronauts: %d total, %d selected for removal, %d remaining",
                            totalAstronauts, selectedForRemoval, remaining);
                    statusColor = TUIRenderer.COLOR_RED;
                } else {
                    astronautInfo = String.format("  Astronauts: %d total (none selected)", totalAstronauts);
                    statusColor = TUIRenderer.COLOR_BRIGHT_WHITE;
                }

                buffer.writeString(startX + 4, currentY++, astronautInfo, statusColor);

                // Indicazione se la cabina può essere selezionata
                if (totalAstronauts > 0) {
                    if (selectedForRemoval < totalAstronauts) {
                        buffer.writeString(startX + 6, currentY++, "→ Click to select astronaut for removal", TUIRenderer.COLOR_GREEN);
                    } else {
                        buffer.writeString(startX + 6, currentY++, "→ Click to deselect all astronauts", TUIRenderer.COLOR_YELLOW);
                    }
                } else {
                    buffer.writeString(startX + 6, currentY++, "→ No astronauts to remove", TUIRenderer.COLOR_BRIGHT_BLACK);
                }

                if (i < cabins.size() - 1) currentY++; // Spazio tra cabine
            }
        }

        return currentY + 1;
    }

    private int renderAstronautInstructions(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 5) return currentY;

        buffer.writeString(startX + 2, currentY++, "📝 Instructions:", TUIRenderer.COLOR_CYAN);
        buffer.writeString(startX + 4, currentY++, "• Use 'choose cabin <cabin_index>' to select/deselect astronauts", TUIRenderer.COLOR_GREEN);
        buffer.writeString(startX + 4, currentY++, "• Click multiple times to select multiple astronauts from same cabin", TUIRenderer.COLOR_GREEN);

        if (canFinish()) {
            buffer.writeString(startX + 4, currentY++, "• Use 'ready' to confirm astronaut removal", TUIRenderer.COLOR_BRIGHT_GREEN);
        } else {
            int remaining = getRemainingAstronautsToSelect();
            buffer.writeString(startX + 4, currentY++, String.format("• Select %d more astronaut(s) before you can finish", remaining), TUIRenderer.COLOR_RED);
        }

        return currentY + 1;
    }

    // --- Helper methods for snapshot data ---

    private boolean isPlayerTurn(Player player) {
        String weakPlayer = gameSnapshot.getAstronautWeakPlayer();
        return weakPlayer != null && weakPlayer.equals(player.getNickname());
    }

    private int getAstronautsToRemove() {
        return gameSnapshot.getAstronautsToRemove() != null ? gameSnapshot.getAstronautsToRemove() : 0;
    }

    private int getAstronautsRemoved() {
        return gameSnapshot.getAstronautsRemoved() != null ? gameSnapshot.getAstronautsRemoved() : 0;
    }

    private int getRemainingAstronautsToSelect() {
        return getAstronautsToRemove() - getAstronautsRemoved();
    }

    private boolean canFinish() {
        return gameSnapshot.getCanFinishAstronautRemoval() != null ? gameSnapshot.getCanFinishAstronautRemoval() : false;
    }

    private Map<String, Integer> getPlayerTempSelections(String playerNickname) {
        if (gameSnapshot.getTempAstronautSelections() != null) {
            return gameSnapshot.getTempAstronautSelections().getOrDefault(playerNickname, Collections.emptyMap());
        }
        return Collections.emptyMap();
    }

    private String renderCompactEnemyShipFromData(PlayerShipData shipData) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  Credits: %d, Astronauts: %d\n", shipData.getCredit(), shipData.getNumAstronaut()));
        sb.append(String.format("  Exposed Connectors: %d", shipData.getExposedConnectors()));
        return sb.toString();
    }

    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                choose cabin <row> <col> - Select/deselect astronaut from cabin
                ready - Confirm astronaut removal (when enough selected)
                """;
    }

    @Override
    public String getStateTitle() {
        return "👨‍🚀 CHOOSE ASTRONAUT - Zone 2 astronaut removal penalty! 👨‍🚀";
    }
}