package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.CombatZone.ZoneTwo.ChooseAstronautState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.CombatZoneTUIView;
import org.example.AdventureCard.CombatZone;
import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.awt.Point;
import java.util.HashMap;
import java.util.List;

public class ChooseAstronautStateTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public ChooseAstronautStateTUIView() {
        this.game = null;
        this.gameSnapshot = null;
    }

    public ChooseAstronautStateTUIView(Game game) {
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

        // Dettagli nave
        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // Colonna destra - Carta e Info
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        ChooseAstronautState astronautState = null;
        if(game != null && game.getCurrState() instanceof ChooseAstronautState)
            astronautState = (ChooseAstronautState) game.getCurrState();

        // Carta Combat Zone
        if (gameSnapshot != null && gameSnapshot.getCombatZoneCard() != null) {
            renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
        }
        else if (astronautState != null && astronautState.getCard() != null) {
            renderCardFromState(buffer, rightCol, ry, maxY, astronautState.getCard());
            ry += 12;
        }

        // Comandi disponibili
        ry++;
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        // Stato attuale
        if (astronautState != null) {
            String statusMsg = getAstronautSelectionStatusMessage(astronautState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderAstronautSelectionInfo(buffer, rightCol, ry, maxY, astronautState, player);
        }
    }

    private String getAstronautSelectionStatusMessage(ChooseAstronautState astronautState, Player player) {
        try {
            if (astronautState.isPlayerTurn(player)) {
                int remaining = astronautState.getRemainingAstronautsToSelect();
                if (remaining > 0) {
                    return String.format("💀 ZONE 2 PENALTY: Select %d more astronaut(s) for removal!", remaining);
                } else {
                    return "✅ Ready to confirm astronaut removal!";
                }
            } else {
                Player weakPlayer = astronautState.getPlayerWeak();
                String weakPlayerName = weakPlayer != null ? weakPlayer.getNickname() : "Unknown";
                return String.format("⏳ WAITING: %s is selecting astronauts for removal", weakPlayerName);
            }
        } catch (Exception e) {
            return "👨‍🚀 Astronaut selection in progress...";
        }
    }

    private int renderAstronautSelectionInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, ChooseAstronautState astronautState, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "👨‍🚀 Astronaut Removal Penalty:", TUIRenderer.COLOR_BRIGHT_RED);
        currentY++;

        // Informazioni generali sulla penalità
        Player weakPlayer = astronautState.getPlayerWeak();
        if (weakPlayer != null) {
            buffer.writeString(startX + 2, currentY++, String.format("Penalized Player: %s", weakPlayer.getNickname()), TUIRenderer.COLOR_RED);
        }

        // Progresso rimozione astronauti
        int required = astronautState.getAstronautsToRemove();
        int selected = astronautState.getAstronautsRemoved();
        String progressColor = selected >= required ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_YELLOW;

        buffer.writeString(startX + 2, currentY++, String.format("Astronauts to remove: %d", required), TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 2, currentY++, String.format("Progress: %d/%d selected", selected, required), progressColor);
        currentY++;

        // Stato delle cabine e astronauti
        if (astronautState.isPlayerTurn(player)) {
            currentY = renderPlayerCabins(buffer, startX, currentY, maxY, astronautState, player);
        }

        // Istruzioni
        if (astronautState.isPlayerTurn(player) && currentY < maxY - 3) {
            currentY = renderAstronautInstructions(buffer, startX, currentY, maxY, astronautState);
        }

        return currentY;
    }

    private int renderPlayerCabins(TUIScreenBuffer buffer, int startX, int currentY, int maxY, ChooseAstronautState astronautState, Player player) {
        if (currentY >= maxY - 10) return currentY;

        buffer.writeString(startX + 2, currentY++, "🏠 Your Cabins and Astronauts:", TUIRenderer.COLOR_CYAN);

        List<MutablePair<Component, Point>> cabins = player.getShip().getComponentType(Cabine.class);
        HashMap<Cabine, Integer> tempSelections = astronautState.getTempAstronauts();

        if (cabins.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "• No cabins on your ship", TUIRenderer.COLOR_BRIGHT_BLACK);
        } else {
            for (int i = 0; i < cabins.size() && currentY < maxY - 3; i++) {
                Cabine cabin = (Cabine) cabins.get(i).getKey();
                Point position = cabins.get(i).getValue();

                int totalAstronauts = cabin.getNumAstronauts();
                int selectedForRemoval = tempSelections.getOrDefault(cabin, 0);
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

    private int renderAstronautInstructions(TUIScreenBuffer buffer, int startX, int currentY, int maxY, ChooseAstronautState astronautState) {
        if (currentY >= maxY - 5) return currentY;

        buffer.writeString(startX + 2, currentY++, "📝 Instructions:", TUIRenderer.COLOR_CYAN);
        buffer.writeString(startX + 4, currentY++, "• Use 'choose cabin <cabin_index>' to select/deselect astronauts", TUIRenderer.COLOR_GREEN);
        buffer.writeString(startX + 4, currentY++, "• Click multiple times to select multiple astronauts from same cabin", TUIRenderer.COLOR_GREEN);

        if (astronautState.canFinish()) {
            buffer.writeString(startX + 4, currentY++, "• Use 'ready' to confirm astronaut removal", TUIRenderer.COLOR_BRIGHT_GREEN);
        } else {
            int remaining = astronautState.getRemainingAstronautsToSelect();
            buffer.writeString(startX + 4, currentY++, String.format("• Select %d more astronaut(s) before you can finish", remaining), TUIRenderer.COLOR_RED);
        }

        return currentY + 1;
    }

    private void renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getCombatZoneCard();
        if (cardData != null && "CombatZone".equals(cardData.getCardType())) {
            // Render basic combat zone info since we can't recreate the full card
            buffer.writeString(cardStartX, cardStartY, "⚔️ COMBAT ZONE CARD ⚔️", TUIRenderer.COLOR_BRIGHT_RED);
            buffer.writeString(cardStartX, cardStartY + 1, "Astronaut Removal Phase", TUIRenderer.COLOR_WHITE);
        }
    }

    private void renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, CombatZone card) {
        if(card != null){
            try {
                CombatZoneTUIView cardView = new CombatZoneTUIView();
                String cardArt = cardView.renderCard(card);
                String[] cardLines = cardArt.split("\\r?\\n");
                for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                    buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_RED);
                }
            } catch (Exception e) {
                buffer.writeString(cardStartX, cardStartY, "⚔️ Combat Zone - Astronaut Removal", TUIRenderer.COLOR_BRIGHT_RED);
            }
        } else {
            buffer.writeString(cardStartX, cardStartY, "⚔️ Combat Zone - Astronaut Removal", TUIRenderer.COLOR_BRIGHT_RED);
        }
    }

    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                choose cabin <cabin_index> - Select/deselect astronaut from cabin
                ready - Confirm astronaut removal (when enough selected)
                """;
    }

    @Override
    public String getStateTitle() {
        return "👨‍🚀 CHOOSE ASTRONAUT - Zone 2 astronaut removal penalty! 👨‍🚀";
    }
}