package com.amtrak.messagebean.beans;

/**
 * Insert the type's description here.
 * Creation date: (1/11/2002 8:51:40 AM)
 * @author: 
 */
public class SimpleOrFilter extends com.amtrak.messagebean.AbstractSimpleFilter {
/**
 * SimpleOrFilter constructor comment.
 */
public SimpleOrFilter() {
	super();
}
/**
 * Returns true if any of the parameters match.
 * @return boolean
 * @param event com.amtrak.messageevent.MessageEvent
 */
public boolean passesFilter(com.amtrak.messageevent.MessageEvent event) {
	return this.contentNameMatches(event) || this.messageSourceMatches(event) || this.messageTypeMatches(event);
}
}
