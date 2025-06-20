package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.util.HashMap;

import org.example.AdventureCard.Planets;
import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.TUIView;

public class PlanetCargoTUIView implements StateTUIView {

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

    @Override
    public void render(TUIScreenBuffer buffer, Game game, Player player, int startY, int maxHeight) {

    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  print ship             - Display a visualization of your ship
                  print ship legend      - Show components legend
                  add cargo
                  remove cargo
                  ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "";
    }
}
