package org.example.View.GUI;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class CustomFrame extends JFrame implements PropertyChangeListener {
    private RenderingMessage renderingMessage = new RenderingMessage();

    @Override
    public void paint(Graphics g) {
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, this.getWidth(), this.getHeight());

        for (DrawableCard card : renderingMessage.drawableCards) {
            Image img = imgFrom(card.cardId);
            if (img != null) {
                g.drawImage(img, card.x, card.y, 200, 200, null);
            }
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        renderingMessage = (RenderingMessage) evt.getNewValue();
        this.repaint();
    }


    private Image imgFrom(int id) {
        String name = "cardboard-" + id + ".jpg";
        try {
            return javax.imageio.ImageIO.read(getClass().getClassLoader().getResourceAsStream(name));
        } catch (Exception e) {
            System.err.println("Errore caricamento immagine: " + name);
            return null;
        }
    }

}
