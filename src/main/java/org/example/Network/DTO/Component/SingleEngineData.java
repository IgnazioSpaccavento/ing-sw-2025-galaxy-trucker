package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.SingleEngine;

/**
 * DTO specifico per SingleEngine
 */
public class SingleEngineData extends ComponentData {
    private static final long serialVersionUID = 1L;

    public SingleEngineData() {
        super();
    }

    public SingleEngineData(int id, String type, boolean discovered) {
        super(id, type, discovered);
    }

    @Override
    public Component createComponent() {
        return new SingleEngine(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
    }

    @Override
    public String toString() {
        return "SingleEngineData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                '}';
    }
} 