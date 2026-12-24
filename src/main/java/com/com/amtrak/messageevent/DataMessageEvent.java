package com.amtrak.messageevent;

import org.w3c.dom.*;
/**
 * Data message.
 *
 * @author: John Hoffmann
 */
public class DataMessageEvent extends MessageEvent {
/**
 * Creates a message event, keeping the other information
 * the same - close to a clone, but keeps all of the objects
 * uncloned.
 *
 * Useful for reformatting messages.
 *
 * @param orig - the event to base it on.
 */
public DataMessageEvent(MessageEvent orig) {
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
 * @param data - the new data for the event.
 */
public DataMessageEvent(MessageEvent orig, com.amtrak.util.XMLSource data) {
	super(orig, data);
	
}
/**
 * DataMessageEvent constructor.
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 */
public DataMessageEvent(Object source, String messageSource) {
	super(source, messageSource);
}
/**
 * Creates a data message event with data, specifying the data content.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param data javax.xml.bind.MarshallableRootElement - the data content for this event
 */
public DataMessageEvent(Object source, String messageSource, Object data) {
	super(source, messageSource, data);
}
/**
 * Creates a data message event with no data, specifying the data content.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param dataContent java.lang.String - a description of the data content - by convention,
 *            the JAXB class name corresponding to the bean that applies to this
 *            XML content.
 */
public DataMessageEvent(Object source, String messageSource, String dataContent) {
	super(source, messageSource, dataContent);
}
/**
 * Creates a data message event with no data, specifying the data content.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param dataContent java.lang.String - a description of the data content - by convention,
 *            the JAXB class name corresponding to the bean that applies to this
 *            XML content.
 * @param document - the DOM containing the message's data.
 */
public DataMessageEvent(Object source, String messageSource, String dataContent, Document document) {
	super(source, messageSource, dataContent, document);
}
/**
 * DataMessageEvent constructor - with a DOM containing the data.
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param document - the DOM containing the message's data.
 */
public DataMessageEvent(Object source, String messageSource, Document document) {
	super(source, messageSource, document);
}
/**
 * Implements the clone function.
 * @return java.lang.Object
 */
public Object clone() {
	DataMessageEvent clone  = new DataMessageEvent(getSource(), getMessageSource());
	return cloneFields(clone);
}
/**
 * Returns the type of the message.
 * @return int - the type of the message (DATA_MESSAGE)
 */
public int getMessageType() {
	return DATA_MESSAGE;
}
}
