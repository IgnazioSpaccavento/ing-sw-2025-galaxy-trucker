package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.DoubleEngine;

/**
 * DTO specifico per DoubleEngine
 */
public class DoubleEngineData extends ComponentData {
    private static final long serialVersionUID = 1L;

    public DoubleEngineData() {
        super();
    }

    public DoubleEngineData(int id, String type, boolean discovered) {
        super(id, type, discovered);
    }

    @Override
    public Component createComponent() {
        return new DoubleEngine(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
    }

    @Override
    public String toString() {
        return "DoubleEngineData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                '}';
    }
} 