package com.amtrak.messagebean;

import com.amtrak.messageevent.*;
import java.rmi.*;

/**
 * Interface defining the functionality of a message listener - for use in RMI
 *
 * @author: John Hoffmann
 */
public interface RemoteMessageListener extends java.rmi.Remote {
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
void processMessage(MessageEvent message) throws RemoteException;
}
