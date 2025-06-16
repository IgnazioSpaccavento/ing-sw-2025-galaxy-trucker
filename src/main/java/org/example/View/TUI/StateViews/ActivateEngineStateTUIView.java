package org.example.View.TUI.StateViews;

public class ActivateEngineStateTUIView {
    private String feedbackMessage = "";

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
