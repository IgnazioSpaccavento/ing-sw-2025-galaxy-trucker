package org.example.View.TUI;

/**
 * Represents a 2D character and color buffer for rendering the TUI (Text User Interface) screen.
 * Provides methods for drawing text, boxes, and managing color codes for each cell.
 * Used by TUIRenderer to efficiently build and output the terminal UI.
 */
public class TUIScreenBuffer {
    /**
     * The width of the buffer (number of columns).
     */
    private final int width;
    /**
     * The height of the buffer (number of rows).
     */
    private final int height;
    /**
     * The character buffer for the screen.
     */
    private final char[][] buffer;
    /**
     * The color code buffer for the screen.
     */
    private final String[][] colorBuffer;
    /**
     * ANSI color code for resetting color.
     */
    public static final String COLOR_RESET = "\u001B[0m";
    /**
     * StringBuilder used for efficient rendering to string.
     */
    private StringBuilder renderBuilder;

    /**
     * Constructs a new TUIScreenBuffer with the given width and height.
     *
     * @param width  the width of the buffer (columns)
     * @param height the height of the buffer (rows)
     */
    public TUIScreenBuffer(int width, int height) {
        this.width = width;
        this.height = height;
        this.buffer = new char[height][width];
        this.colorBuffer = new String[height][width];
        this.renderBuilder = new StringBuilder(width * height * 2); 
        clear();
    }

    /**
     * Clears the entire buffer, setting all characters to space and color to reset.
     */
    public void clear() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                buffer[y][x] = ' ';
                colorBuffer[y][x] = COLOR_RESET;
            }
        }
    }

    /**
     * Clears the buffer except for the last line, which is left unchanged.
     */
    public void clearExceptLastLine() {
        for (int y = 0; y < height - 1; y++) {
            for (int x = 0; x < width; x++) {
                buffer[y][x] = ' ';
                colorBuffer[y][x] = COLOR_RESET;
            }
        }
    }

    /**
     * Writes a string to the buffer at the specified position with the given color.
     *
     * @param x     the starting x position (column)
     * @param y     the y position (row)
     * @param text  the text to write
     * @param color the ANSI color code to use
     */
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

    /**
     * Writes a string centered horizontally at the specified row with the given color.
     *
     * @param y     the y position (row)
     * @param text  the text to write
     * @param color the ANSI color code to use
     */
    public void writeCenteredString(int y, String text, String color) {
        if (text == null || y < 0 || y >= height) return;
        int x = Math.max(0, (width - text.length()) / 2);
        writeString(x, y, text, color);
    }

    /**
     * Draws a Unicode box at the specified position, with the given width, height, and color.
     *
     * @param x        the starting x position (column)
     * @param y        the starting y position (row)
     * @param boxWidth the width of the box
     * @param boxHeight the height of the box
     * @param color    the ANSI color code to use
     */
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

    /**
     * Renders the buffer to a string, including color codes, suitable for terminal output.
     *
     * @return the rendered string representation of the buffer
     */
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

    /**
     * Sets a single character and its color at the specified position in the buffer.
     *
     * @param x         the x position (column)
     * @param y         the y position (row)
     * @param c         the character to set
     * @param colorCode the ANSI color code to use
     */
    public void setChar(int x, int y, char c, String colorCode) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            if (buffer[y][x] != c || !java.util.Objects.equals(colorBuffer[y][x], colorCode)) {
                buffer[y][x] = c;
                colorBuffer[y][x] = colorCode;
            }
        }
    }

    /**
     * Gets the width of the buffer.
     *
     * @return the width (number of columns)
     */
    public int getWidth() {
        return width;
    }

    /**
     * Gets the height of the buffer.
     *
     * @return the height (number of rows)
     */
    public int getHeight() {
        return height;
    }
} 