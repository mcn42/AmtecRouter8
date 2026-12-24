package com.amtrak.messagebean;

import java.io.*;
/**
 * Abstract base class for developing IOStreamFormatters - which send and receive
 * data over a duplex channel.
 *
 * To extend, implement the abstract methods writeStream() (for sending messages
 * down the pike) and readStream() (for reading messages from the the input stream).
 *
 * readStream() reads one or more messages from the input stream.  In the readStream() method,
 * create a MessageEvent, and call fireMessage() to send it on its way.  Use the properties
 * of this super class to set the MessageSource and Source properties of created MessageEvent.
 * The stream to read from is a property of this base class and can be accessed by calling
 * getInputStream().
 *
 * writeStream() writes a message to a stream.  The stream to write to can be accessed by calling
 * getOutputStream().
 *
 * @author:  John Hoffmann
 */
public abstract class AbstractIOStreamFormatter extends AbstractInputStreamFormatter implements IOStreamFormatter {
	private java.io.BufferedOutputStream bufferedOutputStream = null;
/**
 * AbstractIOStreamFormatter constructor comment.
 */
public AbstractIOStreamFormatter() {
	super();
}
/**
 * Gets the output stream.
 *
 * @return java.io.BufferedOutputStream
 */
public BufferedOutputStream getOutputStream() {
	return bufferedOutputStream;
}
/**
 * Sets the OutputStream property (where messages will be written), converting
 * it to a BufferedOutputStream if needed.
 *
 * @param os java.io.OutputStream
 */
public void setOutputStream(OutputStream os) {

	if (os instanceof BufferedOutputStream) {
		bufferedOutputStream = (BufferedOutputStream) os;
	} else {
		bufferedOutputStream = new BufferedOutputStream(os);
	}	
}
}
