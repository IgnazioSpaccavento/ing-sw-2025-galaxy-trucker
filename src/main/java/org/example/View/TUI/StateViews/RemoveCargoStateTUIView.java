package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.CombatZone.ZoneTwo.RemoveCargoState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.CombatZoneTUIView;
import org.example.AdventureCard.CombatZone;
import org.example.Components.BatteryComponent;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.awt.Color;
import java.awt.Point;
import java.util.HashMap;
import java.util.List;

public class RemoveCargoStateTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public RemoveCargoStateTUIView(Game game) {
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
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        RemoveCargoState cargoState = null;
        if(game != null && game.getCurrState() instanceof RemoveCargoState)
            cargoState = (RemoveCargoState) game.getCurrState();

        // Carta Combat Zone
        if (gameSnapshot != null && gameSnapshot.getCombatZoneCard() != null) {
            // Verify we're in the correct state
            if (!"RemoveCargoState".equals(gameSnapshot.getStateName())) {
                buffer.writeString(rightCol, ry++, "⚠️ Wrong state: " + gameSnapshot.getStateName(), TUIRenderer.COLOR_RED);
                ry++;
                return;
            }

            int cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        }
        else if (cargoState != null && cargoState.getCard() != null) {
            renderCardFromState(buffer, rightCol, ry, maxY, cargoState.getCard());
            ry += 12;
        }

        // Comandi disponibili
        buffer.writeString(rightCol, ry++, "\uD83D\uDCA1 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        if (cargoState != null) {
            String statusMsg = getCargoRemovalStatusMessage(cargoState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderCargoRemovalInfo(buffer, rightCol, ry, maxY, cargoState, player);
        }
    }

    private String getCargoRemovalStatusMessage(RemoveCargoState cargoState, Player player) {
        try {
            if (cargoState.isPlayerTurn(player)) {
                if (cargoState.canRemoveCargo()) {
                    return "💀 ZONE 2 PENALTY: Remove required cargo!";
                } else if (cargoState.canRemoveBattery()) {
                    return "🔋 ZONE 2 PENALTY: Remove required batteries!";
                } else {
                    return "✅ Ready to confirm penalty completion!";
                }
            } else {
                Player weakPlayer = cargoState.getPlayerWeak();
                String weakPlayerName = weakPlayer != null ? weakPlayer.getNickname() : "Unknown";
                return String.format("⏳ WAITING: %s is paying zone 2 penalty", weakPlayerName);
            }
        } catch (Exception e) {
            return "💀 Zone 2 penalty in progress...";
        }
    }

    private int renderCargoRemovalInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, RemoveCargoState cargoState, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "💀 Zone 2 Combat Penalty:", TUIRenderer.COLOR_BRIGHT_RED);
        currentY++;

        // Informazioni generali sulla penalità
        Player weakPlayer = cargoState.getPlayerWeak();
        if (weakPlayer != null) {
            buffer.writeString(startX + 2, currentY++, String.format("Penalized Player: %s", weakPlayer.getNickname()), TUIRenderer.COLOR_RED);
            currentY++;
        }

        // Fase attuale
        String currentPhase = cargoState.canRemoveCargo() ? "REMOVING CARGO" : "REMOVING BATTERIES";
        buffer.writeString(startX + 2, currentY++, String.format("Current Phase: %s", currentPhase), TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY++;

        // Cargo da rimuovere
        currentY = renderCargoRequirements(buffer, startX, currentY, maxY, cargoState);

        // Battery da rimuovere (se applicabile)
        if (cargoState.isCargoAllRemoved()) {
            currentY = renderBatteryRequirements(buffer, startX, currentY, maxY, cargoState);
        }

        // Stato del giocatore se è il suo turno
        if (cargoState.isPlayerTurn(player) && currentY < maxY - 8) {
            currentY = renderPlayerCargoAndBatteries(buffer, startX, currentY, maxY, player);
        }

        return currentY;
    }

    private int renderCargoRequirements(TUIScreenBuffer buffer, int startX, int currentY, int maxY, RemoveCargoState cargoState) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX + 2, currentY++, "📦 Cargo Removal Requirements:", TUIRenderer.COLOR_CYAN);

        HashMap<Color, Integer> cargoToRemove = cargoState.getCargoToRemove();
        HashMap<Color, Integer> cargoRemoved = cargoState.getCargoRemoved();

        if (cargoToRemove.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "• No cargo removal required", TUIRenderer.COLOR_BRIGHT_BLACK);
        } else {
            for (Color color : cargoToRemove.keySet()) {
                if (currentY >= maxY - 3) break;
                int required = cargoToRemove.get(color);
                int removed = cargoRemoved.getOrDefault(color, 0);
                String colorName = getColorName(color);
                String colorCode = getColorCode(color);
                String status = removed >= required ? "✅" : "❌";

                buffer.writeString(startX + 4, currentY++, String.format("%s %s: %d/%d removed",
                        status, colorName, removed, required), colorCode);
            }
        }

        // Progresso totale cargo
        int totalRequired = cargoState.getTotalCargoToRemove();
        int totalRemoved = cargoState.getTotalCargoRemoved();
        String progressColor = totalRemoved >= totalRequired ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_YELLOW;
        buffer.writeString(startX + 4, currentY++, String.format("Total Progress: %d/%d cargo", totalRemoved, totalRequired), progressColor);

        return currentY + 1;
    }

    private int renderBatteryRequirements(TUIScreenBuffer buffer, int startX, int currentY, int maxY, RemoveCargoState cargoState) {
        if (currentY >= maxY - 6) return currentY;

        buffer.writeString(startX + 2, currentY++, "🔋 Battery Removal Requirements:", TUIRenderer.COLOR_CYAN);

        int batteryRequired = cargoState.getTotalBatteryToRemove();
        int batteryRemoved = cargoState.getTotalBatteryRemoved();
        String progressColor = batteryRemoved >= batteryRequired ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_YELLOW;

        buffer.writeString(startX + 4, currentY++, String.format("Batteries to remove: %d", batteryRequired), TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, String.format("Progress: %d/%d batteries", batteryRemoved, batteryRequired), progressColor);

        // Mostra batterie selezionate per rimozione
        HashMap<BatteryComponent, Integer> batteryRemovalMap = cargoState.getBatteryRemoved();
        if (!batteryRemovalMap.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "Selected for removal:", TUIRenderer.COLOR_WHITE);
            for (BatteryComponent battery : batteryRemovalMap.keySet()) {
                if (currentY >= maxY - 2) break;
                int count = batteryRemovalMap.get(battery);
                if (count > 0) {
                    buffer.writeString(startX + 6, currentY++, String.format("• %s: %d batteries",
                            battery.getClass().getSimpleName(), count), TUIRenderer.COLOR_RED);
                }
            }
        }

        return currentY + 1;
    }

    private int renderPlayerCargoAndBatteries(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX + 2, currentY++, "🎒 Your Current Resources:", TUIRenderer.COLOR_CYAN);

        // Cargo holds del giocatore
        List<MutablePair<Component, Point>> cargoHolds = player.getShip().getComponentType(CargoHold.class);
        if (!cargoHolds.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "Cargo Holds:", TUIRenderer.COLOR_WHITE);
            for (int i = 0; i < cargoHolds.size() && currentY < maxY - 3; i++) {
                CargoHold cargoHold = (CargoHold) cargoHolds.get(i).getKey();
                Point position = cargoHolds.get(i).getValue();

                String cargoContent = renderCargoHoldContent(cargoHold);
                buffer.writeString(startX + 6, currentY++, String.format("Hold %d at (%d,%d): %s",
                        i + 1, position.x, position.y, cargoContent), TUIRenderer.COLOR_BRIGHT_WHITE);
            }
        }

        // Battery components del giocatore (se è fase battery)
        if (currentY < maxY - 4) {
            List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
            if (!batteries.isEmpty()) {
                buffer.writeString(startX + 4, currentY++, "Battery Components:", TUIRenderer.COLOR_WHITE);
                for (int i = 0; i < batteries.size() && currentY < maxY - 2; i++) {
                    BatteryComponent battery = (BatteryComponent) batteries.get(i).getKey();
                    Point position = batteries.get(i).getValue();

                    buffer.writeString(startX + 6, currentY++, String.format("%s at (%d,%d): %d available",
                            battery.getClass().getSimpleName(), position.x, position.y, battery.getAvailability()), TUIRenderer.COLOR_YELLOW);
                }
            }
        }

        return currentY + 1;
    }

    private String renderCargoHoldContent(CargoHold cargoHold) {
        if (cargoHold.getCargo().isEmpty()) {
            return "Empty";
        }

        StringBuilder content = new StringBuilder();
        HashMap<Color, Integer> cargoCount = new HashMap<>();

        // Conta i cargo per colore
        for (Color cargo : cargoHold.getCargo()) {
            cargoCount.put(cargo, cargoCount.getOrDefault(cargo, 0) + 1);
        }

        boolean first = true;
        for (Color color : cargoCount.keySet()) {
            if (!first) content.append(", ");
            content.append(String.format("%dx%s", cargoCount.get(color), getColorName(color)));
            first = false;
        }

        return content.toString();
    }

    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.YELLOW)) return "Yellow";
        if (color.equals(Color.MAGENTA)) return "Purple";
        if (color.equals(Color.CYAN)) return "Cyan";
        if (color.equals(Color.ORANGE)) return "Orange";
        if (color.equals(Color.PINK)) return "Pink";
        return "Unknown";
    }

    private String getColorCode(Color color) {
        if (color.equals(Color.RED)) return TUIRenderer.COLOR_RED;
        if (color.equals(Color.BLUE)) return TUIRenderer.COLOR_BLUE;
        if (color.equals(Color.GREEN)) return TUIRenderer.COLOR_GREEN;
        if (color.equals(Color.YELLOW)) return TUIRenderer.COLOR_YELLOW;
        if (color.equals(Color.MAGENTA)) return TUIRenderer.COLOR_PURPLE;
        if (color.equals(Color.CYAN)) return TUIRenderer.COLOR_CYAN;
        return TUIRenderer.COLOR_WHITE;
    }

    private int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getCombatZoneCard();
        if (cardData != null && "CombatZone".equals(cardData.getCardType())) {
            // Render basic combat zone info since we can't recreate the full card
            buffer.writeString(cardStartX, cardStartY, "⚔️ COMBAT ZONE CARD ⚔️", TUIRenderer.COLOR_BRIGHT_RED);
            buffer.writeString(cardStartX, cardStartY + 1, "Zone 2 Penalty Phase", TUIRenderer.COLOR_WHITE);
            return 2;
        }
        return 0;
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
                buffer.writeString(cardStartX, cardStartY, "⚔️ Combat Zone - Zone 2 Penalty", TUIRenderer.COLOR_BRIGHT_RED);
            }
        } else {
            buffer.writeString(cardStartX, cardStartY, "⚔️ Combat Zone - Zone 2 Penalty", TUIRenderer.COLOR_BRIGHT_RED);
        }
    }

    public String renderAvailableCommands() {
        return """
                quit                                - Exit the game
                remove cargo <color> <row> <col>    - Remove cargo from hold
                add cargo <color> <row> <col>       - Add cargo back to hold
                remove battery <row> <col>          - Select battery for removal
                ready                               - Finish
                """;
    }

    @Override
    public String getStateTitle() {
        return "📦 REMOVE CARGO 📦";
    }
}
