package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.TUIView;

public class ActivateEngineStateTUIView implements StateTUIView {
    private String feedbackMessage = "";

    @Override
    public void render(TUIScreenBuffer buffer, Game game, Player player, int startY, int maxHeight) {

    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  choose double engine + battery
                  deselect double engine + battery
                  ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "";
    }

    public String renderFeedback() {
        return feedbackMessage;
    }

    public void setFeedback(String message) {
        this.feedbackMessage = message;
    }

    public void clearFeedback() {
        this.feedbackMessage = "";
    }
}
