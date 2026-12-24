package com.amtrak.messagebean.beans;

/**
 * A simple filter that allows all messages to be passed.
 * @author: John Hoffmann
 */
public class NullFilter extends com.amtrak.messagebean.AbstractMessageFilter {
/**
 * NullFilter constructor comment.
 */
public NullFilter() {
	super();
}
/**
 * Determines whether the message should be passed on the chain, or skipped.  Derived
 * classes should return true if the message should be passed on (not be filtered), or
 * false if the message should be filtered.
 *
 * This filters passes all messages.
 *
 * @return boolean - if true, the message will be passed on for processing. If false,
 *    the message will be dropped in the bit bucket.
 *
 * @param message com.amtrak.messageevent.MessageEvent - the message under examination.
 */
public boolean passesFilter(com.amtrak.messageevent.MessageEvent message) {
	return true;
}
}
