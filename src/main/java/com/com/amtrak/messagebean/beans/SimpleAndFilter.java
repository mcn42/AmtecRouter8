package com.amtrak.messagebean.beans;

import com.amtrak.messageevent.*;
/**
 * Insert the type's description here.
 * Creation date: (1/11/2002 8:51:14 AM)
 * @author: 
 */
public class SimpleAndFilter extends com.amtrak.messagebean.AbstractSimpleFilter {
/**
 * SimpleAndFilter constructor comment.
 */
public SimpleAndFilter() {
	super();
}
/**
 * Returns true if the filter matches, false otherwise
 * @return boolean
 * @param event com.amtrak.messageevent.MessageEvent
 */
public boolean passesFilter(MessageEvent event) {
	return (this.contentNameMatches(event) && this.messageSourceMatches(event) && this.messageTypeMatches(event) );
}
}
