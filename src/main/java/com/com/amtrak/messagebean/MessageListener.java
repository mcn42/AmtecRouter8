package com.amtrak.messagebean;

import com.amtrak.messageevent.*;
/**
 * Interface defining the functionality of a message listener.
 *
 * @author: John Hoffmann
 */
public interface MessageListener extends java.util.EventListener {
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
MessageEvent processMessage(MessageEvent message);
}
