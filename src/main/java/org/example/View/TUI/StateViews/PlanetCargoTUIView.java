package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.util.HashMap;

import org.example.AdventureCard.Planets;
import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.PlanetsTUIView;

import java.util.List;
import java.util.stream.Collectors;

public class PlanetCargoTUIView implements StateTUIView {
    private Game game;
    private org.example.Network.DTO.GameStateSnapshot gameSnapshot;

    public PlanetCargoTUIView() {
        this.game = null;
        this.gameSnapshot = null;
    }

    public PlanetCargoTUIView(Game game) {
        this.game = game;
        this.gameSnapshot = null;
    }

    // Metodo per aggiornare lo snapshot generale (per compatibilità)
    public void setGameSnapshot(org.example.Network.DTO.GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;
        int screenWidth = buffer.getWidth();

        // Titolo
        buffer.writeString(startX, currentY++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY++;

        // Calcola la posizione per la carta (metà destra in alto)
        int cardStartX = screenWidth / 2 + 2;
        int cardStartY = startY + 1;

        // Renderizza la carta Planets se disponibile
        if (gameSnapshot != null && gameSnapshot.getPlanetsCard() != null) {
            org.example.Network.DTO.AdventureCardData cardData = gameSnapshot.getPlanetsCard();
            if (cardData != null && "Planets".equals(cardData.getCardType())) {
                List<java.util.HashMap<java.awt.Color, Integer>> cargoList = new java.util.ArrayList<>();
                if (cardData.getCargoForPlanet() != null) {
                    for (java.util.Map<java.awt.Color, Integer> map : cardData.getCargoForPlanet()) {
                        cargoList.add(new java.util.HashMap<>(map));
                    }
                }
                Planets tempCard = new Planets(
                    cardData.getNumPlanets() != null ? cardData.getNumPlanets() : 0,
                    cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                    cargoList,
                    cardData.getId(),
                    cardData.getLevel()
                );
                PlanetsTUIView cardView = new PlanetsTUIView();
                String cardArt = cardView.renderCard(tempCard);
                String[] cardLines = cardArt.split("\\r?\\n");
                for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                    buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                }
            }
        } else if (game != null && game.getCurrState() instanceof org.example.States.Planets.PlanetsState) {
            org.example.States.Planets.PlanetsState state = (org.example.States.Planets.PlanetsState) game.getCurrState();
            try {
                java.lang.reflect.Field cardField = state.getClass().getField("card");
                Planets card = (Planets) cardField.get(state);
                if (card != null) {
                    PlanetsTUIView cardView = new PlanetsTUIView();
                    String cardArt = cardView.renderCard(card);
                    String[] cardLines = cardArt.split("\\r?\\n");
                    for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                        buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                    }
                }
            } catch (Exception ignored) {}
        }

        // Nave del giocatore
        if (currentY < maxY) {
            buffer.writeString(startX, currentY++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
            ShipTUIView playerShipView = new ShipTUIView(player.getShip());
            String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
            for (String line : playerShipArt) {
                if (currentY >= maxY) break;
                buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
            }
            currentY++;
        }

        // Navi Nemiche
        if (currentY < maxY && game != null) {
            buffer.writeString(startX, currentY++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
            List<Player> enemies = game.getPlayers().stream()
                    .filter(p -> !p.getNickname().equals(player.getNickname()))
                    .collect(Collectors.toList());

            for (Player enemy : enemies) {
                if (currentY >= maxY) break;
                buffer.writeString(startX, currentY++, enemy.getNickname() + "'s Ship", TUIRenderer.COLOR_YELLOW);
                ShipTUIView enemyShipView = new ShipTUIView(enemy.getShip());
                String[] enemyShipArt = enemyShipView.renderCompactEnemyShip(enemy).split("\\r?\\n");
                for (String line : enemyShipArt) {
                    if (currentY >= maxY) break;
                    buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
                }
                currentY++;
            }
        }

        // Comandi
        buffer.writeString(startX, currentY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(startX + 2, currentY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
    }

    public String renderPlanetsCard(Planets planets) {
        StringBuilder sb = new StringBuilder();

        // Prima riga del rettangolo (30 caratteri totali)
        sb.append("┌────────────────────────────┐\n");

        // Riga vuota
        sb.append("│                            │\n");

        // Riga vuota aggiuntiva
        sb.append("│                            │\n");

        // Titolo colorato in verde (centrato)
        String titleText = "PLANETS"; // 7 caratteri
        String coloredTitle = "\u001B[32m" + titleText + "\u001B[0m";
        int titlePadding = (28 - titleText.length()) / 2; // Centrato: (28-7)/2 = 10.5 -> 10
        int remainingPadding = 28 - titleText.length() - titlePadding; // Per gestire numeri dispari

        sb.append("│");
        for (int i = 0; i < titlePadding; i++) {
            sb.append(" ");
        }
        sb.append(coloredTitle);
        for (int i = 0; i < remainingPadding; i++) {
            sb.append(" ");
        }
        sb.append("│\n");

        // Riga vuota
        sb.append("│                            │\n");

        // Riga vuota aggiuntiva
        sb.append("│                            │\n");

        // Riga separatrice
        sb.append("│                            │\n");

        // Cargo disponibili per ogni pianeta
        for (int i = 0; i < planets.getCargoPlanet().size(); i++) {
            HashMap<Color, Integer> planetCargo = planets.getCargoPlanet().get(i);

            String planetLine = "  Planet " + (i + 1) + " :";
            sb.append("│").append(planetLine);
            int planetPadding = 28 - getVisualLength(planetLine);
            for (int j = 0; j < planetPadding; j++) {
                sb.append(" ");
            }
            sb.append("│\n");

            // Riga con i cargo colorati
            StringBuilder cargoLine = new StringBuilder("    ");
            for (Color color : planetCargo.keySet()) {
                int quantity = planetCargo.get(color);
                if (quantity > 0) {
                    String emoji = getColorEmoji(color);
                    cargoLine.append(emoji).append(":").append(quantity).append(" ");
                }
            }

            sb.append("│").append(cargoLine.toString());
            int cargoPadding = 28 - getVisualLength(cargoLine.toString());
            for (int j = 0; j < cargoPadding; j++) {
                sb.append(" ");
            }
            sb.append("│\n");

            // Riga vuota tra i pianeti (tranne dopo l'ultimo)
            if (i < planets.getCargoPlanet().size() - 1) {
                sb.append("│                            │\n");
            }
        }

        // Lost days
        sb.append("│                            │\n");
        String daysContent = "  Lost days : " + planets.getLostDays() + " days";
        sb.append("│").append(daysContent);
        int daysPadding = 28 - getVisualLength(daysContent);
        for (int i = 0; i < daysPadding; i++) {
            sb.append(" ");
        }
        sb.append("│\n");

        // Riga vuota
        sb.append("│                            │\n");

        // Riga vuota aggiuntiva
        sb.append("│                            │\n");

        // Ultima riga del rettangolo
        sb.append("└────────────────────────────┘\n");

        return sb.toString();
    }

    // Metodo helper per ottenere l'emoji del colore
    private String getColorEmoji(Color color) {
        if (color.equals(Color.RED)) return "🟥";
        if (color.equals(Color.GREEN)) return "🟩";
        if (color.equals(Color.BLUE)) return "🟦";
        if (color.equals(Color.YELLOW)) return "🟨";
        return "⚪"; // Default per colori non riconosciuti
    }

    // Metodo helper per calcolare la lunghezza visiva approssimativa
    private int getVisualLength(String text) {
        // Rimuovo i codici ANSI per il calcolo
        String withoutAnsi = text.replaceAll("\u001B\\[[0-9;]*m", "");

        // Conto le emoji come 2 caratteri visivi ciascuna
        int emojiCount = 0;
        for (int i = 0; i < withoutAnsi.length(); i++) {
            int codePoint = withoutAnsi.codePointAt(i);
            if (codePoint > 0x1F000) { // Range approssimativo delle emoji
                emojiCount++;
                if (Character.charCount(codePoint) == 2) {
                    i++; // Salta il surrogate pair
                }
            }
        }

        // Lunghezza base + emoji extra (ogni emoji conta come 2 ma è già contata come 1 o 2)
        return withoutAnsi.length() + emojiCount;
    }

    public String renderInstructions() {
        return "PlanetCargo State";
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  add cargo
                  remove cargo
                  ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "🌍 PLANET CARGO - Manage your resources! 🌍";
    }
}
