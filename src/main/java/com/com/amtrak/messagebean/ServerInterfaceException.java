package com.amtrak.messagebean;

/**
 * Insert the type's description here.
 * Creation date: (12/20/2002 11:34:19 AM)
 * @author: 
 */
public class ServerInterfaceException extends Exception {
	private java.lang.Exception sourceException;
/**
 * ServerInterfaceException constructor comment.
 */
public ServerInterfaceException(Exception sourceException) {
	super(sourceException.getMessage());
	this.sourceException = sourceException;
	
}
/**
 * ServerInterfaceException constructor comment.
 */
public ServerInterfaceException(Exception sourceException, String errorMessage) {
	super(errorMessage);
	this.sourceException = sourceException;
	
}
/**
 * ServerInterfaceException constructor comment.
 * @param s java.lang.String
 */
public ServerInterfaceException(String errorMessage) {
	super(errorMessage);
}
/**
 * Insert the method's description here.
 * Creation date: (12/20/2002 11:34:57 AM)
 * @return java.lang.Exception
 */
public java.lang.Exception getSourceException() {
	return sourceException;
}
/**
 * Insert the method's description here.
 * Creation date: (12/20/2002 11:34:57 AM)
 * @param newSourceException java.lang.Exception
 */
public void setSourceException(java.lang.Exception newSourceException) {
	sourceException = newSourceException;
}
}
