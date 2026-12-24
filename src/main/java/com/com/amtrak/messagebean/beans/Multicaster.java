/**
 *
 * 06/21/2017 BB  SPR-U565 Changes to support new Arrow EBS router
 */
package com.amtrak.messagebean.beans;

import com.amtrak.messagebean.*;
import com.amtrak.messageevent.*;
import javax.swing.event.EventListenerList;
/**
 * Insert the type's description here.
 * Creation date: (12/6/2001 5:13:47 PM)
 * @author: 
 */
public class Multicaster extends com.amtrak.messagebean.AbstractMessagePipe {
    private javax.swing.event.EventListenerList listeners = new EventListenerList();
/**
 * Multicaster constructor comment.
 */
public Multicaster() {
    super();
}
/**
 * Adds a message listener.
 *
 * @param listener com.amtrak.messagebean.MessageListener
 */
public void addMessageListener(com.amtrak.messagebean.MessageListener listener) {
    getLogger().debug("addMessageListener: adding listener : " + listener.toString());
    getListeners().add(MessageListener.class, listener);
}
/**
 * Insert the method's description here.
 * Creation date: (12/6/2001 5:18:19 PM)
 * @return javax.swing.event.EventListenerList
 */
protected javax.swing.event.EventListenerList getListeners() {
    return listeners;
}
/**
 * Insert the method's description here.
 * Creation date: (12/6/2001 5:16:00 PM)
 * @return com.amtrak.messagebean.MessageListener[]
 */
public com.amtrak.messagebean.MessageListener[] getMessageListeners() {
    Object[] listeners = getListeners().getListenerList();
    MessageListener[] mListeners = new MessageListener[listeners.length/2];

    for (int i=1; i<listeners.length; i+=2) {
        mListeners[(i-1)/2] = (MessageListener)listeners[i];
    }
        
    return mListeners;
}
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public MessageEvent processMessage(MessageEvent message) {
    MessageEvent e = message;

    // first, send the event to all listeners added
    MessageListener[] listeners = getMessageListeners();
    if (getLogger().isDebugEnabled()) {
        getLogger().debug("Forwarding message to " + listeners.length + " listeners");
    } 
    for (int i=0; i<listeners.length; i++) {
        getLogger().debug("Forwarding message to " + listeners[i].toString());
        e = listeners[i].processMessage(e);
    }
    
    // now send it to the normally registered listener, if any.
    fireMessageEvent(e);
    return e;
}
/**
 * Removes a listener
 * @param listener com.amtrak.messagebean.MessageListener
 */
public void removeMessageListener(com.amtrak.messagebean.MessageListener listener) {

    getListeners().remove(MessageListener.class, listener);
    
}
}
