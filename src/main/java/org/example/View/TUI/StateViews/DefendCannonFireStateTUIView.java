package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.CombatZone.ZoneThree.DefendCannonFireState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.CombatZoneTUIView;
import org.example.AdventureCard.CombatZone;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.Components.Shield;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.Dimension;

import java.awt.Point;
import java.util.List;

public class DefendCannonFireStateTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public DefendCannonFireStateTUIView() {
        this.game = null;
        this.gameSnapshot = null;
    }

    public DefendCannonFireStateTUIView(Game game) {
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

        DefendCannonFireState defenseState = null;
        if(game != null && game.getCurrState() instanceof DefendCannonFireState)
            defenseState = (DefendCannonFireState) game.getCurrState();

        // Carta Combat Zone
        if (gameSnapshot != null && gameSnapshot.getCombatZoneCard() != null) {
            // Verify we're in the correct state
            if (!"DefendCannonFireState".equals(gameSnapshot.getStateName())) {
                buffer.writeString(rightCol, ry++, "⚠️ Wrong state: " + gameSnapshot.getStateName(), TUIRenderer.COLOR_RED);
                ry++;
                return;
            }

            int cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        }
        else if (defenseState != null && defenseState.getCard() != null) {
            renderCardFromState(buffer, rightCol, ry, maxY, defenseState.getCard());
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
        if (defenseState != null) {
            String statusMsg = getCannonDefenseStatusMessage(defenseState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderCannonDefenseInfo(buffer, rightCol, ry, maxY, defenseState, player);
        }
    }

    private String getCannonDefenseStatusMessage(DefendCannonFireState defenseState, Player player) {
        try {
            if (defenseState.isPlayerTurn(player)) {
                if (defenseState.isChooseShipPart()) {
                    return "💥 CANNON HIT! Choose which ship part to lose!";
                } else if (defenseState.needsDiceThrow()) {
                    return "🎲 YOUR TURN: Throw dice to defend against cannon fire!";
                } else if (defenseState.canUseShield()) {
                    return "🛡️ OPTION: Use shield or take damage!";
                } else {
                    return "💀 ZONE 3 PENALTY: Defending against cannon fire!";
                }
            } else {
                Player weakPlayer = defenseState.getPlayerWeak();
                String weakPlayerName = weakPlayer != null ? weakPlayer.getNickname() : "Unknown";
                return String.format("⏳ WAITING: %s is defending against cannon fire", weakPlayerName);
            }
        } catch (Exception e) {
            return "🛡️ Cannon fire defense in progress...";
        }
    }

    private int renderCannonDefenseInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, DefendCannonFireState defenseState, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "🛡️ Zone 3 Cannon Fire Defense:", TUIRenderer.COLOR_BRIGHT_RED);
        currentY++;

        // Informazioni generali
        Player weakPlayer = defenseState.getPlayerWeak();
        if (weakPlayer != null) {
            buffer.writeString(startX + 2, currentY++, String.format("Target Player: %s", weakPlayer.getNickname()), TUIRenderer.COLOR_RED);
        }

        // Progresso cannon fires
        int remaining = defenseState.getRemainingCannonFires();
        buffer.writeString(startX + 2, currentY++, String.format("Remaining Cannon Fires: %d", remaining), TUIRenderer.COLOR_WHITE);
        currentY++;

        // Cannon fire attuale
        currentY = renderCurrentCannonFire(buffer, startX, currentY, maxY, defenseState);

        // Stato del giocatore se è il suo turno
        if (defenseState.isPlayerTurn(player)) {
            if (defenseState.isChooseShipPart()) {
                currentY = renderShipPartChoice(buffer, startX, currentY, maxY, defenseState);
            } else {
                currentY = renderDefenseOptions(buffer, startX, currentY, maxY, defenseState, player);
            }
        }

        return currentY;
    }

    private int renderCurrentCannonFire(TUIScreenBuffer buffer, int startX, int currentY, int maxY, DefendCannonFireState defenseState) {
        if (currentY >= maxY - 8) return currentY;

        CannonFire currentCannonFire = defenseState.getCurrentCannonFire();
        if (currentCannonFire == null) {
            buffer.writeString(startX + 2, currentY++, "🎯 No active cannon fire", TUIRenderer.COLOR_BRIGHT_GREEN);
            return currentY + 1;
        }

        buffer.writeString(startX + 2, currentY++, "🎯 Current Cannon Fire:", TUIRenderer.COLOR_CYAN);

        String directionName = getDirectionName(currentCannonFire.getDirection().getDirection());
        buffer.writeString(startX + 4, currentY++, String.format("Direction: %s", directionName), TUIRenderer.COLOR_WHITE);

        String dimensionText = currentCannonFire.getDimension() == Dimension.BIG ? "BIG (Shield cannot block)" : "SMALL (Shield can block)";
        String dimensionColor = currentCannonFire.getDimension() == Dimension.BIG ? TUIRenderer.COLOR_RED : TUIRenderer.COLOR_GREEN;
        buffer.writeString(startX + 4, currentY++, String.format("Size: %s", dimensionText), dimensionColor);

        // Risultato dadi se disponibile
        int diceResult = defenseState.getDices();
        if (diceResult != -1) {
            buffer.writeString(startX + 4, currentY++, String.format("Dice Result: %d", diceResult), TUIRenderer.COLOR_BRIGHT_YELLOW);
        }

        return currentY + 1;
    }

    private int renderShipPartChoice(TUIScreenBuffer buffer, int startX, int currentY, int maxY, DefendCannonFireState defenseState) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX + 2, currentY++, "💥 Ship Part Hit - Choose What to Lose:", TUIRenderer.COLOR_RED);

        List<List<Point>> shipParts = defenseState.getShipPart();
        if (shipParts != null && !shipParts.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "Available choices:", TUIRenderer.COLOR_WHITE);
            for (int i = 0; i < Math.min(shipParts.size(), 5) && currentY < maxY - 2; i++) {
                List<Point> part = shipParts.get(i);
                buffer.writeString(startX + 6, currentY++, String.format("%d. Ship part with %d components", i, part.size()), TUIRenderer.COLOR_YELLOW);
            }

            if (shipParts.size() > 5) {
                buffer.writeString(startX + 6, currentY++, String.format("... and %d more options", shipParts.size() - 5), TUIRenderer.COLOR_BRIGHT_BLACK);
            }
        } else {
            buffer.writeString(startX + 4, currentY++, "No ship parts available to lose", TUIRenderer.COLOR_BRIGHT_BLACK);
        }

        return currentY + 1;
    }

    private int renderDefenseOptions(TUIScreenBuffer buffer, int startX, int currentY, int maxY, DefendCannonFireState defenseState, Player player) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX + 2, currentY++, "🛡️ Defense Options:", TUIRenderer.COLOR_CYAN);

        if (defenseState.needsDiceThrow()) {
            buffer.writeString(startX + 4, currentY++, "• Use 'throw dice' to roll for defense", TUIRenderer.COLOR_GREEN);
        } else if (defenseState.canUseShield()) {
            buffer.writeString(startX + 4, currentY++, "• Use 'activate <battery>' to block with shield", TUIRenderer.COLOR_GREEN);
            buffer.writeString(startX + 4, currentY++, "• Or take the damage to your ship", TUIRenderer.COLOR_YELLOW);

            // Mostra scudi disponibili
            currentY = renderAvailableShields(buffer, startX, currentY, maxY, player, defenseState);
        } else {
            buffer.writeString(startX + 4, currentY++, "• Waiting for cannon fire resolution...", TUIRenderer.COLOR_YELLOW);
        }

        return currentY + 1;
    }

    private int renderAvailableShields(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player, DefendCannonFireState defenseState) {
        if (currentY >= maxY - 6) return currentY;

        List<MutablePair<Component, Point>> shields = player.getShip().getComponentType(Shield.class);
        CannonFire currentCannonFire = defenseState.getCurrentCannonFire();

        if (shields.isEmpty()) {
            buffer.writeString(startX + 6, currentY++, "No shields available", TUIRenderer.COLOR_BRIGHT_BLACK);
        } else {
            buffer.writeString(startX + 4, currentY++, "Available Shields:", TUIRenderer.COLOR_WHITE);
            for (MutablePair<Component, Point> shieldPair : shields) {
                if (currentY >= maxY - 2) break;
                Shield shield = (Shield) shieldPair.getKey();
                Point pos = shieldPair.getValue();

                boolean canBlock = false;
                if (currentCannonFire != null) {
                    int cannonDir = currentCannonFire.getDirection().getDirection();
                    canBlock = shield.getDir1() == cannonDir || shield.getDir2() == cannonDir;
                }

                String shieldInfo = String.format("Shield at (%d,%d) - Dirs: %d,%d",
                        pos.x, pos.y, shield.getDir1(), shield.getDir2());
                String status = canBlock ? " ✅ Can block" : " ❌ Wrong direction";
                String color = canBlock ? TUIRenderer.COLOR_GREEN : TUIRenderer.COLOR_RED;

                buffer.writeString(startX + 6, currentY++, shieldInfo + status, color);
            }
        }

        // Mostra batterie disponibili per gli scudi
        List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
        int availableBatteries = 0;
        for (MutablePair<Component, Point> batteryPair : batteries) {
            BatteryComponent battery = (BatteryComponent) batteryPair.getKey();
            availableBatteries += battery.getAvailability();
        }

        if (availableBatteries > 0) {
            buffer.writeString(startX + 4, currentY++, String.format("Available Batteries: %d", availableBatteries), TUIRenderer.COLOR_YELLOW);
        } else {
            buffer.writeString(startX + 4, currentY++, "No batteries available for shields", TUIRenderer.COLOR_RED);
        }

        return currentY + 1;
    }

    private String getDirectionName(int direction) {
        switch (direction) {
            case 0: return "North";
            case 1: return "East";
            case 2: return "South";
            case 3: return "West";
            default: return "Unknown";
        }
    }

    private int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getCombatZoneCard();
        if (cardData != null && "CombatZone".equals(cardData.getCardType())) {
            // Render basic combat zone info since we can't recreate the full card
            buffer.writeString(cardStartX, cardStartY, "⚔️ COMBAT ZONE CARD ⚔️", TUIRenderer.COLOR_BRIGHT_RED);
            buffer.writeString(cardStartX, cardStartY + 1, "Cannon Fire Defense Phase", TUIRenderer.COLOR_WHITE);
            return 12;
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
                buffer.writeString(cardStartX, cardStartY, "⚔️ Combat Zone - Cannon Defense", TUIRenderer.COLOR_BRIGHT_RED);
            }
        } else {
            buffer.writeString(cardStartX, cardStartY, "⚔️ Combat Zone - Cannon Defense", TUIRenderer.COLOR_BRIGHT_RED);
        }
    }

    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                throw dice - Roll dice for cannon fire defense
                activate <battery_name> - Use shield to block cannon fire
                choose part <index> - Select ship part to lose (when hit)
                """;
    }

    @Override
    public String getStateTitle() {
        return "🛡️ DEFEND CANNON FIRE - Zone 3 combat penalty! 🛡️";
    }
}
