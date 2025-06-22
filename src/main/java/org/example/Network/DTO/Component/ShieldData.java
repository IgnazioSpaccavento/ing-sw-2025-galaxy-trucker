package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.Shield;

/**
 * DTO specifico per Shield
 */
public class ShieldData extends ComponentData {
    private static final long serialVersionUID = 1L;

    public ShieldData() {
        super();
    }

    public ShieldData(int id, String type, boolean discovered) {
        super(id, type, discovered);
    }

    @Override
    public Component createComponent() {
        return new Shield(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
    }

    @Override
    public String toString() {
        return "ShieldData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                '}';
    }
} 