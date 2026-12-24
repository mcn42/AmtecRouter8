/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.messagebean;

import org.apache.logging.log4j.*;
import com.amtrak.messageevent.*;
/**
 * Abstract class implementing the MessageSource interface.  
 *
 * This class provides support for setting and clearing the
 * MessageEventListeners, and for firing a message event.
 *
 * The derived classes are meant to run in a separate thread, and should implement the
 * run method of runnable to do the work.
 *
 * @author: John Hoffmann
 */
public abstract class AbstractRunnableMessageSource implements MessageSource, Runnable {
	private MessageListener fieldMessageListener = null;
	protected transient java.beans.PropertyChangeSupport propertyChange;
	private java.lang.String fieldDataContent = MessageEvent.DATA_CONTENT_NOT_SPECIFIED;
	private java.lang.String fieldMessageSource = "Unknown Source";
	private int fieldMessageType = MessageEvent.DATA_MESSAGE;
	private java.lang.String fieldOperation = "";
/**
 * AbstractMessageSource constructor comment.
 */
public AbstractRunnableMessageSource() {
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
 * Fires a message event.
 *
 * fireMessageEvent should be called whenever a message becomes availabe for processing.
 *
 * @param event com.amtrak.messagebean.MessageEvent
 */
protected void fireMessageEvent(MessageEvent event) {
	if (getMessageListener()!=null) {
		getMessageListener().processMessage(event);
	}
}
/**
 * Creates and fires a message event.
 *
 * @param doc org.w3c.dom.Document
 */
protected void fireMessageEvent(org.w3c.dom.Document doc) {

	
	
}
/**
 * Creates and fires a message event.
 *
 * @param doc org.w3c.dom.Document - the document to be sent in the message
 * @param request - if not null, the request that this reply corresponds do.  Only
 *                  has significance for reply message events.
 */
protected void fireMessageEvent(org.w3c.dom.Document doc, RequestMessageEvent request) {

	MessageEvent event = null;
	
	switch (getMessageType()) {
		case MessageEvent.DATA_MESSAGE:
			event = new DataMessageEvent(this, getMessageSource(), getDataContent(), doc);
			break;
		case MessageEvent.LOG_MESSAGE:
			event = new LogMessageEvent(this, getMessageSource(), getDataContent(), doc);
			break;
		case MessageEvent.CONTROL_MESSAGE:
			event = new ControlMessageEvent(this, getMessageSource(), getDataContent(), doc);
			break;
		case MessageEvent.REQUEST_MESSAGE:
			event = new RequestMessageEvent(this, getMessageSource(), getDataContent(), doc);
			break;
		case MessageEvent.REPLY_MESSAGE:
			if (request==null) {
				getLogger().fatal("Reply message being sent with no corresponding request");
				System.exit(1);
				return;
			}
			event = new ReplyMessageEvent(this, getMessageSource(), getDataContent(), doc, request);
			break;
		default:
			getLogger().fatal("Invalid message type specified in MessageSource bean: " + getMessageType());
			System.exit(1);
			break;
	}

	fireMessageEvent(event);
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
 * Gets the dataContent property (java.lang.String) value.
 * @return The dataContent property value.
 * @see #setDataContent
 */
public java.lang.String getDataContent() {
	return fieldDataContent;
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
 * Get the message listener (possibly null) that is notified when an event occurs.
 *
 * @return com.amtrak.messagebean.MessageListener - the listener to be notified
 * @see #setMessageListener
 */
public MessageListener getMessageListener() {
	return fieldMessageListener;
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
 * Gets the operation property (java.lang.String) value.
 * @return The operation property value.
 * @see #setOperation
 */
public java.lang.String getOperation() {
	return fieldOperation;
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
 * Sets the dataContent property (java.lang.String) value.
 * @param dataContent The new value for the property.
 * @see #getDataContent
 */
public void setDataContent(java.lang.String dataContent) {
	String oldValue = fieldDataContent;
	fieldDataContent = dataContent;
	firePropertyChange("dataContent", oldValue, dataContent);
}
/**
/**
 * Add/replace a message listener that will be notified when a message becomes
 * available.
 *
 * @param messageListener com.amtrak.messagebean.MessageListener - the listener to add.
 * @see #getMessageListener
 */
public void setMessageListener(MessageListener messageListener) {
	fieldMessageListener = messageListener;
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
/**
 * Sets the operation property (java.lang.String) value.
 * @param operation The new value for the property.
 * @see #getOperation
 */
public void setOperation(java.lang.String operation) {
	String oldValue = fieldOperation;
	fieldOperation = operation;
	firePropertyChange("operation", oldValue, operation);
}
}
