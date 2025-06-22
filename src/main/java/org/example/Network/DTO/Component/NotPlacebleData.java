package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.NotPlaceble;

/**
 * DTO specifico per NotPlaceble
 */
public class NotPlacebleData extends ComponentData {
    private static final long serialVersionUID = 1L;

    public NotPlacebleData() {
        super();
    }

    public NotPlacebleData(int id, String type, boolean discovered) {
        super(id, type, discovered);
    }

    @Override
    public Component createComponent() {
        return new NotPlaceble(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
    }

    @Override
    public String toString() {
        return "NotPlacebleData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                '}';
    }
} 