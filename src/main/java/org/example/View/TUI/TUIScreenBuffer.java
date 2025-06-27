package org.example.View.TUI;

public class TUIScreenBuffer {
    private final int width;
    private final int height;
    private final char[][] buffer;
    private final String[][] colorBuffer;
    
    
    public static final String COLOR_RESET = "\u001B[0m";
    
    
    private StringBuilder renderBuilder;
    
    
    public TUIScreenBuffer(int width, int height) {
        this.width = width;
        this.height = height;
        this.buffer = new char[height][width];
        this.colorBuffer = new String[height][width];
        this.renderBuilder = new StringBuilder(width * height * 2); 
        
        
        clear();
    }

    public void clear() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                buffer[y][x] = ' ';
                colorBuffer[y][x] = COLOR_RESET;
            }
        }
    }

    
    public void clearExceptLastLine() {
        
        for (int y = 0; y < height - 1; y++) {
            for (int x = 0; x < width; x++) {
                buffer[y][x] = ' ';
                colorBuffer[y][x] = COLOR_RESET;
            }
        }
    }

    
    public void writeString(int x, int y, String text, String color) {
        if (text == null || y < 0 || y >= height) return;
        
        for (int i = 0; i < text.length() && (x + i) < width; i++) {
            if (x + i >= 0) {
                char newChar = text.charAt(i);
                if (buffer[y][x + i] != newChar || !color.equals(colorBuffer[y][x + i])) {
                    buffer[y][x + i] = newChar;
                    colorBuffer[y][x + i] = color;
                }
            }
        }
    }

    
    public void writeCenteredString(int y, String text, String color) {
        if (text == null || y < 0 || y >= height) return;
        
        int x = Math.max(0, (width - text.length()) / 2);
        writeString(x, y, text, color);
    }

    
    public void drawUnicodeBox(int x, int y, int boxWidth, int boxHeight, String color) {
        if (boxWidth <= 0 || boxHeight <= 0) return;
        
        
        String topLeft = "╔";
        String topRight = "╗";
        String bottomLeft = "╚";
        String bottomRight = "╝";
        String horizontal = "═";
        String vertical = "║";
        
        
        writeString(x, y, topLeft, color);
        for (int i = 1; i < boxWidth - 1; i++) {
            writeString(x + i, y, horizontal, color);
        }
        writeString(x + boxWidth - 1, y, topRight, color);
        
        
        for (int i = 1; i < boxHeight - 1; i++) {
            writeString(x, y + i, vertical, color);
            writeString(x + boxWidth - 1, y + i, vertical, color);
        }
        
        
        if (boxHeight > 1) {
            writeString(x, y + boxHeight - 1, bottomLeft, color);
            for (int i = 1; i < boxWidth - 1; i++) {
                writeString(x + i, y + boxHeight - 1, horizontal, color);
            }
            writeString(x + boxWidth - 1, y + boxHeight - 1, bottomRight, color);
        }
    }

    
    public String renderToString() {
        
        renderBuilder.setLength(0);
        
        String currentColor = COLOR_RESET;
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                String newColor = colorBuffer[y][x];
                
                
                if (!newColor.equals(currentColor)) {
                    renderBuilder.append(newColor);
                    currentColor = newColor;
                }
                
                renderBuilder.append(buffer[y][x]);
            }
            
            
            if (y < height - 1) {
                renderBuilder.append('\n');
            }
        }
        
        
        if (!currentColor.equals(COLOR_RESET)) {
            renderBuilder.append(COLOR_RESET);
        }
        
        String result = renderBuilder.toString();
        return result;
    }

    
    public void setChar(int x, int y, char c, String colorCode) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            if (buffer[y][x] != c || !java.util.Objects.equals(colorBuffer[y][x], colorCode)) {
                buffer[y][x] = c;
                colorBuffer[y][x] = colorCode;
            }
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
} 