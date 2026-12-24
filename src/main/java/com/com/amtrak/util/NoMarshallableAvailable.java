package com.amtrak.util;

/**
 * Thrown if a data access object cannot be created for the content
 * of a MessageEvent because the content is not specified, or no content
 * access class exists.
 *
 * @author: John Hoffmann
 */
public class NoMarshallableAvailable extends Exception {
/**
 * MessageContentException constructor comment.
 */
public NoMarshallableAvailable() {
	super();
}
/**
 * MessageContentException constructor comment.
 * @param s java.lang.String
 */
public NoMarshallableAvailable(String s) {
	super(s);
}
}
