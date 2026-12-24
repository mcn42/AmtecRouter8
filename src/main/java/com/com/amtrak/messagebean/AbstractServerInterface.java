/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.messagebean;

import java.io.*;
import org.w3c.dom.*;
import org.apache.logging.log4j.*;
import com.amtrak.util.*;
/**
 * Abstract class implementing the RequestorServerInterface.
 *
 * This class contains support for doing the bookkeeping for the error text,
 * data, and status.
 *
 * The derived implementations only have to implement the abstract methods:
 *   processTimeout() - to handle the case when a request does not respond within
 *                      time limits, and
 *   doSendRequest() - to actually send the request and return the data.
 *
 * @author:
 *   John Hoffmann
 */
public abstract class AbstractServerInterface implements ServerInterface {

	private XMLSource myData = null;
	private int requestStatus;
	private boolean tracing = false;

/**
 * AbstractRequestorServerInterface constructor comment.
 */
public AbstractServerInterface() {
	super();
}
/**
 * Returns the data associated with the last
 * request.  If the request is pending, this should
 * return null.  If the request was successful, this
 * method should return the data.  If the request failed,
 * this method should return the empty string.
 *
 * @return XMLSource - the data from the last request.
 */
public XMLSource getData() {
	return myData;
}
/**
 * Insert the method's description here.
 * Creation date: (1/13/2003 3:55:00 PM)
 * @return org.apache.log4j.Logger
 */
protected Logger getLogger() {
	return LogManager.getLogger(this.getClass().getName());
}
/**
 * Returns the status of the last request.  Should
 * return either STATUS_FAILED, STATUS_PENDING, or
 * STATUS_SUCCESSFUL
 *
 * @return int - the last request status.
 */
public int getRequestStatus() {
	return requestStatus;
}
/**
 * Insert the method's description here.
 * Creation date: (11/15/2002 11:27:45 AM)
 * @return boolean
 */
public boolean isTracing() {
	return tracing;
}
/**
 * Sends the data to the remote system and waits for a reply.
 * Called by the public method sendRequest(RequestMessageEvent).
 *
 * The basic rules for this function are:
 *    1) It should not return until the request has been sent
 *       and the reply received (or an error occurred).
 *    2) It does not have to time the request, that is being
 *       done externally.
 *    3) It should return true if the request was successful, false
 *       if the request failed.
 *
 * @param request - the data to be sent.
 * @return boolean - true, the request succeeded and there is data.
 *                   false, the request failed.
 */
protected abstract void performSendRequest(XMLSource request) throws ServerInterfaceException;
/**
 * Called when a timer expires.
 *
 */
public void processTimeout() {
	try {
		resetConnection();
	}
	catch (IOException e) {
		getLogger().error ("Unable to reset connection", e);
	}
}
/**
 * Insert the method's description here.
 * Creation date: (12/5/2002 11:51:06 AM)
 */
public abstract void resetConnection() throws IOException;
/**
 * Sends the data to the remote system and waits for a reply.
 *
 * The basic rules for this function are:
 *    1) It should not return until the request has been sent
 *       and the reply received (or an error occurred).
 *    2) It does not have to time the request, that is being
 *       done externally.
 *    3) It should return true if the request was successful, false
 *       if the request failed.
 *
 * @param data - the data to be sent.
 * @return boolean - true, the request succeeded and there is data.
 *                   false, the request failed.
 */
private void sendJAXBRequest(Object data) throws ServerInterfaceException {
	sendRequest(new JAXBXMLSource(data));
}
/**
 * Sends the data to the remote system and waits for a reply.
 *
 * The basic rules for this function are:
 *    1) It should not return until the request has been sent
 *       and the reply received (or an error occurred).
 *    2) It does not have to time the request, that is being
 *       done externally.
 *    3) It should return true if the request was successful, false
 *       if the request failed.
 *
 * @param data - the data to be sent.
 * @return boolean - true, the request succeeded and there is data.
 *                   false, the request failed.
 */
private void sendRequest(byte[] data) throws ServerInterfaceException {
	sendRequest(new SimpleXMLSource(data));
}
/**
 * Sends the data to the remote system and waits for a reply.
 *
 * The basic rules for this function are:
 *    1) It should not return until the request has been sent
 *       and the reply received (or an error occurred).
 *    2) It does not have to time the request, that is being
 *       done externally.
 *    3) It should return true if the request was successful, false
 *       if the request failed.
 *
 * @param data - the data to be sent.
 * @return boolean - true, the request succeeded and there is data.
 *                   false, the request failed.
 */
public void sendRequest(XMLSource data) throws ServerInterfaceException {
	// do some bookkeeping
	setRequestStatus(STATUS_PENDING);
	setData((XMLSource)null);

	try {
		performSendRequest(data);
		setRequestStatus(STATUS_SUCCESSFUL);
	}
	catch (ServerInterfaceException e) {
		setRequestStatus(STATUS_FAILED);
		throw e;
	}
}
/**
 * Sends the data to the remote system and waits for a reply.
 *
 * The basic rules for this function are:
 *    1) It should not return until the request has been sent
 *       and the reply received (or an error occurred).
 *    2) It does not have to time the request, that is being
 *       done externally.
 *    3) It should return true if the request was successful, false
 *       if the request failed.
 *
 * @param data - the data to be sent.
 * @return boolean - true, the request succeeded and there is data.
 *                   false, the request failed.
 */
private void sendRequest(Document data) throws ServerInterfaceException {
	sendRequest(new SimpleXMLSource(data));
}
/**
 * Sets the data value.
 *
 * @param newData byte[]
 */
public void setData(byte[] newData) {
	myData = new SimpleXMLSource(newData);
}
/**
 * Sets the data value.
 *
 * @param newData XMLSource - the data
 */
public void setData(XMLSource newData) {
	myData = newData;
}
/**
 * Insert the method's description here.
 * Creation date: (3/14/2002 6:05:58 PM)
 * @param dom org.w3c.dom.Document
 */
public void setData(org.w3c.dom.Document dom) {
	setData(new SimpleXMLSource(dom));
}
/**
 * Insert the method's description here.
 * Creation date: (3/14/2002 6:05:58 PM)
 * @param dom org.w3c.dom.Document
 */
public void setJAXBData(Object xmlBean) {
	setData(new JAXBXMLSource(xmlBean));
}
/**
 * Sets the request status
 * @param newRequestStatus int
 */
public void setRequestStatus(int newRequestStatus) {
	requestStatus = newRequestStatus;
}
/**
 * Insert the method's description here.
 * Creation date: (11/15/2002 11:27:45 AM)
 * @param newTracing boolean
 */
public void setTracing(boolean newTracing) {
	tracing = newTracing;
}
}
