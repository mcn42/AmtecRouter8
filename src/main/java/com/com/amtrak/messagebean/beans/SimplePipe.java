package com.amtrak.messagebean.beans;

/**
 * Insert the type's description here.
 * Creation date: (1/15/2002 8:13:10 AM)
 * @author: 
 */
public class SimplePipe extends com.amtrak.messagebean.AbstractMessagePipe {
/**
 * SimplePipe constructor comment.
 */
public SimplePipe() {
	super();
}
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public com.amtrak.messageevent.MessageEvent processMessage(com.amtrak.messageevent.MessageEvent message) {
	return fireMessageEvent(message);
}
}
