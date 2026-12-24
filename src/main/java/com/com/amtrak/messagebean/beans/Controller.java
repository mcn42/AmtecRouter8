package com.amtrak.messagebean.beans;

import com.amtrak.messagebean.*;
import com.amtrak.messageevent.*;
/**
 * Insert the type's description here.
 * Creation date: (1/18/2002 1:04:15 PM)
 * @author: 
 */
public class Controller extends com.amtrak.messagebean.AbstractMessagePipe {
	private com.amtrak.messagebean.Controllable fieldControllable = null;
/**
 * Controller constructor comment.
 */
public Controller() {
	super();
}
/**
 * Controller constructor comment.
 */
public Controller(Controllable theControlable) {
	super();
	setControllable(theControlable);
}
/**
 * Gets the controllable property (com.amtrak.messagebean.Controllable) value.
 * @return The controllable property value.
 * @see #setControllable
 */
public com.amtrak.messagebean.Controllable getControllable() {
	return fieldControllable;
}
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public MessageEvent processMessage(MessageEvent message) {
	
    if (message.getMessageType() == MessageEvent.CONTROL_MESSAGE) {
        ControlMessageEvent control = (ControlMessageEvent) message;
        if (!control.isConsumed()) {
            control.setConsumed(getControllable().processControlMessage(control));
        }
        if (!control.isConsumed()) {
            fireMessageEvent(control);
        }
    }
    return message;
}
/**
 * Sets the controllable property (com.amtrak.messagebean.Controllable) value.
 * @param controllable The new value for the property.
 * @see #getControllable
 */
public void setControllable(com.amtrak.messagebean.Controllable controllable) {
	fieldControllable = controllable;
}
}
