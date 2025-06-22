package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.DoubleCannon;

/**
 * DTO specifico per DoubleCannon
 */
public class DoubleCannonData extends ComponentData {
    private static final long serialVersionUID = 1L;

    public DoubleCannonData() {
        super();
    }

    public DoubleCannonData(int id, String type, boolean discovered) {
        super(id, type, discovered);
    }

    @Override
    public Component createComponent() {
        return new DoubleCannon(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
    }

    @Override
    public String toString() {
        return "DoubleCannonData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                '}';
    }
} 