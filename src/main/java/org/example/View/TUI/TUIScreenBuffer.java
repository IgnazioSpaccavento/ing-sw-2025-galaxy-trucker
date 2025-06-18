package org.example.View.TUI;

/**
 * Buffer dello schermo per la TUI che rappresenta il terminale come una matrice di caratteri.
 * Ottimizzato per il rendering a 60 FPS.
 */
public class TUIScreenBuffer {
    private final int width;
    private final int height;
    private final char[][] buffer;
    private final String[][] colorBuffer;
    private boolean hasChanges;
    
    // Codici colore ANSI
    public static final String COLOR_RESET = "\u001B[0m";
    
    // Ottimizzazioni per il rendering
    private StringBuilder renderBuilder;
    private String lastRenderedFrame;
    
    public TUIScreenBuffer(int width, int height) {
        this.width = width;
        this.height = height;
        this.buffer = new char[height][width];
        this.colorBuffer = new String[height][width];
        this.hasChanges = true;
        this.renderBuilder = new StringBuilder(width * height * 2); // Pre-allocazione
        this.lastRenderedFrame = "";
        
        // Inizializza il buffer con spazi vuoti
        clear();
    }

    /**
     * Pulisce completamente il buffer
     */
    public void clear() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                buffer[y][x] = ' ';
                colorBuffer[y][x] = COLOR_RESET;
            }
        }
        hasChanges = true;
    }

    /**
     * Pulisce il buffer tranne l'ultima riga (per preservare l'input)
     */
    public void clearExceptLastLine() {
        for (int y = 0; y < height - 1; y++) {  // height - 1 per non toccare l'ultima riga
            for (int x = 0; x < width; x++) {
                buffer[y][x] = ' ';
                colorBuffer[y][x] = COLOR_RESET;
            }
        }
        hasChanges = true;
    }

    /**
     * Scrive una stringa nel buffer alla posizione specificata
     */
    public void writeString(int x, int y, String text) {
        writeString(x, y, text, COLOR_RESET);
    }

    /**
     * Scrive una stringa colorata nel buffer alla posizione specificata
     */
    public void writeString(int x, int y, String text, String color) {
        if (text == null || y < 0 || y >= height) return;
        
        for (int i = 0; i < text.length() && (x + i) < width; i++) {
            if (x + i >= 0) {
                char newChar = text.charAt(i);
                if (buffer[y][x + i] != newChar || !color.equals(colorBuffer[y][x + i])) {
                    buffer[y][x + i] = newChar;
                    colorBuffer[y][x + i] = color;
                    hasChanges = true;
                }
            }
        }
    }

    /**
     * Scrive una stringa centrata orizzontalmente
     */
    public void writeCenteredString(int y, String text, String color) {
        if (text == null || y < 0 || y >= height) return;
        
        int x = Math.max(0, (width - text.length()) / 2);
        writeString(x, y, text, color);
    }

    /**
     * Scrive una stringa centrata orizzontalmente senza colore
     */
    public void writeCenteredString(int y, String text) {
        writeCenteredString(y, text, COLOR_RESET);
    }

    /**
     * Disegna un bordo rettangolare usando caratteri Unicode
     */
    public void drawUnicodeBox(int x, int y, int boxWidth, int boxHeight, String color) {
        if (boxWidth <= 0 || boxHeight <= 0) return;
        
        // Caratteri Unicode per il bordo
        String topLeft = "╔";
        String topRight = "╗";
        String bottomLeft = "╚";
        String bottomRight = "╝";
        String horizontal = "═";
        String vertical = "║";
        
        // Disegna il bordo superiore
        writeString(x, y, topLeft, color);
        for (int i = 1; i < boxWidth - 1; i++) {
            writeString(x + i, y, horizontal, color);
        }
        writeString(x + boxWidth - 1, y, topRight, color);
        
        // Disegna i lati
        for (int i = 1; i < boxHeight - 1; i++) {
            writeString(x, y + i, vertical, color);
            writeString(x + boxWidth - 1, y + i, vertical, color);
        }
        
        // Disegna il bordo inferiore
        if (boxHeight > 1) {
            writeString(x, y + boxHeight - 1, bottomLeft, color);
            for (int i = 1; i < boxWidth - 1; i++) {
                writeString(x + i, y + boxHeight - 1, horizontal, color);
            }
            writeString(x + boxWidth - 1, y + boxHeight - 1, bottomRight, color);
        }
    }

    /**
     * Renderizza il buffer in una stringa pronta per la stampa
     * Ottimizzato per prestazioni massime
     */
    public String renderToString() {
        // Riutilizza il StringBuilder per evitare allocazioni
        renderBuilder.setLength(0);
        
        String currentColor = COLOR_RESET;
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                String newColor = colorBuffer[y][x];
                
                // Cambia colore solo se necessario
                if (!newColor.equals(currentColor)) {
                    renderBuilder.append(newColor);
                    currentColor = newColor;
                }
                
                renderBuilder.append(buffer[y][x]);
            }
            
            // Vai alla riga successiva (tranne per l'ultima riga)
            if (y < height - 1) {
                renderBuilder.append('\n');
            }
        }
        
        // Reset del colore alla fine
        if (!currentColor.equals(COLOR_RESET)) {
            renderBuilder.append(COLOR_RESET);
        }
        
        String result = renderBuilder.toString();
        lastRenderedFrame = result;
        return result;
    }

    /**
     * Scrive un carattere alla posizione specificata
     */
    public void setChar(int x, int y, char c) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            if (buffer[y][x] != c) {
                buffer[y][x] = c;
                hasChanges = true;
            }
        }
    }

    /**
     * Scrive un carattere con codice colore alla posizione specificata
     */
    public void setChar(int x, int y, char c, String colorCode) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            if (buffer[y][x] != c || !java.util.Objects.equals(colorBuffer[y][x], colorCode)) {
                buffer[y][x] = c;
                colorBuffer[y][x] = colorCode;
                hasChanges = true;
            }
        }
    }

    /**
     * Ottiene il carattere alla posizione specificata
     */
    public char getChar(int x, int y) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            return buffer[y][x];
        }
        return ' ';
    }

    /**
     * Ottiene il codice colore alla posizione specificata
     */
    public String getColorCode(int x, int y) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            return colorBuffer[y][x];
        }
        return null;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean hasChanges() {
        return hasChanges;
    }

    public void markAsRendered() {
        hasChanges = false;
    }

    /**
     * Copia il contenuto di un altro buffer in questo buffer
     */
    public void copyFrom(TUIScreenBuffer other, int offsetX, int offsetY) {
        for (int y = 0; y < other.height && (offsetY + y) < this.height; y++) {
            for (int x = 0; x < other.width && (offsetX + x) < this.width; x++) {
                if (offsetY + y >= 0 && offsetX + x >= 0) {
                    setChar(offsetX + x, offsetY + y, other.buffer[y][x], other.colorBuffer[y][x]);
                }
            }
        }
    }
} 