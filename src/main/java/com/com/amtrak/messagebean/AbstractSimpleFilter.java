/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.messagebean;

import org.apache.logging.log4j.*;
import com.amtrak.messageevent.*;

/**
 * Insert the type's description here.
 * Creation date: (1/11/2002 8:44:30 AM)
 * @author: 
 */
public abstract class AbstractSimpleFilter extends AbstractMessageFilter {
	protected transient java.beans.PropertyChangeSupport propertyChange;
	private int fieldMessageType = 0;
	private java.lang.String fieldMessageSource = new String();
	private java.lang.String fieldContentName = new String();
	public final static transient int MATCH_ANY_MESSAGE_TYPE = -1;
/**
 * AbstractSimpleFilter constructor comment.
 */
public AbstractSimpleFilter() {
	super();
}
/**
 * The addPropertyChangeListener method was generated to support the propertyChange field.
 */
public synchronized void addPropertyChangeListener(java.beans.PropertyChangeListener listener) {
	getPropertyChange().addPropertyChangeListener(listener);
}
/**
 * The addPropertyChangeListener method was generated to support the propertyChange field.
 */
public synchronized void addPropertyChangeListener(java.lang.String propertyName, java.beans.PropertyChangeListener listener) {
	getPropertyChange().addPropertyChangeListener(propertyName, listener);
}
/**
 * Returns true if the contentName of the event matches the content name specified
 * in this filter or if no content name is specified in this filter.  Returns false
 * otherwise.
 *
 * @return boolean
 * @param event com.amtrak.messageevent.MessageEvent
 */
protected boolean contentNameMatches(com.amtrak.messageevent.MessageEvent event) {
	
	if ((getContentName()==null) || (getContentName().length()==0) ) {
		return true;
	}

	return (getContentName().equals(event.getContentName()));
	
}
/**
 * The firePropertyChange method was generated to support the propertyChange field.
 */
public void firePropertyChange(java.beans.PropertyChangeEvent evt) {
	getPropertyChange().firePropertyChange(evt);
}
/**
 * The firePropertyChange method was generated to support the propertyChange field.
 */
public void firePropertyChange(java.lang.String propertyName, int oldValue, int newValue) {
	getPropertyChange().firePropertyChange(propertyName, oldValue, newValue);
}
/**
 * The firePropertyChange method was generated to support the propertyChange field.
 */
public void firePropertyChange(java.lang.String propertyName, java.lang.Object oldValue, java.lang.Object newValue) {
	getPropertyChange().firePropertyChange(propertyName, oldValue, newValue);
}
/**
 * The firePropertyChange method was generated to support the propertyChange field.
 */
public void firePropertyChange(java.lang.String propertyName, boolean oldValue, boolean newValue) {
	getPropertyChange().firePropertyChange(propertyName, oldValue, newValue);
}
/**
 * Gets the contentName property (java.lang.String) value.
 * @return The contentName property value.
 * @see #setContentName
 */
public java.lang.String getContentName() {
	return fieldContentName;
}
/**
 * Insert the method's description here.
 * Creation date: (1/13/2003 3:56:02 PM)
 * @return org.apache.log4j.Logger
 */
protected Logger getLogger() {
	return LogManager.getLogger(this.getClass().getName());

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
 * Gets the messageType property (int) value.
 * @return The messageType property value.
 * @see #setMessageType
 */
public int getMessageType() {
	return fieldMessageType;
}
/**
 * Accessor for the propertyChange field.
 */
protected java.beans.PropertyChangeSupport getPropertyChange() {
	if (propertyChange == null) {
		propertyChange = new java.beans.PropertyChangeSupport(this);
	};
	return propertyChange;
}
/**
 * The hasListeners method was generated to support the propertyChange field.
 */
public synchronized boolean hasListeners(java.lang.String propertyName) {
	return getPropertyChange().hasListeners(propertyName);
}
/**
 * Returns true if the messageSource of the event matches the source specified
 * in this filter or if no source is specified in this filter.  Returns false
 * otherwise.
 *
 * @return boolean
 * @param event com.amtrak.messageevent.MessageEvent
 */
protected boolean messageSourceMatches(com.amtrak.messageevent.MessageEvent event) {
	
	if ((getMessageSource()==null) || (getMessageSource().length()==0) ) {
		return true;
	}

	return (getMessageSource().equals(event.getMessageSource()));
	
}
/**
 * Returns true if the messageType of the event matches the type specified
 * in this filter or if no type is specified in this filter.  Returns false
 * otherwise.
 *
 * @return boolean
 * @param event com.amtrak.messageevent.MessageEvent
 */
protected boolean messageTypeMatches(com.amtrak.messageevent.MessageEvent event) {

	switch (getMessageType()) {
		case MessageEvent.CONTROL_MESSAGE:
		case MessageEvent.DATA_MESSAGE:
		case MessageEvent.LOG_MESSAGE:
		case MessageEvent.REPLY_MESSAGE:
		case MessageEvent.REQUEST_MESSAGE:
			return (event.getMessageType()==getMessageType());
		default:
			return true;
	}
	
}
/**
 * The removePropertyChangeListener method was generated to support the propertyChange field.
 */
public synchronized void removePropertyChangeListener(java.beans.PropertyChangeListener listener) {
	getPropertyChange().removePropertyChangeListener(listener);
}
/**
 * The removePropertyChangeListener method was generated to support the propertyChange field.
 */
public synchronized void removePropertyChangeListener(java.lang.String propertyName, java.beans.PropertyChangeListener listener) {
	getPropertyChange().removePropertyChangeListener(propertyName, listener);
}
/**
 * Sets the contentName property (java.lang.String) value.
 * @param contentName The new value for the property.
 * @see #getContentName
 */
public void setContentName(java.lang.String contentName) {
	String oldValue = fieldContentName;
	fieldContentName = contentName;
	firePropertyChange("contentName", oldValue, contentName);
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
}
/**
 * Sets the messageType property (int) value.
 * @param messageType The new value for the property.
 * @see #getMessageType
 */
public void setMessageType(int messageType) {
	int oldValue = fieldMessageType;
	fieldMessageType = messageType;
	firePropertyChange("messageType", new Integer(oldValue), new Integer(messageType));
}
}
