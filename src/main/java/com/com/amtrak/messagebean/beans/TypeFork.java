/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.messagebean.beans;

import com.amtrak.messageevent.*;
import org.apache.logging.log4j.*;
/**
 * Insert the type's description here.
 * Creation date: (11/29/2001 9:14:56 AM)
 * @author: 
 */
public class TypeFork extends com.amtrak.messagebean.AbstractMessagePipe {
	private com.amtrak.messagebean.MessageListener fieldDataListener = null;
	private com.amtrak.messagebean.MessageListener fieldRequestListener = null;
	private com.amtrak.messagebean.MessageListener fieldReplyListener = null;
	private com.amtrak.messagebean.MessageListener fieldControlListener = null;
	private com.amtrak.messagebean.MessageListener fieldLogListener = null;
/**
 * TypeFork constructor comment.
 */
public TypeFork() {
	super();
}
/**
 * Gets the controlListener property (com.amtrak.messagebean.MessageListener) value.
 * @return The controlListener property value.
 * @see #setControlListener
 */
public com.amtrak.messagebean.MessageListener getControlListener() {
	return fieldControlListener;
}
/**
 * Gets the dataListener property (com.amtrak.messagebean.MessageListener) value.
 * @return The dataListener property value.
 * @see #setDataListener
 */
public com.amtrak.messagebean.MessageListener getDataListener() {
	return fieldDataListener;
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
 * Gets the logListener property (com.amtrak.messagebean.MessageListener) value.
 * @return The logListener property value.
 * @see #setLogListener
 */
public com.amtrak.messagebean.MessageListener getLogListener() {
	return fieldLogListener;
}
/**
 * Gets the replyListener property (com.amtrak.messagebean.MessageListener) value.
 * @return The replyListener property value.
 * @see #setReplyListener
 */
public com.amtrak.messagebean.MessageListener getReplyListener() {
	return fieldReplyListener;
}
/**
 * Gets the requestListener property (com.amtrak.messagebean.MessageListener) value.
 * @return The requestListener property value.
 * @see #setRequestListener
 */
public com.amtrak.messagebean.MessageListener getRequestListener() {
	return fieldRequestListener;
}
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public MessageEvent processMessage(MessageEvent message) {

	// fire the event to the appropriate listener
	switch (message.getMessageType()) {
		case MessageEvent.DATA_MESSAGE:
			if (getDataListener()!=null) {
				message = getDataListener().processMessage(message);
			}
			break;

		case MessageEvent.CONTROL_MESSAGE:
			if (getControlListener()!=null) {
				message = getControlListener().processMessage(message);
			}
			break;

		case MessageEvent.REQUEST_MESSAGE:
			if (getRequestListener()!=null) {
				message = getRequestListener().processMessage(message);
			}
			break;

		case MessageEvent.REPLY_MESSAGE:
			if (getReplyListener()!=null) {
				message = getReplyListener().processMessage(message);
			}
			break;

		case MessageEvent.LOG_MESSAGE:
			if (getLogListener()!=null) {
				message = getLogListener().processMessage(message);
			}
			break;

		default:
			getLogger().fatal("Invalid message type " + message.getMessageType() + " passed");
			break;
	}
			
	message = fireMessageEvent(message);
	return message;
}
/**
 * Sets the controlListener property (com.amtrak.messagebean.MessageListener) value.
 * @param controlListener The new value for the property.
 * @see #getControlListener
 */
public void setControlListener(com.amtrak.messagebean.MessageListener controlListener) {
	fieldControlListener = controlListener;
}
/**
 * Sets the dataListener property (com.amtrak.messagebean.MessageListener) value.
 * @param dataListener The new value for the property.
 * @see #getDataListener
 */
public void setDataListener(com.amtrak.messagebean.MessageListener dataListener) {
	fieldDataListener = dataListener;
}
/**
 * Sets the logListener property (com.amtrak.messagebean.MessageListener) value.
 * @param logListener The new value for the property.
 * @see #getLogListener
 */
public void setLogListener(com.amtrak.messagebean.MessageListener logListener) {
	fieldLogListener = logListener;
}
/**
 * Sets the replyListener property (com.amtrak.messagebean.MessageListener) value.
 * @param replyListener The new value for the property.
 * @see #getReplyListener
 */
public void setReplyListener(com.amtrak.messagebean.MessageListener replyListener) {
	fieldReplyListener = replyListener;
}
/**
 * Sets the requestListener property (com.amtrak.messagebean.MessageListener) value.
 * @param requestListener The new value for the property.
 * @see #getRequestListener
 */
public void setRequestListener(com.amtrak.messagebean.MessageListener requestListener) {
	fieldRequestListener = requestListener;
}
}
