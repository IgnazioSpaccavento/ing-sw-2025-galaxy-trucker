//package org.example.View.GUI;
//
//import org.example.Game;
//import org.example.Player;
//
//import java.beans.PropertyChangeEvent;
//import java.beans.PropertyChangeListener;
//
//public class GUIController implements PropertyChangeListener {
//    private final GUIView tuiView;
//
//    public GUIController(Game game, Player player) {
//        this.guiView = new GUIView(game, player);
//        game.addPropertyChangeListener(this);
//    }
//
//    @Override
//    public void propertyChange(PropertyChangeEvent evt) {
//        guiView.renderGame();
//    }
//}
