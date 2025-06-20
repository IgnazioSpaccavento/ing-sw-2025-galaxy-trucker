package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;

public class ChooseToAttackStateSmugglersTUIView implements StateTUIView {

    public String renderInstructions() {
        return "ChooseToAttackStateSmugglers State";
    }

    @Override
    public void render(TUIScreenBuffer buffer, Game game, Player player, int startY, int maxHeight) {
        //DA IMPLEMENTARE
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  print ship             - Display a visualization of your ship
                  print ship legend      - Show components legend
                  pass
                  ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "Choose To Attack State Smugglers";
    }
}
