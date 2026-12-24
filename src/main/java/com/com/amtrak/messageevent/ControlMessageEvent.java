package com.amtrak.messageevent;

import org.w3c.dom.*;
/**
 * Control messages
 *
 * Control messages are used to control tasks.
 *
 * @author: John Hoffmann
 */
public class ControlMessageEvent extends MessageEvent {
	private boolean consumed = false;
/**
 * Creates a control message event, keeping the other information
 * the same - close to a clone, but keeps all of the objects
 * uncloned.
 *
 * Useful for reformatting messages.
 *
 * @param orig  - the original message event
 */
public ControlMessageEvent(MessageEvent event) {

	super(event);
	if (event instanceof ControlMessageEvent) {
		setConsumed( ((ControlMessageEvent) event).isConsumed());
	}	
}
/**
 * Creates a control message event, keeping the other information
 * the same - close to a clone, but keeps all of the objects
 * uncloned.
 *
 * Useful for reformatting messages.
 *
 * @param orig  - the original message event.
 * @param data  - the new data.
 */
public ControlMessageEvent(MessageEvent orig, com.amtrak.util.XMLSource data) {

	super(orig, data);
	if (orig instanceof ControlMessageEvent) {
		setConsumed( ((ControlMessageEvent) orig).isConsumed());
	}	
}
/**
 * Creates an empty control message.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 */
public ControlMessageEvent(Object source, String messageSource) {
	super(source, messageSource);
}
/**
 * Creates a control message event with data, specifying the data content.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param data javax.xml.bind.MarshallableRootElement - the data content for this event
 */
public ControlMessageEvent(Object source, String messageSource, Object data) {
	super(source, messageSource, data);
}
/**
 * Creates a control message event with no data, specifying the data content.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param dataContent java.lang.String - a description of the data content - by convention,
 *            the JAXB class name corresponding to the bean that applies to this
 *            XML content.
 */
public ControlMessageEvent(Object source, String messageSource, String dataContent) {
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
public ControlMessageEvent(Object source, String messageSource, String dataContent, Document document) {
	super(source, messageSource, dataContent, document);
}
/**
 * Creates a control message with data in a DOM.
 *
 * @param source java.lang.Object - the source object.
 * @param messageSource java.lang.String - the application name generating the event
 * @param document - the DOM containing the control message's data.
 */
public ControlMessageEvent(Object source, String messageSource, Document document) {
	super(source, messageSource, document);
}
/**
 * Clones a ControlMessageEvent
 * @return java.lang.Object
 */
public Object clone() {
	ControlMessageEvent clone = new ControlMessageEvent(getSource(), getMessageSource());
	return cloneFields(clone);
}
/**
 * Compares two ControlMessageEvents
 * @return boolean
 * @param o java.lang.Object
 */
public boolean equals(Object o) {
	return super.equals(o);

}
/**
 * Returns the message type.
 * @return int - the message type (CONTROL_MESSAGE)
 */
public int getMessageType() {
	return CONTROL_MESSAGE;
}
/**
 * Insert the method's description here.
 * Creation date: (11/29/2001 12:11:23 PM)
 * @return boolean
 */
public boolean isConsumed() {
	return consumed;
}
/**
 * Insert the method's description here.
 * Creation date: (11/29/2001 12:11:23 PM)
 * @param newConsumed boolean
 */
public void setConsumed(boolean newConsumed) {
	consumed = newConsumed;
}
}
