package com.amtrak.util;

/**
 * Exception thrown if the JAXB class created to access the message's
 * content cannot be created due to a failure.
 * @author: John Hoffmann
 */
public class MarshallableCreationFailure extends Exception {
/**
 * ContentClassCreationFailure constructor comment.
 */
public MarshallableCreationFailure() {
	super();
}
/**
 * ContentClassCreationFailure constructor comment.
 * @param s java.lang.String
 */
public MarshallableCreationFailure(String s) {
	super(s);
}
}
