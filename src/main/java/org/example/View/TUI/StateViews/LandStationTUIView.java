package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.TUIView;

public class LandStationTUIView implements StateTUIView {

    public String renderInstructions() {
        return "LandStation State";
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
                  ready
                  pass
                """;
    }

    @Override
    public String getStateTitle() {
        return "";
    }
}
