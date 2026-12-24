package com.amtrak.messagebean;

import java.io.*;
/**
 * Insert the type's description here.
 * Creation date: (12/21/2001 9:10:42 AM)
 * @author: 
 */
public abstract class AbstractMessageFilter extends AbstractMessagePipe implements Serializable {
	private transient boolean messageProcessed;
/**
 * AbstractMessageFilter constructor comment.
 */
public AbstractMessageFilter() {
	super();
}
/**
 * Converts from a serialized hex string to a filter.
 *
 * @return com.amtrak.messagebean.AbstractMessageFilter - the unserialized data
 * @param s java.lang.String - the serialized string
 */
public final static AbstractMessageFilter fromSerializedString(String s) throws IOException {
	try {
		return (AbstractMessageFilter) com.amtrak.util.StringUtil.deserializeFromString(s);
	} catch (java.io.IOException e) {
		throw e;
	} catch (ClassNotFoundException e) {
		throw new IOException ("Unable to find class " + e.getMessage());
	}
}
/**
 * Insert the method's description here.
 * Creation date: (12/21/2001 9:23:38 AM)
 * @return boolean
 */
public boolean isMessageProcessed() {
	return messageProcessed;
}
/**
 * Determines whether the message should be passed on the chain, or skipped.  Derived
 * classes should return true if the message should be passed on (not be filtered), or
 * false if the message should be filtered.
 *
 * @return boolean - if true, the message will be passed on for processing. If false,
 *    the message will be dropped in the bit bucket.
 *
 * @param message com.amtrak.messageevent.MessageEvent - the message under examination.
 */
public abstract boolean passesFilter(com.amtrak.messageevent.MessageEvent message);
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public com.amtrak.messageevent.MessageEvent processMessage(com.amtrak.messageevent.MessageEvent message) {
	if (passesFilter(message)) {
		if (getLogger().isDebugEnabled()) {
			getLogger().debug("Message passes filter: " + message.getContentName());
		}
		setMessageProcessed(true);
		return fireMessageEvent(message);
	} else {
		if (getLogger().isDebugEnabled()) {
			getLogger().debug("Message failed filter: " + message.getContentName());
		}
		setMessageProcessed(false);
		return message;
	}
}
/**
 * Insert the method's description here.
 * Creation date: (12/21/2001 9:23:38 AM)
 * @param newMessageProcessed boolean
 */
public void setMessageProcessed(boolean newMessageProcessed) {
	messageProcessed = newMessageProcessed;
}
/**
 * Converts a filter to an hex string
 * @return java.lang.String - the serialized data, converted to ascii hex.
 * @param filter com.amtrak.messagebean.AbstractMessageFilter - the filter to be serialized.
 */
public final static String toSerializedString(AbstractMessageFilter filter) throws IOException {
	return com.amtrak.util.StringUtil.serializeToString(filter);
}
}
