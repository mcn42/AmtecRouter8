package com.amtrak.messagebean;

/**
 * InputStreamFormatter provides support for reading messages from
 * an InputStream and formatting them into message events.
 *
 * @author: John Hoffmann
 */
public interface InputStreamFormatter {
/**
 * Reads data from the InputStream property, formats it into a
 * MessageEvent, and sends it on its way via the MessageListener
 * property
 *
 * @return boolean - true, the stream is still open and more
 *                   data is possible.
 *                   false, the stream closed normally (such as
 *					 reaching EOF on a file).
 * @exception java.io.IOException - thrown in the case of an error on the
 *                   stream.
 */
boolean readStream() throws java.io.IOException;
/**
 * Sets the input stream property - the stream from which
 * messages will be read.
 *
 * @param is java.io.InputStream
 */
void setInputStream(java.io.InputStream is);
/**
 * Sets the MessageListener property - the message processor
 * that will get the formatted messages.
 */
void setMessageListener(MessageListener l);
/**
 * Sets the MessageSource property for the class.
 *
 * The MessageSource is used to set the MessageSource property of any
 * messages created by thie class.
 * @param theMessageSource java.lang.String - the message source
 */
void setMessageSource(String theMessageSource);
/**
 * Sets the Source property for the class.
 *
 * The Source property (an Object) is used while creating a
 * MessageEvent, which itself is derived from an Event.
 *
 * @param source java.lang.Object
 */
void setSource(Object source);
}
