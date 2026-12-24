package com.amtrak.messagebean.beans;

import com.amtrak.messagebean.*;
import java.io.*;
/**
 * Insert the type's description here.
 * Creation date: (3/28/2003 3:38:20 PM)
 * @author: 
 */
public class MessageFileReader extends AbstractMessageSource implements MessageListener {
	private com.amtrak.messagebean.InputStreamFormatter inputStreamFormatter = null;
	private java.io.InputStream inputStream = null;
/**
 * FileReader constructor comment.
 */
public MessageFileReader() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (3/28/2003 4:05:35 PM)
 * @return java.io.InputStream
 */
public java.io.InputStream getInputStream() {
	return inputStream;
}
/**
 * Insert the method's description here.
 * Creation date: (3/28/2003 3:39:42 PM)
 * @return com.amtrak.messagebean.InputStreamFormatter
 */
public com.amtrak.messagebean.InputStreamFormatter getInputStreamFormatter() {
	return inputStreamFormatter;
}
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public com.amtrak.messageevent.MessageEvent processMessage(com.amtrak.messageevent.MessageEvent message) {
	fireMessageEvent(message);
	return message;
}
/**
 * Insert the method's description here.
 * Creation date: (3/31/2003 10:57:19 AM)
 * @exception java.lang.NullPointerException The exception description.
 */
public void readStream() throws java.lang.NullPointerException, java.io.IOException {
	
	if (getInputStreamFormatter()==null) {
		throw new NullPointerException("InputStreamFormatter property not set");
	}
	if (getInputStream() == null) {
		throw new NullPointerException("No file specified");
	}

	// setup the parameters
	getInputStreamFormatter().setMessageListener(this);
	getInputStreamFormatter().setSource(this);
	getInputStreamFormatter().setMessageSource(getMessageSource());
	getInputStreamFormatter().setInputStream(getInputStream());

	// read it (possibly multiple times
	while (getInputStreamFormatter().readStream()) {};

	getInputStream().close();
		
}
/**
 * Sets the file.
 * @param inputFile java.io.File
 */
public void setFile(File inputFile) throws IOException {

	setInputStream(new BufferedInputStream(new FileInputStream(inputFile)));	
	
}
/**
 * Insert the method's description here.
 * Creation date: (3/28/2003 4:05:35 PM)
 * @param newInputStream java.io.InputStream
 */
public void setInputStream(java.io.InputStream newInputStream) {
	inputStream = newInputStream;
}
/**
 * Insert the method's description here.
 * Creation date: (3/28/2003 3:39:42 PM)
 * @param newInputStreamFormatter com.amtrak.messagebean.InputStreamFormatter
 */
public void setInputStreamFormatter(com.amtrak.messagebean.InputStreamFormatter newInputStreamFormatter) {

	// remove me as a listener from the old one.
	if (inputStreamFormatter != null) {
		inputStreamFormatter.setMessageListener(null);
	}
	inputStreamFormatter = newInputStreamFormatter;

}
}
