package com.amtrak.messagebean;

import java.io.*;
/**
 * Base abstract class for creating OutputStreamFormatters - which write messages
 * on an output stream.
 *
 * To override, implement the abstract method writeStream(), which formats and writes
 * one message on the stream.  The stream to write on is a property of the base class,
 * an can be accessed via the getOutputStream() call.
 *
 * @author: John Hoffmann
 */
public abstract class AbstractOutputStreamFormatter implements OutputStreamFormatter {
	private java.io.BufferedOutputStream bufferedOutputStream = null;
/**
 * AbstractOutputStreamFormatter constructor comment.
 */
public AbstractOutputStreamFormatter() {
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
