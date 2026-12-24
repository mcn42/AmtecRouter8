/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.messagebean;

import java.io.*;
import org.apache.logging.log4j.*;
/**
 * Abstrct class for implemeinting an InputStreamFormatter.
 *
 * To implement an InputStreamFormatter, override the abstract function readStream(),
 * which reads one or more messages from the input stream.  In the readStream() method,
 * Create a MessageEvent, and call fireMessage() to send it on its way.  Use the properties
 * of this super class to set the MessageSource and Source properties of created MessageEvent.
 *
 * @author:
 *    John Hoffmann
 */
public abstract class AbstractInputStreamFormatter implements InputStreamFormatter {
	private java.io.BufferedInputStream bufferedInputStream = null;
	protected InputStream inputStream = null;
	public MessageListener messageListener = null;
	public java.lang.Object source = this;
	private java.lang.String messageSource = null;
	public class NoMoreDataException extends IOException {
		public NoMoreDataException() { super(); };
		public NoMoreDataException(String m) { super(m); };
	};
/**
 * Standard constructor
 */
public AbstractInputStreamFormatter() {}
/**
 * Fires a message event on its way.
 *
 * @param e com.amtrak.messageevent.MessageEvent
 */
protected void fireMessage(com.amtrak.messageevent.MessageEvent e) {

	if (getMessageListener() != null) 
		getMessageListener().processMessage(e);

}
/**
 * Gets the input stream property for this class.
 *
 * Note:  this may not be the same input stream as was set in the
 * setInputStream() method - this returns a BufferedInputStream derived
 * from the input stream passed in.
 *
 * @return java.io.BufferedInputStream: a (buffered) input stream to write
 *         messages on.
 */
public BufferedInputStream getInputStream() {
	return bufferedInputStream;
}
/**
 * Insert the method's description here.
 * Creation date: (1/14/2003 1:06:10 PM)
 * @return org.apache.log4j.Logger
 */
protected Logger getLogger() {
	return LogManager.getLogger(this.getClass().getName());
}
/**
 * Gets the message listener property
 *
 * @return com.amtrak.messagebean.MessageListener
 */
public MessageListener getMessageListener() {
	return messageListener;
}
/**
 * MessageSource property for the class.
 *
 * The MessageSource is used to set the MessageSource property of any
 * messages created by thie class.
 *
 * @return java.lang.String: the message source.
 */
public java.lang.String getMessageSource() {
	return messageSource;
}
/**
 * Returns the Source property for this class.
 *
 * The Source property is used to set the Source property of all
 * message events created by this class.
 *
 * @return java.lang.Object
 */
public Object getSource() {
	return source;
}
/**
 * This will read exactly enough bytes to file the buffer.
 *
 * EOF handling is dependent on where the EOF occurs and the allowEOF flag.
 * If the EOF occurs before any data is read, and allowEOF is true, the
 * method returns false.  If the EOF occurs after data has been read, or
 * allowEOF is false, an IOException is thrown.
 *
 * The intent is to guarentee that the correct amount is read, or none.
 *
 * @param buffer byte[] - the buffer to hold the data
 * @param allowEOF boolean - if true, the routine can return false (EOF's are allowed)
 * @exception java.io.IOException Thrown by the underlying stream read or if an unexpected
 *                                 EOF occurs.
 */
protected void readExactly(byte[] buffer) throws java.io.IOException {

	int totalRead = 0;
	while (totalRead < buffer.length) {
		int lengthRead = getInputStream().read(buffer, totalRead, buffer.length-totalRead);
		if (lengthRead < 0) {
			// we got an EOF
			IOException nmde = new NoMoreDataException("No more data");
			throw (nmde);
		} else {
			totalRead += lengthRead;
		}
	}
	
}
/**
 * Sets the input stream property - the stream from which
 * messages will be read.
 *
 * @param is java.io.InputStream
 */
public void setInputStream(InputStream is) {
	inputStream = is;
	if (is instanceof BufferedInputStream) {
		bufferedInputStream = (BufferedInputStream)is;
	} else {
		bufferedInputStream = new BufferedInputStream(is);
	}
}
/**
 * Sets the MessageListener property - the message processor
 * that will get the formatted messages.
 */
public void setMessageListener(MessageListener l) {
	messageListener = l;
}
/**
 * MessageSource property for the class.
 *
 * The MessageSource is used to set the MessageSource property of any
 * messages created by thie class.
 *
 * @param newMessageSource java.lang.String - the message source.
 */
public void setMessageSource(java.lang.String newMessageSource) {
	messageSource = newMessageSource;
}
/**
 * Sets the source property.
 *
 * The Source property is used to set the Source property of all
 * message events created by this class.
 *
 * @param source java.lang.Object
 */
public void setSource(Object theSource) {
	source = theSource;
}
}
