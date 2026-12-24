package com.amtrak.business;

import java.util.ArrayList;
/**
 * Insert the type's description here.
 * Creation date: (12/11/2000 8:58:16 AM)
 * @author: 
 */
public abstract class ValidateObject implements Visitor {
	private boolean generateWorkQueueItems = false;
	private ArrayList errorList = null;    // intended to hold an array of ValidationError
/**
 * ValidateObject constructor comment.
 */
public ValidateObject(boolean generateWorkQueueItems) {
	super();
	this.generateWorkQueueItems = generateWorkQueueItems;
}
/**
 * Insert the method's description here.
 * Creation date: (12/11/2000 10:16:11 AM)
 * @param error com.x.business.ValidationError
 */
protected void addError(ValidationError error) {
	if (errorList == null) {
		errorList = new ArrayList();
	}
	errorList.add(error);	
}
/**
 * Insert the method's description here.
 * Creation date: (12/11/2000 10:06:54 AM)
 * @return java.util.ArrayList
 */
public ArrayList getErrorList() {
	ArrayList origErrorList = errorList;
	errorList = null;
	return origErrorList;
}
}
