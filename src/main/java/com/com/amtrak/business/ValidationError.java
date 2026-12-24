package com.amtrak.business;

/**
 * Insert the type's description here.
 * Creation date: (12/11/2000 9:57:38 AM)
 * @author: 
 */
public class ValidationError {
	private java.lang.String fieldName;
	private java.lang.String message;
/**
 * ValidationError constructor comment.
 */
public ValidationError(String fieldName, String message) {
	super();
	this.fieldName = fieldName;
	this.message = message;
}
/**
 * Insert the method's description here.
 * Creation date: (12/11/2000 10:00:03 AM)
 * @return java.lang.String
 */
public java.lang.String getFieldName() {
	return fieldName;
}
/**
 * Insert the method's description here.
 * Creation date: (12/11/2000 10:00:25 AM)
 * @return java.lang.String
 */
public java.lang.String getMessage() {
	return message;
}
/**
 * Insert the method's description here.
 * Creation date: (12/11/2000 10:00:03 AM)
 * @param newFieldName java.lang.String
 */
public void setFieldName(java.lang.String newFieldName) {
	fieldName = newFieldName;
}
/**
 * Insert the method's description here.
 * Creation date: (12/11/2000 10:00:25 AM)
 * @param newMessage java.lang.String
 */
public void setMessage(java.lang.String newMessage) {
	message = newMessage;
}
}
