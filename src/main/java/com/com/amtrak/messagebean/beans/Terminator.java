/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.messagebean.beans;

import org.apache.logging.log4j.*;
/**
 * Terminal Bean - logs a message if encounterd.
 *
 * @author: John Hoffmann
 */
public class Terminator implements com.amtrak.messagebean.MessageListener {
	public static class ActionIfInvoked {
		String action;
		private ActionIfInvoked(String theAction) {action=theAction; };
	}
	public static final ActionIfInvoked LOG_ERROR = new ActionIfInvoked("Error");
	public static final ActionIfInvoked NO_ACTION = new ActionIfInvoked("No Action");
	public static final ActionIfInvoked LOG_FATAL = new ActionIfInvoked("Fatal");
	public static final ActionIfInvoked LOG_INFO = new ActionIfInvoked("Info");

	private ActionIfInvoked actionIfInvoked = LOG_ERROR;

	private java.lang.String id = "?";
/**
 * Terminator constructor comment.
 */
public Terminator() {
	super();
}
/**
 * Return the action to be performed if invoked.
 * @return com.amtrak.messagebean.beans.Terminator.ActionIfInvoked
 */
public com.amtrak.messagebean.beans.Terminator.ActionIfInvoked getActionIfInvoked() {
	return actionIfInvoked;
}
/**
 * Insert the method's description here.
 * Creation date: (1/15/2002 9:37:00 AM)
 * @return java.lang.String
 */
public java.lang.String getId() {
	return id;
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
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public com.amtrak.messageevent.MessageEvent processMessage(com.amtrak.messageevent.MessageEvent message) {
	if (getActionIfInvoked()!=NO_ACTION) {
		StringBuffer b = new StringBuffer("Message received");

		if (getId() != null) {
			b.append(" at "+getId() + ":");
		} else {
			b.append(":");
		}
		b.append("\n");
		b.append(message.toString());

		if (getActionIfInvoked()==LOG_INFO) {
			getLogger().info(b.toString());
		} else if (getActionIfInvoked()==LOG_ERROR) {
			getLogger().error(b.toString());
		} else if (getActionIfInvoked()==LOG_FATAL) {
			getLogger().fatal(b.toString());
			System.exit(1);
		}
	}
	return null;
}
/**
 * Set the action to be performed if invoked.
 * @param newActionIfInvoked com.amtrak.messagebean.beans.Terminator.ActionIfInvoked
 */
public void setActionIfInvoked(com.amtrak.messagebean.beans.Terminator.ActionIfInvoked newActionIfInvoked) {
	actionIfInvoked = newActionIfInvoked;
}
/**
 * Insert the method's description here.
 * Creation date: (1/15/2002 9:37:00 AM)
 * @param newId java.lang.String
 */
public void setId(java.lang.String newId) {
	id = newId;
}
}
