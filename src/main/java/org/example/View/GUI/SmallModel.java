package org.example.View.GUI;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class SmallModel {

    private PropertyChangeListener listener;
    private String timeStr = "Hello";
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
                this,
                "MODEL_CHANGED",
                this.timeStr,
                newTimeStr
        );
        this.timeStr = newTimeStr;
        if (listener != null) {
            listener.propertyChange(evt);
        }
    }

    public String getTimeStr() {
        return timeStr;
    }

    public void setListener(PropertyChangeListener listener) {
        this.listener = listener;
    }
}
