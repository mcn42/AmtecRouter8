/**
 *
 * 06/21/2017 BB  SPR-U565 Changes to support new Arrow EBS router
 */
package com.amtrak.util;

import java.util.*;
import java.io.*;
import org.apache.logging.log4j.*;
/**
 * Read an input stream looking for XML documents
 * identified by the enclosingTags property.  This
 * class was designed for use with the JAXB unmarshall
 * method to overcome the problem of the JAXB parser
 * not recognizing the end of document.
 *
 * The enclosingTags property is a comma delimited string
 * containing a list of XML tags that can start a document.
 *
 * Recursion is tolerated.
 *
 * Assumes documents are JAXB formatted with line feeds,
 * otherwise nested start tags won't work.
 *
 * Data between the end of a closing tag and the beginning
 * of the next starting tag is ignored.  In other words,
 * document types not listed in the enclosingTags property
 * are not processed, and extraneous headers and blank spaces
 * are skipped.
 *
 * The read method returns bytes from the next specified
 * document that is read.
 *
 * Usage:
 * 1) Set the enclosing tags property.
 * 2) Set the inputStream property.
 * 3) Call the read method for each character
 *    in the document.  The method returns
 *    -1 at the end of the document.
 *
 * Copyright 2003 Trilobyte Consulting Partners, LLC
 *
 * Creation date: (2/6/2003 11:41:11 AM)
 * @author: Trilobyte Consulting Partners, LLC
 */
public class TCPXMLReader {
    private java.lang.String fieldEnclosingTags = new String();
    private java.lang.String[] fieldEnclosingTagArray = null;
    private java.io.InputStream fieldInputStream = null;
    private int fieldMaxExpectedMessageLength = 1024;
    private boolean fieldAllowNestedEnclosingTags = false;
    private ArrayList tagSets = new ArrayList();
    private Stack startTagStack = new Stack();
    private StringBuffer currentDoc = null;
    private byte[] currentDocBytes;
    private int currentByte = -1;
    private LineInputStream lineInputStream;
    private String savedLine;     // used to store data on same line past end of end tag
    public static final String XML_TAG_START = "<?xml";
    public static final String NEW_LINE = "\n";

    private class TagSet {
        private String startTag;
        private String endTag;

        TagSet (String aStartTag, String anEndTag) {
            startTag = aStartTag.trim();
            endTag = anEndTag.trim();
        }

        String getEndTag () {
            return endTag;
        }
        
        String getStartTag () {
            return startTag;
        }
    }

    public class BadDocumentException extends Exception {
        private int type;
        static final int MISSING_END_TAG = 1;
        static final int UNEXPECTED_XML_START_TAG = 2;
        static final int UNEXPECTED_END_TAG = 3;
        static final int UNEXPECTED_NESTED_START_TAG = 4;
        private String message;

        BadDocumentException(int aType) {
            type = aType;
            switch (type) {
                case MISSING_END_TAG:
                    message = "Missing document end tag";
                    break;
                case UNEXPECTED_XML_START_TAG:
                    message = "Unexpected XML start tag";
                    break;
                case UNEXPECTED_END_TAG:
                    message = "Unexpected end tag";
                    break;
                case UNEXPECTED_NESTED_START_TAG:
                    message = "Unexpected nested start tag";
                    break;
                default:
                    message = "Oops, forgot to add an error message for this type: " + aType;
                    break;
            }
        }

        public String getMessage() {
            return message;
        }
    }

    private java.lang.String encoding = "ISO646-US";
/**
 * TCPXMLStreamReader constructor comment.
 */
public TCPXMLReader() {
    super();
}
/**
 * Insert the method's description here.
 * Creation date: (2/6/2003 4:48:45 PM)
 * @param line java.lang.String
 */
private void addLineToDoc(String line) {
    if (currentDoc == null) {
        currentDoc = new StringBuffer();
    }
    currentDoc.append(line);
    currentDoc.append(NEW_LINE);
}
/**
 * Insert the method's description here.
 * Creation date: (2/12/2003 3:05:57 PM)
 * @param tag java.lang.String
 */
private void addTag(String tag) {
    String startTag = "<" + tag;
    String endTag = "</" + tag + ">";
    TagSet tagSet = new TagSet(startTag, endTag);
    tagSets.add(tagSet);
}
/**
 * See if the string matches any specified start tag
 * signalling the start of a document of interest.
 * If found, set the currentStartTag and currentEndTag values.
 * Creation date: (2/6/2003 4:26:49 PM)
 * @return boolean - true means end of document detected
 * @param s java.lang.String
 */
private boolean checkEndTags(String line) throws BadDocumentException {

    savedLine = null;
    for (int i=0; i<tagSets.size(); i++) {
        TagSet tagSet = (TagSet) tagSets.get(i);
        String endTag = tagSet.getEndTag();
        int tagPos = line.indexOf(endTag);
        if (tagPos > -1) {
            int breakPos = tagPos + endTag.length();
            if (breakPos < line.length()) {
                // there's more data after the end of the end tag - save it
                savedLine = line.substring(breakPos);
                // System.out.println(savedLine);
            }
            String startTag = tagSet.getStartTag();
            String lastStartTag = (String) startTagStack.peek();
            if (startTag.equals(lastStartTag)) {
                startTagStack.pop();
                if (startTagStack.size() == 0) {
                    // no more outstanding start tags, this is the end of the document
                    return true;
                }
            }
            else {
                throw new BadDocumentException (BadDocumentException.UNEXPECTED_END_TAG);
            }
            break;
        }
    }
    return false;
}
/**
 * See if the string matches any specified start tag
 * signalling the start of a document of interest.
 * If found, set the currentStartTag and currentEndTag values.
 * Creation date: (2/6/2003 4:26:49 PM)
 * @return boolean - true means start of document detected
 * @param s java.lang.String
 */
private boolean checkStartTags(String s) throws BadDocumentException {

    for (int i=0; i<tagSets.size(); i++) {
        TagSet tagSet = (TagSet) tagSets.get(i);
        String startTag = tagSet.getStartTag();
        if (s.startsWith(startTag)) {
            startTagStack.push(startTag);
            if (startTagStack.size() == 1) {
                // first start tag, this is the beginning of a document
                return true;
            }
            if (startTagStack.size() > 1 && getAllowNestedEnclosingTags() == false) {
                throw new BadDocumentException(BadDocumentException.UNEXPECTED_NESTED_START_TAG);
            }
        }
    }
        
    return false;
}
/**
 * Look for the XML start tag anywhere in the string.
 * Creation date: (2/6/2003 4:26:49 PM)
 * @return boolean - xml start tag found
 * @param s java.lang.String
 */
private boolean checkXMLHeader(String s) {

    if (s.indexOf(XML_TAG_START) > -1) {
        return true;
    }
        
    return false;
}
/**
 * Insert the method's description here.
 * Creation date: (2/11/2003 12:33:03 PM)
 */
private void displayCurrentDoc() {
    if (currentDoc == null) {
        getLogger().debug("Current document is null");
        return;
    }

    getLogger().debug("Document read\n" + currentDoc.toString());
    
}
/**
 * Gets the allowNestedEnclosingTags property (boolean) value.
 * @return The allowNestedEnclosingTags property value.
 * @see #setAllowNestedEnclosingTags
 */
public boolean getAllowNestedEnclosingTags() {
    return fieldAllowNestedEnclosingTags;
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
 * Gets the enclosingTag property (java.lang.String) value.
 * @return The enclosingTags property value.
 * @see #setEnclosingTags
 */
public java.lang.String getEnclosingTags() {
    return fieldEnclosingTags;
}
/**
 * Insert the method's description here.
 * Creation date: (5/2/2003 3:13:39 PM)
 * @return java.lang.String
 */
public java.lang.String getEncoding() {
    return encoding;
}
/**
 * Gets the inputStream property (java.io.InputStream) value.
 * @return The inputStream property value.
 * @see #setInputStream
 */
public java.io.InputStream getInputStream() {
    return fieldInputStream;
}
/**
 * Insert the method's description here.
 * Creation date: (2/6/2003 3:56:45 PM)
 * @return com.amtrak.util.LineInputStream
 */
private LineInputStream getLineInputStream() {
    return lineInputStream;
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
 * Gets the maxExpectedMessageLength property (int) value.
 * @return The maxExpectedMessageLength property value.
 * @see #setMaxExpectedMessageLength
 */
public int getMaxExpectedMessageLength() {
    return fieldMaxExpectedMessageLength;
}
/**
 * Parses the XML Stream to get the next document
 * @return byte[]
 */
public ByteArrayInputStream getNextXmlStream() throws IOException, BadDocumentException {

    readNextDoc();
    if (getLogger().isDebugEnabled()) {
        displayCurrentDoc(); 
    }
    
    if (currentDoc == null) {
        return null;
    }
    // Print the current doc in the info log
    // getLogger().info("Document read\n" + currentDoc.toString());
    
    return new ByteArrayInputStream(currentDoc.toString().getBytes());

}
/**
 * Insert the method's description here.
 * Creation date: (2/11/2003 11:53:32 AM)
 */
private void prepForNewDoc() {
    currentDoc = null;
    startTagStack.clear();
    currentByte = -1;
}
/**
 * Insert the method's description here.
 * Creation date: (2/6/2003 12:16:58 PM)
 */
private void readNextDoc() throws BadDocumentException, IOException {

    prepForNewDoc();
    boolean docStarted = false;
    boolean docEnded = false;
    String line;
    while (!docEnded) {
        if (savedLine != null) {
            line = savedLine;
        }
        else {
            try {
                line = getLineInputStream().readLine();
            }
            catch (java.net.SocketException se) {
                getLogger().error("Socket exception");
                //throw new IOException ("Socket exception");
                throw se;
            }
        }

        if (line != null) {
            line = line.trim();
            if (line.length() > 0) {
                boolean startDetected = false;
                try {
                    startDetected = checkStartTags(line);
                }
                catch (BadDocumentException e) {
                    getLogger().error("Unexpected nested start tag within document: " + (String) startTagStack.peek() + ">");
                    prepForNewDoc();
                    throw e;
                }
                if (startDetected && !docStarted) docStarted = true;
                if (docStarted) {
                    addLineToDoc(line);
                    if (checkXMLHeader(line)) {
                        // we don't expect to find the xml header
                        // in the middle of a document - bad!
                        getLogger().error("Unexpected xml header before expected end tag for start tag: " + (String) startTagStack.peek() + ">");
                        prepForNewDoc();
                        throw new BadDocumentException(BadDocumentException.UNEXPECTED_XML_START_TAG);
                    }
                    try {
                        docEnded = checkEndTags(line);
                        if (docEnded) {
                            // The quiet one
                            // getLogger().debug(currentDoc.toString()); //2010-11-12 changed from info to debug
                            getLogger().info("Message received:\n" + currentDoc.toString()); // The noisy one
                        }
                    }
                    catch (BadDocumentException e) {
                        getLogger().error("Unexpected end tag for start tag: " + (String) startTagStack.peek() + ">");
                        prepForNewDoc();
                        throw e;
                    }
                }
            }
        } else {
            if (docStarted) {
                getLogger().error("EOF occurred prior to end tag");
                throw new IOException("Unexpected EOF prior to end tag");
            } else {
                currentDoc = null;
                return;
            }
        }
    }
}
/**
 * Sets the allowNestedEnclosingTags property (boolean) value.
 * @param allowNestedEnclosingTags The new value for the property.
 * @see #getAllowNestedEnclosingTags
 */
public void setAllowNestedEnclosingTags(boolean allowNestedEnclosingTags) {
    fieldAllowNestedEnclosingTags = allowNestedEnclosingTags;
}
/**
 * Sets the enclosingTagArray property (java.lang.String[]) value.
 * @param enclosingTagArray The new value for the property.
 * @see #getEnclosingTagArray
 */
public void setEnclosingTagArray(java.lang.String[] enclosingTagArray) {
    fieldEnclosingTagArray = enclosingTagArray;
    tagSets.clear();
    for (int i=0; i<enclosingTagArray.length; i++) {
        addTag(enclosingTagArray[i].trim());
    }
}
/**
 * Sets the enclosingTags property (java.lang.String) value.
 * @param enclosingTags The new value for the property.
 * @see #getEnclosingTags
 */
public void setEnclosingTags(java.lang.String enclosingTags) {
    fieldEnclosingTags = enclosingTags;
    tagSets.clear();
    StringTokenizer st = new StringTokenizer(enclosingTags,",");
    while (st.hasMoreTokens()) {
        String s = (String) st.nextElement();
        addTag(s.trim());
    }
}
/**
 * Insert the method's description here.
 * Creation date: (5/2/2003 3:13:39 PM)
 * @param newEncoding java.lang.String
 */
public void setEncoding(java.lang.String newEncoding) {
    encoding = newEncoding;
}
/**
 * Sets the inputStream property (java.io.InputStream) value.
 * @param inputStream The new value for the property.
 * @see #getInputStream
 */
public void setInputStream(java.io.InputStream inputStream) {
    
    fieldInputStream = inputStream;
    lineInputStream = new LineInputStream(inputStream, getMaxExpectedMessageLength());
}
/**
 * Sets the maxExpectedMessageLength property (int) value.
 * @param maxExpectedMessageLength The new value for the property.
 * @see #getMaxExpectedMessageLength
 */
public void setMaxExpectedMessageLength(int maxExpectedMessageLength) {
    fieldMaxExpectedMessageLength = maxExpectedMessageLength;
}
}
