package com.amtrak.util;

/**
 * Insert the type's description here.
 * Creation date: (3/7/2003 4:30:25 PM)
 * @author: 
 */
public class SimpleXMLSource extends XMLSource {
/**
 * SimpleXMLSource constructor comment.
 * @param xml byte[]
 */
public SimpleXMLSource(byte[] xml) {
	super(xml);
}
/**
 * SimpleXMLSource constructor comment.
 * @param doc org.w3c.dom.Document
 */
public SimpleXMLSource(org.w3c.dom.Document doc) {
	super(doc);
}
/**
 * clone method implementation
 * @return java.lang.Object
 */
public java.lang.Object clone() {

	if (getXML() == null) return null;
	
	byte[] in = getXML();
	byte[] out = new byte[in.length];
	for (int i=0; i<in.length; i++) {
		out[i] = in[i];
	}
	SimpleXMLSource newXmlSource = new SimpleXMLSource(out);
	return newXmlSource;
}
/**
 * Fills the byte array XML with the XML representation of the data.
 */
public byte[] getXML() {
	return XML;
}
/**
 * Insert the method's description here.
 * Creation date: (3/18/2003 8:09:58 AM)
 * @return java.lang.Object
 */
public java.lang.Object getXmlBean() {
	return xmlBean;
}
}
