package com.amtrak.messagebean.beans;

import com.amtrak.messageevent.*;
import com.amtrak.util.*;
import java.util.*;
/**
 * Insert the type's description here.
 * Creation date: (2/27/2002 5:12:19 PM)
 * @author: 
 */
public class Heartbeat extends com.amtrak.messagebean.AbstractMessageSource {
	private com.amtrak.util.Timer timer = null;
	private int fieldHeartBeatInterval = 0;
	private boolean fieldHeartBeatInhibited = false;
	public final static transient java.lang.String CONTENT_HEARTBEAT = "HEARTBEAT";
	private java.lang.String fieldMessageSource = new String("HeartBeat");
/**
 * Heartbeat constructor comment.
 */
public Heartbeat() {
	super();
}
/**
 * Gets the heartBeatInhibited property (boolean) value.
 * @return The heartBeatInhibited property value.
 * @see #setHeartBeatInhibited
 */
public boolean getHeartBeatInhibited() {
	return fieldHeartBeatInhibited;
}
/**
 * Gets the heartBeatInterval property (int) value.
 * @return The heartBeatInterval property value.
 * @see #setHeartBeatInterval
 */
public int getHeartBeatInterval() {
	return fieldHeartBeatInterval;
}
/**
 * Gets the messageSource property (java.lang.String) value.
 * @return The messageSource property value.
 * @see #setMessageSource
 */
public java.lang.String getMessageSource() {
	return fieldMessageSource;
}
/**
 * Insert the method's description here.
 * Creation date: (2/28/2002 7:14:57 AM)
 * @return com.amtrak.util.Timer
 */
protected com.amtrak.util.Timer getTimer() {
	return timer;
}
/**
 * Insert the method's description here.
 * Creation date: (2/28/2002 7:14:57 AM)
 * @param newTimer com.amtrak.util.Timer
 */
protected void resetTimer() {
	
	// if there is already a timer, cancel it.
	if (getTimer()!=null) {
		getTimer().cancel();
		timer = null;
	}

	// if we are in design time or if the interval is < 0, 
	//   then we do not start a timer.
	if (java.beans.Beans.isDesignTime() || (getHeartBeatInterval()<=0)) {
		return;
	}	

	TimeoutHandler handler = new TimeoutHandler() {
			public void processTimeout() {
				sendHeartBeat();
			};
		};
			
	timer = new com.amtrak.util.Timer(handler, getHeartBeatInterval(), Calendar.SECOND, true);
	timer.schedule();	
}
/**
 * Sends a heart beat message
 */
protected void sendHeartBeat() {
	if (!getHeartBeatInhibited()) {
		DataMessageEvent message = new DataMessageEvent(this, getMessageSource(), CONTENT_HEARTBEAT);
		fireMessageEvent(message);
	}  
	
}
/**
 * Sets the heartBeatInhibited property (boolean) value.
 * @param heartBeatInhibited The new value for the property.
 * @see #getHeartBeatInhibited
 */
public void setHeartBeatInhibited(boolean heartBeatInhibited) {
	boolean oldValue = fieldHeartBeatInhibited;
	fieldHeartBeatInhibited = heartBeatInhibited;
	firePropertyChange("heartBeatInhibited", new Boolean(oldValue), new Boolean(heartBeatInhibited));
	resetTimer();
}
/**
 * Sets the heartBeatInterval property (int) value.
 * @param heartBeatInterval The new value for the property.
 * @see #getHeartBeatInterval
 */
public void setHeartBeatInterval(int heartBeatInterval) {
	int oldValue = fieldHeartBeatInterval;
	fieldHeartBeatInterval = heartBeatInterval;
	firePropertyChange("heartBeatInterval", new Integer(oldValue), new Integer(heartBeatInterval));
	resetTimer();
}
/**
 * Sets the messageSource property (java.lang.String) value.
 * @param messageSource The new value for the property.
 * @see #getMessageSource
 */
public void setMessageSource(java.lang.String messageSource) {
	String oldValue = fieldMessageSource;
	fieldMessageSource = messageSource;
	firePropertyChange("messageSource", oldValue, messageSource);
	resetTimer();
}
}
