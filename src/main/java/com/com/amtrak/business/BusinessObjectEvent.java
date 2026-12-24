package com.amtrak.business;

/**
 * Event data sent when a business object is selected, deleted, inserted, or updated.
 *
 * The event data includes the type of event (DELETE, INSERT, UPDATE, SELECT), the before
 * image of the business object (for updates & deletes), the after image (for inserts and
 * updates), and, for selection events, the selected object.
 *
 * @author: Trilobyte Consulting Partners, LLC
 *
 */
public class BusinessObjectEvent extends java.util.EventObject {
	public final static int DELETE = -1;
	public final static int INSERT = 1;
	public final static int UPDATE = 0;
	protected int type;
	protected BusinessObject originalVersion;
	protected BusinessObject newVersion;
	public final static int SELECT = 2;
/**
 * BusinessObjectEvent constructor.
 * @param source java.lang.Object
 */
protected BusinessObjectEvent(Object source) {
	super(source);
}
/**
 * BusinessObjectEvent constructor for select events.
 * @param source java.lang.Object - the source object generating the event
 * @param originalVersion com.tcp_llc.BusinessObject - the original version of the object.
 * @param newVersion com.tcp_llc.BusinessObject - the new version of the event
 */
public BusinessObjectEvent(Object source, BusinessObject selectedVersion) {
	super(source);
	this.newVersion = selectedVersion;
	this.originalVersion = selectedVersion;
	this.type = SELECT;
}
/**
 * BusinessObjectEvent constructor for update, delete, and insert events.
 *
 * The type of event is dependent on the parameters passed - if originalVersion is null, this is
 * an insert event, if newVersion is null, this is a delete event, and if both are non-null, this
 * is an update event.
 *
 * @param source java.lang.Object - the source object generating the event
 * @param originalVersion com.tcp_llc.BusinessObject - the original version of the object.  If null, this is
 *                                                an insert event.
 * @param newVersion com.tcp_llc.BusinessObject - the new version of the event.  If null, this is a delete
 *                                                event.
 */
public BusinessObjectEvent(Object source, BusinessObject originalVersion, BusinessObject newVersion) {
	super(source);
	this.newVersion = newVersion;
	this.originalVersion = originalVersion;
	if ((newVersion==null) && (originalVersion == null)) {
		throw new IllegalArgumentException(this.getClass().getName() + "(source, originalVersion, newVersion): " +
			                               "originalVersion and newVersion cannot both be null");
	} else if (newVersion==null) {
		type = DELETE;
	} else if (originalVersion==null) {
		type = INSERT;
	} else {
		type = UPDATE;
	}
}
/**
 * Gets the new version of the BusinessObject.  
 *
 * If this is a delete or select event, the method will return null
 *
 * @return  the new version of the event.
 */
public BusinessObject getNewVersion() {
	if (isInsertEvent() || isUpdateEvent()) {
		return newVersion;
	} else {
		return null;
	}
}
/**
 * Gets the original version of the BusinessObject.  
 *
 * If this is an INSERT or SELECT event, the original version will be null.
 *
 * @return com.amtrak.business.BusinessObject - the original version of the BusinessObject, or null
 */
public BusinessObject getOriginalVersion() {
	if (isDeleteEvent() || isUpdateEvent()) {
		return originalVersion;
	} else {
		return null;
	}
}
/**
 * Gets the selected object.
 * 
 * @return com.amtrak.business.BusinessObject - the selected object if this is a select event, otherwise, null.
 */
public BusinessObject getSelected() {
	if (isSelectEvent()) {
		return newVersion;
	} else {
		return null;
	}
}
/**
 * Gets the type of the event - an SELECT, INSERT, DELETE, or UPDATE of a businessObject.
 * @return int - the type of the event.
 */
public int getType() {
	return type;
}
/**
 * Returns true if the event is a delete event.
 * @return boolean
 */
public boolean isDeleteEvent() {
	return (type==DELETE);
}
/**
 * Returns true if the event is an Insert event
 * @return true, this is an insert event, false, it is not.
 */
public boolean isInsertEvent() {
	return (type==INSERT);
}
/**
 * Returns true if this is a selection event.
 * 
 * @return boolean
 */
public boolean isSelectEvent() {
	return type==SELECT;
}
/**
 * Returns true if the event is an update event
 * @return boolean
 */
public boolean isUpdateEvent() {
	return (type==UPDATE);
}
}
