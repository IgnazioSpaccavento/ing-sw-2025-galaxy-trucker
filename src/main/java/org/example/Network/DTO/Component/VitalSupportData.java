package org.example.Network.DTO.Component;

import org.example.Components.VitalSupport;
import org.example.Components.Component;

import java.awt.*;

/**
 * DTO specifico per VitalSupport
 */
public class VitalSupportData extends ComponentData {
    private static final long serialVersionUID = 1L;
    private String alienColor;
    private int x;
    private int y;

    public VitalSupportData() {
        super();
    }

    public VitalSupportData(int id, String type, boolean discovered, String alienColor, int x, int y) {
        super(id, type, discovered);
        this.alienColor = alienColor;
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    @Override
    public Component createComponent() {
        Color color = alienColor != null ? getColorFromString(alienColor) : Color.BLACK;
            
        return new VitalSupport(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId(),
            color
        );
    }

    public String getAlienColor() {
        return alienColor;
    }

    public void setAlienColor(String alienColor) {
        this.alienColor = alienColor;
    }

    @Override
    public String toString() {
        return "VitalSupportData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                ", alienColor='" + alienColor + '\'' +
                '}';
    }
} 