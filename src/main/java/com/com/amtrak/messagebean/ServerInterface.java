package com.amtrak.messagebean;

/**
 * This is a standard interface that requestor / server interfaces
 * (where the router is requesting data from a server and getting a
 * reply) should implement.
 *
 * @author: John Hoffmann
 */
public interface ServerInterface extends com.amtrak.util.TimeoutHandler {
	public final static int STATUS_PENDING = 1;
	public final static int STATUS_SUCCESSFUL = 2;
	public final static int STATUS_FAILED = 3;
/**
 * Returns the data associated with the last
 * request.  If the request is pending, this should
 * return null.  If the request was successful, this
 * method should return the data.  If the request failed,
 * this method should return the empty string.
 *
 * @return XMLSource - the data from the last request.
 */
com.amtrak.util.XMLSource getData();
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
 * Throws an exception if the request failed.
 */
void sendRequest(com.amtrak.util.XMLSource data) throws ServerInterfaceException;
}
