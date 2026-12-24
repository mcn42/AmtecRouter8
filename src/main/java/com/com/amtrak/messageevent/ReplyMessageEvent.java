package com.amtrak.messageevent;

import org.w3c.dom.*;
/**
 * Reply message.
 *
 * Reply messages are sent in response to request messages, and include enough information to
 * match the request to the reply.
 *
 * @author: John Hoffmann
 */
public class ReplyMessageEvent extends MessageEvent {
	private boolean fieldSatisfied = true;
	private RequestMessageEvent fieldRequestMessage = null;
	private java.lang.String fieldErrorMessage = new String();
	public final static transient java.lang.String REQUEST_FAILED = "REQUEST FAILED";
/**
 * Creates a message event, keeping the other information
 * the same - close to a clone, but keeps all of the objects
 * uncloned.
 *
 * Useful for reformatting messages.
 *
 * @param orig - the event to base it on.
 * @param data - the new data for the event.
 */
public ReplyMessageEvent(ReplyMessageEvent orig) {
	super(orig);

	if (orig instanceof ReplyMessageEvent) {
		ReplyMessageEvent reply = (ReplyMessageEvent) orig;
		setErrorMessage(reply.getErrorMessage());
		setRequestMessage(reply.getRequestMessage());
		setSatisfied(reply.getSatisfied());
	}
	
}
/**
 * Creates a message event, keeping the other information
 * the same - close to a clone, but keeps all of the objects
 * uncloned.
 *
 * Useful for reformatting messages.
 *
 * @param orig - the event to base it on.
 * @param data - the new data for the event.
 */
public ReplyMessageEvent(ReplyMessageEvent orig, com.amtrak.util.XMLSource data) {
	super(orig, data);

	if (orig instanceof ReplyMessageEvent) {
		ReplyMessageEvent reply = (ReplyMessageEvent) orig;
		setErrorMessage(reply.getErrorMessage());
		setRequestMessage(reply.getRequestMessage());
		setSatisfied(reply.getSatisfied());
	}
	
}
/**
 * Creates an empty reply message.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 */
public ReplyMessageEvent(Object source, String messageSource) {
	super(source, messageSource);

}
/**
 * Creates a reply message with data in a JAXB bean.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param document - the DOM containing the message's data.
 */
public ReplyMessageEvent(Object source, String messageSource, Object data) {
	super(source, messageSource, data);

}
/**
 * Creates a reply message with data in a JAXB bean.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param document - the DOM containing the message's data.
 */
public ReplyMessageEvent(Object source, String messageSource, Object data, RequestMessageEvent request) {
	super(source, messageSource, data);
	setRequestMessage(request);

}
/**
 * Creates a control message event with no data, specifying the data content.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param dataContent java.lang.String - a description of the data content - by convention,
 *            the JAXB class name corresponding to the bean that applies to this
 *            XML content.
 * @param document - the DOM containing the message's data.
 * @param request - the message that generated this reply
 */
public ReplyMessageEvent(Object source, String messageSource, String dataContent, Document document, RequestMessageEvent request) {
	super(source, messageSource, dataContent, document);
	setRequestMessage(request);
}
/**
 * Creates a reply message with data in a DOM.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param document - the DOM containing the message's data.
 */
public ReplyMessageEvent(Object source, String messageSource, Document document) {
	super(source, messageSource, document);

}
/**
 * Creates a control message with data in a DOM, and specifying the source content.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param document - the DOM containing the control message's data.
 * @param request - the request message generating this reply
 */
public ReplyMessageEvent(Object source, String messageSource, Document document, RequestMessageEvent request) {
	super(source, messageSource, request.getContentName(), document);
	setRequestMessage(request);
}
/**
 * Implements the clone function.
 * @return java.lang.Object
 */
public Object clone() {
	ReplyMessageEvent clone  = new ReplyMessageEvent(getSource(), getMessageSource());
	clone.setRequestMessage(getRequestMessage());
	return cloneFields(clone);
}
/**
 * Compares two ReplyMessageEvents (override of MessageEvent.equals())
 * @return boolean
 * @param o java.lang.Object
 */
public boolean equals(Object o) {
	if (!super.equals(o)) {
		return false;
	}

	ReplyMessageEvent r = (ReplyMessageEvent) o;
	if (getRequestMessage().equals(r.getRequestMessage())) {
		return true;
		}

	return false;
}
/**
 * Gets the errorMessage property (java.lang.String) value.
 * @return The errorMessage property value.
 * @see #setErrorMessage
 */
public java.lang.String getErrorMessage() {
	return fieldErrorMessage;
}
/**
 * Returns the message type.
 * @return int - the message type.
 */
public int getMessageType() {
	return REPLY_MESSAGE;
}
/**
 * Gets the requestMessage property (com.amtrak.messageevent.RequestMessageEvent) value.
 * @return The requestMessage property value.
 * @see #setRequestMessage
 */
public RequestMessageEvent getRequestMessage() {
	return fieldRequestMessage;
}
/**
 * Gets the satisified property (boolean) value.
 * @return The satisified property value.
 * @see #setSatisified
 */
public boolean getSatisfied() {
	return fieldSatisfied;
}
/**
 * Sets the errorMessage property (java.lang.String) value.
 * @param errorMessage The new value for the property.
 * @see #getErrorMessage
 */
public void setErrorMessage(java.lang.String errorMessage) {
	fieldErrorMessage = errorMessage;
}
/**
 * Sets the requestMessage property (com.amtrak.messageevent.RequestMessageEvent) value.
 * @param requestMessage The new value for the property.
 * @see #getRequestMessage
 */
public void setRequestMessage(RequestMessageEvent requestMessage) {
	fieldRequestMessage = requestMessage;
	if (requestMessage != null) {
		setMessageId(requestMessage.getMessageId());
	}
}
/**
 * Sets the satisified property (boolean) value.
 * @param satisified The new value for the property.
 * @see #getSatisified
 */
public void setSatisfied(boolean satisfied) {
	fieldSatisfied = satisfied;
}
/**
 * Insert the method's description here.
 * Creation date: (11/21/2002 11:55:02 AM)
 * @return java.lang.String
 */
public String toString() {
	StringBuffer b = new StringBuffer(super.toString());
	if (getErrorMessage()!=null) {
		b.append(", error message = ");
		b.append(getErrorMessage());
	} else {
		b.append(", no error message");
	}
			
	return b.toString();
}
}
