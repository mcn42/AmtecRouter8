package com.amtrak.messageevent;

import org.w3c.dom.*;
/**
 * Insert the type's description here.
 * Creation date: (11/26/2001 1:32:02 PM)
 * @author: 
 */
public class LogMessageEvent extends MessageEvent {
/**
 * Creates a message event, keeping the other information
 * the same - close to a clone, but keeps all of the objects
 * uncloned.
 *
 * Useful for reformatting messages.
 *
 * @param orig - the event to base it on.
 */
public LogMessageEvent(MessageEvent orig) {
	super(orig);	
}
/**
 * Creates a message event, keeping the other information
 * the same - close to a clone, but keeps all of the objects
 * uncloned.
 *
 * Useful for reformatting messages.
 *
 * @param orig - the event to base it on.
 */
public LogMessageEvent(MessageEvent orig, com.amtrak.util.XMLSource data) {
	super(orig, data);	
}
/**
 * Creates an empty log message.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 */
public LogMessageEvent(Object source, String messageSource) {
	super(source, messageSource);
}
/**
 * Creates a log message event with data, specifying the data content.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param data javax.xml.bind.MarshallableRootElement - the data content for this event
 */
public LogMessageEvent(Object source, String messageSource, Object data) {
	super(source, messageSource, data);
}
/**
 * Creates a log message event with no data, specifying the data content.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param dataContent java.lang.String - a description of the data content - by convention,
 *            the JAXB class name corresponding to the bean that applies to this
 *            XML content.
 */
public LogMessageEvent(Object source, String messageSource, String dataContent) {
	super(source, messageSource, dataContent);
}
/**
 * Creates a log message event with no data, specifying the data content.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param dataContent java.lang.String - a description of the data content - by convention,
 *            the JAXB class name corresponding to the bean that applies to this
 *            XML content.
 * @param document - the DOM containing the message's data.
 */
public LogMessageEvent(
    Object source,
    String messageSource,
    String dataContent,
    Document document) {
    super(source, messageSource, dataContent, document);
}
/**
 * Creates a log message with data in a DOM.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param document - the DOM containing the message's data.
 */
public LogMessageEvent(Object source, String messageSource, Document document) {
	super(source, messageSource, document);
}
/**
 * Implements the clone function for LogMessageEvents
 * @return java.lang.Object
 */
public Object clone() {
	LogMessageEvent clone  = new LogMessageEvent(getSource(), getMessageSource());
	return cloneFields(clone);
}
/**
 * Returns the message type.
 * @return int - the message type.
 */
public int getMessageType() {
	return MessageEvent.LOG_MESSAGE;
}
}
