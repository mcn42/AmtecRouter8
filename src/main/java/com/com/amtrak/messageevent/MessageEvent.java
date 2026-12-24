/**
 *
 * 06/21/2017 BB  SPR-U565 Changes to support new Arrow EBS router
 */
package com.amtrak.messageevent;

import com.amtrak.util.*;
import java.util.*;
import java.io.*;
import org.w3c.dom.*;
/**
 * MessageEvent - the base class for all messages passed within the router.
 *
 * MessageEvent provides information about the origin of the message (messageSource), the type
 * of the message, the data content (dataContent), and a unique id.
 *
 * @author: John Hoffmann
 */
public abstract class MessageEvent extends EventObject implements Serializable, Cloneable {
    public final static int DATA_MESSAGE = 1;
    public final static int REQUEST_MESSAGE = 2;
    public final static int REPLY_MESSAGE = 3;
    public final static int CONTROL_MESSAGE = 4;
    public final static int LOG_MESSAGE = 5;
    private java.lang.String messageSource = null;
    private java.util.Calendar messageId = null;
    public java.lang.String contentName = DATA_CONTENT_NOT_SPECIFIED;
    public final static transient java.lang.String DATA_CONTENT_NOT_SPECIFIED =
        "UnspecifiedDataContent";
    private static java.util.Calendar lastMessageId = Calendar.getInstance();
    private com.amtrak.util.XMLSource xmlSource = null;
    private Object objectSrc;
/**
 * Creates a message event, keeping the other information
 * the same - close to a clone, but keeps all of the objects
 * uncloned.
 *
 * Useful for reformatting messages.
 *
 * @param orig  - the original message event
 */
public MessageEvent(MessageEvent orig) {
    super(orig.getSource());
    setContentName(orig.getContentName());
    setMessageId(orig.getMessageId());
    setMessageSource(orig.getMessageSource());
    setXmlSource(orig.getXmlSource());
}
/**
 * Creates a message event, keeping the other information
 * the same - close to a clone, but keeps all of the objects
 * uncloned.
 *
 * Useful for reformatting messages.
 *
 * @param orig - the event to base it on.
 * @param data - the new data for the event.
 */
public MessageEvent(MessageEvent orig, XMLSource data) {
    super(orig.getSource());
    setContentName(orig.getContentName());
    setMessageId(orig.getMessageId());
    setMessageSource(orig.getMessageSource());
    setXmlSource(data);
}
/**
 * MessageEvent constructor
 *
 * Constructs a message event with an unspecified data content.
 *
 * @param source java.lang.Object - the object generating the event.
 * @param messageSource - the name of the application generating the
 *                         event.
 */
public MessageEvent(Object source, String messageSource) {
    super(source);
    setMessageSource(messageSource);
    setMessageId(getUniqueId());
}
/**
* MessageEvent constructor
 *
 * Constructs a message event with a marshallable object
 *
 * @param source java.lang.Object - the object generating the event.
 * @param messageSource - the name of the application generating the
 *                         event.
 * @param data - the data.
 */
public MessageEvent(Object source, String messageSource, Object data) {
    super(source);
    setMessageSource(messageSource);
    setMessageId(getUniqueId());
    if (data instanceof XMLSource) {
        setXmlSource((XMLSource)data);
    } else {
        setContentName(data.getClass().getName());
        setContents(data);
    }
}
/**
* MessageEvent constructor
 *
 * Constructs a message event with a marshallable object
 *
 * @param source java.lang.Object - the object generating the event.
 * @param messageSource - the name of the application generating the
 *                         event.
 * @param contentName . the name of the content (by convention, the MarshallableRootElement
 *                      class name corresponding to the XML data access class generated
 *                      by JAXB
 */
public MessageEvent(Object source, String messageSource, String contentName) {
    super(source);
    setMessageSource(messageSource);
    setMessageId(getUniqueId());
    setContentName(contentName);
}
/**
* MessageEvent constructor
 *
 * Constructs a message event with an specified data content.
 *
 * @param source java.lang.Object - the object generating the event.
 * @param messageSource - the name of the application generating the
 *                         event.
 * @param contentName . the name of the content (by convention, the MarshallableRootElement
 *                      class name corresponding to the XML data access class generated
 *                      by JAXB

 * @param document - the document
 */
public MessageEvent(Object source, String messageSource, String contentName, Document document) {
    super(source);
    setMessageSource(messageSource);
    setMessageId(getUniqueId());
    setContentName(contentName);
    setDocument(document);
}
/**
 * MessageEvent constructor
 *
 * Constructs a message event with an unspecified data content.
 *
 * @param source java.lang.Object - the object generating the event.
 * @param messageSource - the name of the application generating the
 *                         event.
 * @param document - the document.
 */
public MessageEvent(Object source, String messageSource, Document document) {
    super(source);
    setMessageSource(messageSource);
    setMessageId(getUniqueId());
    setDocument(document);
}
/**
 * Insert the method's description here.
 * Creation date: (11/27/2001 11:37:42 AM)
 * @return java.lang.Object
 */
public abstract Object clone();
/**
 * Clones the fields.
 * Note:  this clone method does <em>NOT<em> clone the data in the message - the
 * reference is copied directly.
 *
 * @return java.lang.Object - a copy of the instance.
 */
protected Object cloneFields(MessageEvent clone) {

    clone.setContentName(this.getContentName());
    clone.setMessageId((Calendar)this.getMessageId().clone());
    clone.setMessageSource(this.getMessageSource());
    clone.setXmlSource(this.getXmlSource());
    clone.setObjectSource(this.getObjectSource());

        
    return clone;
}
/**
 * Compares this to another object.
 * @return boolean - true, this equals o.
 * @param o java.lang.Object - the object to compare this to.
 */
public boolean equals(Object o) {

    // identity check
    if (o==this) {
        return true;
    }

    // class check
    if (!getClass().isInstance(o)) {
        return false;
    }

    // check to verify header info
    MessageEvent e = (MessageEvent) o;
    if (e.getContentName().equals(getContentName()) &&
        e.getMessageId().equals(getMessageId()) &&
        e.getMessageSource().equals(getMessageSource()) &&
        (e.getMessageType()==getMessageType()) ) {

        byte[] myXML = getXML();
        byte[] hisXML = e.getXML();

        // check for the null cases ...
        if ((myXML==null) && (hisXML==null)) {
            // both null, they match.
            return true;
        } else if ((myXML==null) || (hisXML==null)) {
            // one or the other null, they don't match.
            return false;
        }

        return new String(myXML).equals(new String(hisXML));
    }

    return false;
}
/**
 * Returns a string description of the data content.
 * @return java.lang.String
 */
public java.lang.String getContentName() {
    return contentName;
}
/**
 * Returns an object based upon the marshallable class generated for this message.
 * @return javax.xml.bind.MarshallableObject - the object.
 */
public Object getContents() throws NoMarshallableAvailable {

    if (getXmlSource()!=null) {
        if (getXmlSource().getXmlBean() != null) {
            return getXmlSource().getXmlBean();
        }
    }
    throw new NoMarshallableAvailable("No content for message has been specified");
}
/**
 * Gets the document for readonly.  Convenience function equivalent to
 * getDocument(true)
 *
 * @return org.w3c.dom.Document
 */
public Document getDocument() {
    if (getXmlSource()!=null) {
        return getXmlSource().getDocument();
    } else {
        return null;
    }
}
/**
 * Gets the message id.
 * @return java.util.Calendar
 */
public java.util.Calendar getMessageId() {
    return messageId;
}
/**
 * Gets the source (the originaor) of the message.
 * @return java.lang.String
 */
public java.lang.String getMessageSource() {
    return messageSource;
}
/**
 * Returns the message type.
 * @return int - the message type.
 */
public abstract int getMessageType();
/**
 * Forces a unique timestamp for all messages.
 * 
 * @return java.util.Calendar - a unique timestamp
 */
protected static Calendar getUniqueId() {
    Calendar now = Calendar.getInstance();
    while (!now.after(lastMessageId)) {
        now.add(Calendar.MILLISECOND, 1);
    }
    lastMessageId = now;
    return lastMessageId;
}
/**
 * Fills the byte array XML with the XML representation of the data.
 */
public byte[] getXML() {

    if (getXmlSource()==null) {
        return null;
    } else {
        return getXmlSource().getXML();
    }
}
/**
 * Insert the method's description here.
 * Creation date: (3/14/2002 11:24:01 AM)
 * @return com.amtrak.util.XMLSource
 */
public com.amtrak.util.XMLSource getXmlSource() {
    return xmlSource;
}
/**
 * Insert the method's description here.
 * Creation date: (3/14/2002 11:24:01 AM)
 * @return com.amtrak.util.XMLSource
 */
public Object getObjectSource() {
    return objectSrc;
}
/**
 * Insert the method's description here.
 * Creation date: (3/6/2002 12:33:26 PM)
 * @return boolean
 */
public boolean hasContent() {
    return ((getXmlSource()!=null) && getXmlSource().hasXmlBean());
}
/**
 * Insert the method's description here.
 * Creation date: (3/6/2002 12:34:03 PM)
 * @return boolean
 */
public boolean hasDOM() {
    return ((getXmlSource()!=null) && getXmlSource().hasDOM());
}
/**
 * Insert the method's description here.
 * Creation date: (3/6/2002 12:33:06 PM)
 * @return boolean
 */
public boolean hasXML() {
    return ((getXmlSource()!=null) && getXmlSource().hasXML());
}
/**
 * Sets the name of the data content.
 *
 * By convention, this is the name of the class created by the JAXB XML binding compiler
 * that can be used to access the XML data content.
 *
 * @param newDataContent java.lang.String
 */
public void setContentName(java.lang.String newDataContent) {
    contentName = newDataContent;
}
/**
 * Sets the data contents of the message - which is a class created by JAXB binding
 * compiler to allow easy access to XML data.
 *
 * @param newContents javax.xml.bind.MarshallableObject
 */
public void setContents(Object newContents) {
    setXmlSource(new JAXBXMLSource(newContents));
}
/**
 * Set the document and clear the serialized info.
 * @param newDom org.w3c.dom.Document
 */
public void setDocument(org.w3c.dom.Document newDom) {

    setXmlSource(new SimpleXMLSource(newDom));
}
/**
 * Sets a timestamp to uniquely identify this message
 * @param newMessageId java.util.Calendar
 */
public void setMessageId(java.util.Calendar newMessageId) {
    messageId = newMessageId;
}
/**
 * Sets the originator of the document.
 * @param newMessageSource java.lang.String
 */
public void setMessageSource(java.lang.String newMessageSource) {
    messageSource = newMessageSource;
}
/**
 * Sets the source of the message.  Should be rarely used - in general,
 * message events are created with the source specified.  This allows
 * the source to be overriden if it really needs to be changed.
 * @param newSource - the new source to be used.
 */
public void setSource(Object newSource) {
    source = newSource;
}
/**
 * Sets the data as an XML byte array.
 * @param xml byte[]
 */
public void setXML(byte[] xml) {
    setXmlSource(new SimpleXMLSource(xml));
    
}
/**
 * Insert the method's description here.
 * Creation date: (3/14/2002 11:24:01 AM)
 * @param newObjectSource Object - object to be used
 */
public void setObjectSource(Object newObjectSource) {
    objectSrc = newObjectSource;
}
/**
 * Insert the method's description here.
 * Creation date: (3/14/2002 11:24:01 AM)
 * @param newXmlSource com.amtrak.util.XMLSource
 */
public void setXmlSource(com.amtrak.util.XMLSource newXmlSource) {
    xmlSource = newXmlSource;
}
/**
 * Returns a String that represents the value of this object.
 * @return a string representation of the receiver
 */
public String toString() {

    StringBuffer b = new StringBuffer();
    b.append("MessageType=");
    switch (getMessageType()) {
        case CONTROL_MESSAGE:
            b.append("CONTROL");
            break;
        case DATA_MESSAGE:
            b.append("DATA");
            break;
        case LOG_MESSAGE:
            b.append("LOG");
            break;
        case REPLY_MESSAGE:
            b.append("REPLY");
            break;
        case REQUEST_MESSAGE:
            b.append("REQUEST");
            break;
        default:
            b.append("<unknown>");
            break;
    }

    b.append(", Source=");
    b.append(getSource()!=null ? getSource() : "null");

    b.append(", MessageId=");
    if (getMessageId()!=null) {
        b.append(com.amtrak.util.StringUtil.toStringTimestamp(getMessageId()));
    } else {
        b.append("null");
    }

    b.append(", ContentName=");
    b.append(getContentName()!=null ? getContentName() : null);

    if ((getXML() != null)  && (getXML().length>0)) {
        b.append(", XML:\n");
        b.append(new String(getXML()) );
    } else {
        b.append(", No content");
    }

    return b.toString();    
}
}
