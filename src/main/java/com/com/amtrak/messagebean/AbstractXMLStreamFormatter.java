package com.amtrak.messagebean;

import java.io.*;
import com.amtrak.util.*;
/**
 * Formats io for an xml stream.
 * Creation date: (2/12/2003 3:38:18 PM)
 * @author: Trilobyte Consulting Partners, LLC
 */
public abstract class AbstractXMLStreamFormatter extends AbstractIOStreamFormatter {
	private transient TCPXMLReader xmlStream = null;
	private java.lang.String fieldEnclosingTags = new String();
	private java.lang.String[] fieldEnclosingTagArray = null;
/**
 * AbstractXMLStreamFormatter constructor comment.
 */
public AbstractXMLStreamFormatter() {
	super();
}
/**
 * Gets the enclosingTagArray property (java.lang.String[]) value.
 * @return The enclosingTagArray property value.
 * @see #setEnclosingTagArray
 */
public java.lang.String[] getEnclosingTagArray() {
	return fieldEnclosingTagArray;
}
/**
 * Gets the enclosingTags property (java.lang.String) value.
 * @return The enclosingTags property value.
 * @see #setEnclosingTags
 */
public java.lang.String getEnclosingTags() {
	return fieldEnclosingTags;
}
/**
 * Insert the method's description here.
 * Creation date: (2/13/2003 4:01:47 PM)
 * @return java.io.ByteArrayInputStream
 * @exception java.io.IOException The exception description.
 */
public ByteArrayInputStream getNextXmlStream() throws java.io.IOException {

	// read until we get something or nothing.
	while (true) {
		try {
			ByteArrayInputStream is = getXmlStream().getNextXmlStream();
			return is;
		} catch (IOException ioe) {
			getLogger().error("getNextXmlStream():  IOException caught - " +
				              ioe.getMessage());
			throw ioe;
		} catch (TCPXMLReader.BadDocumentException bde) {
		}
		
		/* catch (Exception e) {
			getLogger().error("getMextXmlStream():  Unexpected " +
				e.getClass().getName() + " caught.");
			getLogger().error("getNextXmlStream():  " + e.getMessage(), e);
			System.exit(1);
		} */
	}
		
}
/**
 * Gets the xmlStream property (com.amtrak.util.TCPXMLInputStream) value.
 * @return The xmlStream property value.
 * @see #setXmlStream
 */
private TCPXMLReader getXmlStream() throws java.io.IOException {
	if (xmlStream == null) {
		// sanity check - do we have an input stream?
		if (getInputStream()==null) {
			throw new java.io.IOException("No input stream to read from");
		}
		xmlStream = new TCPXMLReader();
		xmlStream.setInputStream(getInputStream());
		if (getEnclosingTagArray() != null) {
		    xmlStream.setEnclosingTagArray(getEnclosingTagArray());
		} else {
		    xmlStream.setEnclosingTags(getEnclosingTags());
		}
	}
	return xmlStream;
}
/**
 * Sets the enclosingTagArray property (java.lang.String[]) value.
 * @param enclosingTagArray The new value for the property.
 * @see #getEnclosingTagArray
 */
public void setEnclosingTagArray(java.lang.String[] enclosingTagArray) {
	fieldEnclosingTagArray = enclosingTagArray;
}
/**
 * Sets the enclosingTags property (java.lang.String) value.
 * @param enclosingTags The new value for the property.
 * @see #getEnclosingTags
 */
public void setEnclosingTags(java.lang.String enclosingTags) {
	fieldEnclosingTags = enclosingTags;
}
/**
 * Override of the AbstractInputStream.setInputStream() method.
 *
 * Makes sure the XML Stream property is nulled, so that it will be
 * recreated the next time it is need with the new input stream.
 *
 * @param inputStream java.io.InputStream
 */
public void setInputStream(InputStream inputStream) {
	super.setInputStream(inputStream);

	if (inputStream!=null) {
		xmlStream = null;
	}
	return;
}
}
