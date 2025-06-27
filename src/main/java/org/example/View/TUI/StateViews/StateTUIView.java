package org.example.View.TUI.StateViews;

import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;


public interface StateTUIView {
    
   
    void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight);
    
    String renderAvailableCommands();

    String getStateTitle();
} 