package com.amtrak.messagebean;

import com.amtrak.messageevent.*;
import com.amtrak.util.*;
/**
 * Removes /filters duplicate messages.
 *
 * This abstract class filters duplicated messages. For each message event received,
 * it checks its history to see if this message is a duplicate.  If it is, it is not
 * propagated.
 *
 * The class uses two abstract methods to generate a key string (keyString()) and a
 * match string (matchString()) from a message event.  When an event is received, the
 * key string is used as the key to look up in a map of received transactions.  If the key
 * is not in the map, the key and match strings are added to the map, and the message
 * is forwarded on.  If the key is in the map, the corresponding string is matched against
 * the generated match string.  If the match strings are equal, no message is forwarded.
 * If the match strings are not equal, the message is forwarded and the original match
 * string is replaced with the generated match string.
 *
 * To prevent the history from growing forever, it is pruned whenever the number of
 * elements in the map exceed a maximum.  .
 *
 * This class has one property - the maximum number of messages that it will track.  When that maximum
 * is hit, the oldest message is deleted from the set.
 * @author: 
 */
public abstract class AbstractDuplicateMessageFilter extends com.amtrak.messagebean.AbstractMessagePipe {
	
	private transient final CacheMap messageMap = new CacheMap(500);	// default to 500 elements in the cache.
		

/**
 * DuplicateMessageFilter constructor comment.
 */
public AbstractDuplicateMessageFilter() {
	super();
}
/**
 * Gets the maximum size the history should grow to
 * @return int
 */
public int getMessageHistorySize() {
	return getMessageMap().getMaxElements();
}
/**
 * Should create a "key" string from the message, that uniquely identifies the key for
 * matching.
 * @return java.lang.String - the key string
 * @param e com.amtrak.messageevent.MessageEvent - the event.
 */
protected abstract String keyString(MessageEvent e);
/**
 * Creates a "match" string from the message, to compare against a previous message.
 * @return java.lang.String
 * @param e com.amtrak.messageevent.MessageEvent
 */
protected abstract String matchString(MessageEvent e);
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public MessageEvent processMessage(MessageEvent message) {
	String key =  keyString(message);
	String match = matchString(message);

	if ((key==null) || (match==null)) {
		handleNotDuplicateMessage(message);
		fireMessageEvent(message);
		return message;
	}

	String oldMatch = (String)getMessageMap().get(key);
	if ((oldMatch != null) && oldMatch.equals(match)) {
		handleDuplicateMessage(message);
		return message;
	}

	// not a duplicate
	handleNotDuplicateMessage(message);
	if (oldMatch!=null) {
		getMessageMap().remove(key);
	}
	getMessageMap().put(key, match);
	fireMessageEvent(message);
	return message;
}

/**
 * Placeholder function, meant to be overridden, that does
 * special processing when a non-duplicate message is encountered.
 * The default implementation does nothing.
 * @param message - the non-duplicate message.
 */
protected void handleNotDuplicateMessage(MessageEvent message) {
	
}
/**
 * Placeholder function, meant to be overridden, that does special
 * processing whn a duplicate message is encountered.  The default
 * implementation does nothing.
 * @param message
 */
protected void handleDuplicateMessage(MessageEvent message) {
}
/**
 * Sets the message history size.
 * @param newMessageHistorySize int
 */
public void setMessageHistorySize(int newMessageHistorySize) {
	getMessageMap().setMaxElements(newMessageHistorySize);
}

private CacheMap getMessageMap() {
	return messageMap;
}
/**
 * Clears the message history, so that all messages will be treated as non-duplicates.
 *
 */
public void clearMessageHistory() {
	getMessageMap().clear();
}

}
