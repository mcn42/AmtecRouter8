package com.amtrak.beans;

import com.amtrak.interfaces.*;
/**
 * Insert the type's description here.
 * Creation date: (10/25/2002 7:24:28 PM)
 * @author: 
 */
public class CETCHeartbeat extends CETCChannel {

	public static final java.lang.String NAME = "HEARTBEAT";


/**
 * CETCHeartbeat constructor comment.
 */
public CETCHeartbeat() {
	super();
	setName(NAME);
}
/**
 * CETCHeartbeat constructor comment.
 * @param name java.lang.String
 * @param connection com.amtrak.interfaces.CETCSocketConnection
 */
public CETCHeartbeat(com.amtrak.config.CETCConfiguration config) {
	super(NAME, config);
}
/**
 * Insert the method's description here.
 * Creation date: (10/25/2002 7:24:28 PM)
 * @param request java.lang.String
 */
public com.amtrak.messageevent.RequestMessageEvent prepareRequestMessage(String request) {
	// no incoming requests expected
	return null;
}
}
