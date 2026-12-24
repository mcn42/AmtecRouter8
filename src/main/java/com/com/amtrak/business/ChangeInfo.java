package com.amtrak.business;

/**
 * Provides information about a field that has changed.
 *
 * The field name, previous value, and new value are available.
 *
 * @author: John Hoffmann
 */
public class ChangeInfo {
	private java.lang.String fieldName;
	private java.lang.Object originalValue;
	private java.lang.Object newValue;
/**
 * Standard constructor for the ChangeInfo class.
 *
 * ChangeInfo items are constructed by specifying the name (String), the original
 * value, and the new value.  Note that the original and new values are Objects.
 * If a base type (such as an int) as changed, the values passed should be
 * converting into the corresponding object types (such as Integer).
 *
 * @param pName - the field name.
 * @param pOriginalValue - the orginal value of the field.
 * @param pNewValue - the new value of the field.
 */
public ChangeInfo(String pFieldName, Object pOriginalValue, Object pNewValue) {
	super();
	fieldName = pFieldName;
	originalValue = pOriginalValue;
	newValue = pNewValue;
	}
/**
 * Returns the field name.
 *
 * @return java.lang.String
 */
public java.lang.String getFieldName() {
	return fieldName;
}
/**
 * Returns the new value for the field.
 * @return Object - the new value.
 */
public java.lang.Object getNewValue() {
	return newValue;
}
/**
 * Returns the original value of  the field.
 * @return Object - the original value.
 */
public java.lang.Object getOriginalValue() {
	return originalValue;
}
/**
 * Returns a String that represents the value of this object.
 * @return a string representation of the receiver
 */
public String toString() {
	// Insert code to print the receiver here.
	// This implementation forwards the message to super. You may replace or supplement this.
	return super.toString();
}
}
