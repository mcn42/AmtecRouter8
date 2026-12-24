/***
 * 01/11/2022 BB  UN-2495 update to log4j2
 **/
package com.amtrak.util;

import org.w3c.dom.*;
import java.io.*;
import org.apache.logging.log4j.*;
/**
 * A wrapper providing three view of the same XML document - a Document view,
 * a string (byte[]) view, and a JAXB marshallable object view.  This
 * allows an XML source to be used seemlessly in three ways - as a document,
 * as straight text, and as a class with getters and setters.
 *
 * Note: If you want to use the getXMLBean, the name of the bean must be known,
 * either because it was passed in the constructor, or a MarshallableRootElement 
 * was passed in the construcotr, or by using a getter that passes the bean name.
 *
 * @author:
 *   John Hoffmann
 */
public abstract class XMLSource implements java.io.Serializable, Cloneable {
    private transient org.w3c.dom.Document document = null;
    protected byte[] XML = null;
	protected java.lang.Object xmlBean = null;
	private transient String xmlString = null;
/**
 * XMLSource constructor (using XML directly)
 */
public XMLSource() {
	super();
}
/**
 * XMLSource constructor (using XML directly)
 */
public XMLSource(byte[] xml) {
	super();
	XML = xml;
}
/**
 * XMLSource constructor (using XML directly)
 */
public XMLSource(Object xmlBean) {
	super();
	this.xmlBean = xmlBean;
}
/**
 * XMLSource constructor (using XML directly)
 */
public XMLSource(Document doc) {
	super();
	document = doc;
}
/**
 * clone method implementation
 * @return java.lang.Object
 */
public abstract Object clone();

/**
 * Returns the associated document model.  If readOnly is true, the
 * caller is guarenteeing that it will not modify the contents of the document
 *
 * @param readOnly - if true, the caller will not modify the contents of the document.
 * @return org.w3c.dom.Document
 */
public org.w3c.dom.Document getDocument() {

	if (document==null) {
		
		getXML();
	
		if ((XML!=null)&& (XML.length>0)) {
			document = com.amtrak.util.XMLUtility.XMLtoDocument(XML);
		}	
	}

	return document;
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
 * Fills the byte array XML with the XML representation of the data.
 */
public  abstract byte[] getXML();
/**
 * Insert the method's description here.
 * Creation date: (3/11/2003 3:09:21 PM)
 * @return java.lang.Object
 */
public abstract java.lang.Object getXmlBean(); 
/**
 * Fills the byte array XML with the XML representation of the data.
 */
public String getXMLString() {
	if (xmlString == null) {
		if (getXML() != null) {
			xmlString = new String(getXML());
		}
	}
		
	return xmlString;
}
/**
 * Insert the method's description here.
 * Creation date: (3/6/2002 12:34:03 PM)
 * @return boolean
 */
public boolean hasDOM() {
	return (document!=null);
}
/**
 * Insert the method's description here.
 * Creation date: (3/6/2002 12:33:06 PM)
 * @return boolean
 */
public boolean hasXML() {
	return XML!=null;
}
/**
 * Insert the method's description here.
 * Creation date: (3/6/2002 12:33:26 PM)
 * @return boolean
 */
public boolean hasXmlBean() {
	return (xmlBean!=null);
}
/**
 * Method for deserializing the EventObject and its subtypes.
 * @param in java.io.ObjectInputStream
 * @exception java.io.IOException The exception description.
 * @exception java.lang.ClassNotFoundException The exception description.
 */
private void readObject(ObjectInputStream in) throws java.io.IOException, java.lang.ClassNotFoundException {

	in.defaultReadObject();
	XML = (byte[]) in.readObject();
		
}
/**
 * Insert the method's description here.
 * Creation date: (3/13/2003 9:49:08 AM)
 */
protected void reset() {
	setXmlBean(null);
	setXML(null);
	setDocument(null);
}
/**
 * Insert the method's description here.
 * Creation date: (3/13/2003 9:50:57 AM)
 * @param document org.w3c.dom.Document
 */
private void setDocument(Document document) {
	xmlString = null;
	this.document = document;
}
/**
 * Insert the method's description here.
 * Creation date: (3/11/2003 2:39:21 PM)
 * @param xml byte[]
 */
public void setXML(byte[] xml) {
	xmlString = null;
	this.XML = xml;
}
/**
 * Insert the method's description here.
 * Creation date: (3/11/2003 3:09:21 PM)
 * @param newXmlBean java.lang.Object
 */
public void setXmlBean(java.lang.Object newXmlBean) {
	xmlString = null;
	xmlBean = newXmlBean;
}
/**
 * Pverride of the standard toString() method.  Returns the
 * JAXB class name (if provided) plus the XML data.
 * @return java.lang.String
 */
public String toString() {
	byte[] bytes = getXML();
	if (bytes != null) {
		return this.getClass().getName() + ": " + new String(bytes);
	}
	else {
		return "null";
	}
}
/**
 * Method for writing serialized data out to the stream.
 *
 * @param out java.io.ObjectOutputStream
 * @exception java.io.IOException The exception description.
 */
private void writeObject(ObjectOutputStream out) throws java.io.IOException {
	
	// write out the standard fields
	//  note:  defaultWriteObject can only be called from writeObject, which is
	//         called from one of the out methods - which is how defaultWriteObject()
	//         "knows" which object to write.
	out.defaultWriteObject();

	// now write the Data.
	//  if we don't have a serialized version, create it.
	byte[] xml = getXML();

	out.writeObject(xml);
}
}
