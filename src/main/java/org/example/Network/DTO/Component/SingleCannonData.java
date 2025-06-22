package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.SingleCannon;

/**
 * DTO specifico per SingleCannon
 */
public class SingleCannonData extends ComponentData {
    private static final long serialVersionUID = 1L;

    public SingleCannonData() {
        super();
    }

    public SingleCannonData(int id, String type, boolean discovered) {
        super(id, type, discovered);
    }

    @Override
    public Component createComponent() {
        return new SingleCannon(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
    }

    @Override
    public String toString() {
        return "SingleCannonData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                '}';
    }
} 