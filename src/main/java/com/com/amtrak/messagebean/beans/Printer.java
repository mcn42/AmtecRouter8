/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.messagebean.beans;

import org.apache.logging.log4j.*;
import java.io.*;
import com.amtrak.messagebean.*;
import com.amtrak.messageevent.*;
/**
 * Simple test message processor - just prints the message.
 * @author: 
 */
public class Printer extends AbstractMessagePipe {
	java.io.PrintStream fieldOut = System.out;
	String fieldPrefix = "";
	private java.lang.String fieldOutputFilename = new String();

/**
 * Printer constructor comment.
 */
public Printer() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (1/13/2003 3:54:00 PM)
 * @return org.apache.log4j.Logger
 */
protected Logger getLogger() {
	return LogManager.getLogger(this.getClass().getName());
}
/**
 * Gets the out property (java.io.PrintStream) value.
 * @return The out property value.
 * @see #setOut
 */
public java.io.PrintStream getOut() {

	return fieldOut;
}
/**
 * Gets the outputFilename property (java.lang.String) value.
 * @return The outputFilename property value.
 * @see #setOutputFilename
 */
public java.lang.String getOutputFilename() {
	return fieldOutputFilename;
}
/**
 * Gets the out property (java.io.PrintStream) value.
 * @return The out property value.
 * @see #setOut
 */
private java.io.PrintStream getOutputStream() {

	if (getOut()==null) {
		if (getOutputFilename() != null) {
			try {
				setOut(System.out);
				setOut(new PrintStream(new BufferedOutputStream(new FileOutputStream(getOutputFilename(), true)),true));
			} catch (IOException e) {
				setOut(System.out);
				getLogger().error("Unable to open / create file " + getOutputFilename(), e);
			}
		} else {
			setOut(System.out);
		}
	} 
	return getOut();
}
/**
 * Gets the prefix property (java.lang.String) value.
 * @return The prefix property value.
 * @see #setPrefix
 */
public java.lang.String getPrefix() {
	return fieldPrefix;
}
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public MessageEvent processMessage(MessageEvent message) {
	getOutputStream().println(getPrefix() + " " + message.toString());
	return fireMessageEvent(message);
}
/**
 * Sets the out property (java.io.PrintStream) value.
 * @param out The new value for the property.
 * @see #getOut
 */
public void setOut(java.io.PrintStream out) {
	fieldOut = out;
}
/**
 * Sets the outputFilename property (java.lang.String) value.
 * @param outputFilename The new value for the property.
 * @see #getOutputFilename
 */
public void setOutputFilename(java.lang.String outputFilename) {
	if ((outputFilename==null) || (outputFilename.length()==0)) {
		fieldOutputFilename = null;
		setOut(System.out);
	} else {
		fieldOutputFilename = outputFilename;
		setOut(null);
	}
}
/**
 * Sets the prefix property (java.lang.String) value.
 * @param prefix The new value for the property.
 * @see #getPrefix
 */
public void setPrefix(java.lang.String prefix) {
	fieldPrefix = prefix;
}
}
