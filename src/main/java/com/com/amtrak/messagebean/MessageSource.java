package com.amtrak.messagebean;

/**
 * Interface defining the functionality of a message source - a bean
 * that can originate message events.
 *
 * @author: John Hoffmann
 */
public interface MessageSource {
	
/**
 * Get the message listener (possibly null) that is notified when an event occurs.
 *
 * @return com.amtrak.messagebean.MessageListener - the listener to be notified
 */
MessageListener getMessageListener();
/**
 * Add/replace a message listener that will be notified when a message becomes
 * available.
 *
 * @param listener com.amtrak.messagebean.MessageListener - the listener to add.
 */
void setMessageListener(MessageListener listener);
}
