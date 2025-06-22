package org.example.Network.DTO.Component;

import org.example.Components.VitalSupport;
import org.example.Components.Component;

/**
 * DTO specifico per VitalSupport
 */
public class VitalSupportData extends ComponentData {
    private static final long serialVersionUID = 1L;
    
    private String alienColor;

    public VitalSupportData() {
        super();
    }

    public VitalSupportData(int id, String type, boolean discovered, String alienColor) {
        super(id, type, discovered);
        this.alienColor = alienColor;
    }

    @Override
    public Component createComponent() {
        java.awt.Color color = alienColor != null ? 
            getColorFromString(alienColor) : java.awt.Color.BLACK;
            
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