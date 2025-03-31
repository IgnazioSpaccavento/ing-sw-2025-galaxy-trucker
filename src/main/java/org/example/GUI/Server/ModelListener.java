package org.example.Server;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class ModelListener implements PropertyChangeListener {
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        /*
        String debugStr = evt.getPropertyName()  + " from: " +
                evt.getOldValue() + " to: "  + evt.getNewValue();
        System.out.println(debugStr);
*/
        this.callBack.gotEvent(evt);
    }

    private CallBack callBack;
    public ModelListener(CallBack callBack) {
        this.callBack = callBack;
    }
}
