package com.amtrak.business;

/**
 * Exception to indicate a parse error.
 *
 * This exception is used by parsers to indicate that data was not able
 * to be properly parsed.
 *
 * @author: Trilobyte Consulting Partners, Inc.
 */
public class ParseException extends Exception {
/**
 * Standard constructor.
 */
public ParseException() {
	super();
}
/**
 * Constructor with an error message.
 * @param s java.lang.String - An error message.
 */
public ParseException(String s) {
	super(s);
}
}
