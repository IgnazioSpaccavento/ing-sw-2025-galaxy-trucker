package org.example.GUI;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class SmallModel {

    private PropertyChangeListener listener;
    private String timeStr = "Hello"; // valore iniziale da mostrare nella GUI
    private RenderingMessage renderingMessage;

    public void setRenderingMessage(RenderingMessage rm) {
        PropertyChangeEvent evt = new PropertyChangeEvent(
                this, "MODEL_CHANGED", this.renderingMessage, rm
        );
        this.renderingMessage = rm;
        if (listener != null)
            listener.propertyChange(evt);
    }

    public RenderingMessage getRenderingMessage() {
        return renderingMessage;
    }

    public void setTimeStr(String newTimeStr) {
        PropertyChangeEvent evt = new PropertyChangeEvent(
                this,                   // sorgente evento
                "MODEL_CHANGED",        // nome evento
                this.timeStr,           // valore vecchio
                newTimeStr              // valore nuovo
        );
        this.timeStr = newTimeStr;
        if (listener != null) {
            listener.propertyChange(evt); // notifica l’ascoltatore
        }
    }

    public String getTimeStr() {
        return timeStr;
    }

    public void setListener(PropertyChangeListener listener) {
        this.listener = listener;
    }
}
