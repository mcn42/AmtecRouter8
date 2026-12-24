package com.amtrak.messagebean.beans;

/**
 * Insert the type's description here.
 * Creation date: (11/28/2001 4:03:14 PM)
 * @author: 
 */
public class Fork extends com.amtrak.messagebean.AbstractMessagePipe {
	private com.amtrak.messagebean.MessageListener fieldMessageListener2 = null;
/**
 * Fork constructor comment.
 */
public Fork() {
	super();
}
/**
 * Gets the messageListener2 property (com.amtrak.messagebean.MessageListener) value.
 * @return The messageListener2 property value.
 * @see #setMessageListener2
 */
public com.amtrak.messagebean.MessageListener getMessageListener2() {
	return fieldMessageListener2;
}
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public com.amtrak.messageevent.MessageEvent processMessage(com.amtrak.messageevent.MessageEvent message) {
	message = fireMessageEvent(message);
	if (getMessageListener2()!=null) {
		message = getMessageListener2().processMessage(message);
	}
	return message;
}
/**
 * Sets the messageListener2 property (com.amtrak.messagebean.MessageListener) value.
 * @param messageListener2 The new value for the property.
 * @see #getMessageListener2
 */
public void setMessageListener2(com.amtrak.messagebean.MessageListener messageListener2) {
	fieldMessageListener2 = messageListener2;
}
}
