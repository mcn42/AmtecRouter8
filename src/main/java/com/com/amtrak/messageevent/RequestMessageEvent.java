package com.amtrak.messageevent;

import com.amtrak.util.*;
import org.w3c.dom.*;
/**
 * Request message.
 *
 * Request messages request data from the gateway.
 *
 * @author: John Hoffmann
 */
public class RequestMessageEvent extends MessageEvent {
	private com.amtrak.util.XMLSource originalRequest = null;
/**
 * Creates a message event, keeping the other information
 * the same - close to a clone, but keeps all of the objects
 * uncloned.
 *
 * Useful for reformatting messages.
 *
 * @param orig - the event to base it on.
 */
public RequestMessageEvent(MessageEvent orig) {
	super(orig);
	saveOriginalRequest();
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
public RequestMessageEvent(MessageEvent orig, com.amtrak.util.XMLSource data) {
	super(orig, data);
	setOriginalRequest(data);
}
/**
 * Creates an empty request message.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 */
public RequestMessageEvent(Object source, String messageSource) {
	super(source, messageSource);
}
/**
 * Creates a message with data in a DOM.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param data javax.xml.bind.MarshallableRootElement - the data content for this event
 */
public RequestMessageEvent(Object source, String messageSource, Object data) {
	super(source, messageSource, data);
	saveOriginalRequest();
}
/**
 * Creates a message with data in a DOM.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param data javax.xml.bind.MarshallableRootElement - the data content for this event
 */
public RequestMessageEvent(Object source, String messageSource, Object data, RequestMessageEvent origRequest) {
	super(source, messageSource, data);
	this.originalRequest = origRequest.getOriginalRequest();
}
/**
 * Creates a request message event with no data, specifying the data content class.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param dataContent java.lang.String - a description of the data content - by convention,
 *            the JAXB class name corresponding to the bean that applies to this
 *            XML content.
 */
public RequestMessageEvent(Object source, String messageSource, String dataContent) {
	super(source, messageSource, dataContent);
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
 */
public RequestMessageEvent(Object source, String messageSource, String dataContent, Document document) {
	super(source, messageSource, dataContent, document);
	saveOriginalRequest();
}
/**
 * Creates a message with data in a DOM.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param document - the DOM containing the message's data.
 */
public RequestMessageEvent(Object source, String messageSource, Document document) {
	super(source, messageSource, document);
	saveOriginalRequest();
}
/**
 * Implements the clone function.
 * @return java.lang.Object
 */
public Object clone() {
	RequestMessageEvent clone  = new RequestMessageEvent(getSource(), getMessageSource());
	return cloneFields(clone);
}
/**
 * Returns the message type.
 * @return int - the message type.
 */
public int getMessageType() {
	return REQUEST_MESSAGE;
}
/**
 * Insert the method's description here.
 * Creation date: (1/16/2003 1:44:43 PM)
 * @return com.amtrak.util.XMLSource
 */
public com.amtrak.util.XMLSource getOriginalRequest() {
	return originalRequest;
}
/**
 * Insert the method's description here.
 * Creation date: (1/16/2003 2:01:21 PM)
 */
public void overrideOriginalRequest(XMLSource source) {
	originalRequest = source;
}
/**
 * To set the original request based on the original XML source.
 * Creation date: (1/16/2003 2:01:21 PM)
 */
private void saveOriginalRequest() {
	setOriginalRequest(getXmlSource());
}
/**
 * Insert the method's description here.
 * Creation date: (1/16/2003 2:01:21 PM)
 */
private void setOriginalRequest(XMLSource source) {
	if (originalRequest == null) {
		originalRequest = source;
	}
}
/**
 * Insert the method's description here.
 * Creation date: (3/14/2002 11:24:01 AM)
 * @param newXmlSource com.amtrak.util.XMLSource
 */
public void setXmlSource(com.amtrak.util.XMLSource newXmlSource) {
	super.setXmlSource(newXmlSource);
	saveOriginalRequest();
}
}
