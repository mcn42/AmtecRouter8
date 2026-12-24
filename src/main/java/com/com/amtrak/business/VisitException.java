package com.amtrak.business;

/**
 * Used to indicate a problem while visiting.
 * 
 * @author: Trilobyte Consulting Partners, Inc.
 * 
 * Copyright (c) 2000
 * Corsair Systems, Inc.
 */
public class VisitException extends Exception {
/**
 * VisitException constructor - no message.
 */
public VisitException() {
	super();
}
/**
 * VisitException constructor - with error message.
 * @param s java.lang.String - the error message.
 */
public VisitException(String s) {
	super(s);
}
}
