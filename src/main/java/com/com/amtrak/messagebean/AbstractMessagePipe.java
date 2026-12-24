/**
 * 
 * 06/21/2017 BB  SPR-U565 Changes to support new Arrow EBS router
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.messagebean;

import org.apache.logging.log4j.*;
import com.amtrak.messageevent.*;
/**
 * Insert the type's description here.
 * Creation date: (11/28/2001 4:30:49 PM)
 * @author: 
 */
public abstract class AbstractMessagePipe implements MessagePipe {
    private MessageListener fieldMessageListener = null;
/**
 * AbstractMessagePipe constructor comment.
 */
public AbstractMessagePipe() {
    super();
}
/**
 * Fires a message event.
 *
 * fireMessageEvent should be called whenever a message becomes availabe for processing.
 *
 * @param event com.amtrak.messagebean.MessageEvent
 */
protected MessageEvent fireMessageEvent(MessageEvent event) {
    if (getMessageListener()!=null) {
        getMessageListener().processMessage(event);
    }
    return event;
}
/**
 * Insert the method's description here.
 * Creation date: (1/13/2003 3:54:00 PM)
 * @return org.apache.log4j.Logger
 */
protected Logger getLogger() {
    return LogManager.getLogger(this.getClass().getName());
}
/**
 * Gets the messageListener property (com.amtrak.messagebean.MessageListener) value.
 * @return The messageListener property value.
 * @see #setMessageListener
 */
public MessageListener getMessageListener() {
/*    if( fieldMessageListener != null)
        getLogger().debug("AbstractMessagePipe:getMessageListener: returning " 
                 + fieldMessageListener.getClass().toString() + "\n        listener = " 
                 + fieldMessageListener.toString());
    else
        getLogger().debug("AbstractMessagePipe:getMessageListener: returning null");
*/
    return fieldMessageListener;
}
/**
 * Sets the messageListener property (com.amtrak.messagebean.MessageListener) value.
 * @param messageListener The new value for the property.
 * @see #getMessageListener
 */
public void setMessageListener(MessageListener messageListener) {
    fieldMessageListener = messageListener;
    if (messageListener != null )
        getLogger().debug("AbstractMessagePipe:setMessageListener: new message listerner " + messageListener.toString() );
    else
        getLogger().debug("AbstractMessagePipe:setMessageListener: null new message listener");
}
}
