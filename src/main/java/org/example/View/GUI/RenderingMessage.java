package org.example.View.GUI;

import java.util.ArrayList;

public class RenderingMessage {
    public ArrayList<DrawableCard> drawableCards;

    public RenderingMessage(ArrayList<DrawableCard> cards) {
        this.drawableCards = cards;
    }

    public RenderingMessage() {
        this.drawableCards = new ArrayList<>();
    }
}
