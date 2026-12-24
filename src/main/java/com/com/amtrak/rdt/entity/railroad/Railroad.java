package com.amtrak.rdt.entity.railroad;

/**
 * Represents a row in the Railroad table in the RDT database.
 * Creation date: (12/10/2002 12:44:59 PM)
 * @author: 
 */
public class Railroad extends com.amtrak.business.BusinessObject {
	public Integer serialNum;
	public java.lang.String rrAbrev;
	public java.lang.String shortName;
	public java.lang.String fullName;
	public static final transient int RR_ABBREV_LEN = 2;
	public static final transient int SHORT_NAME_LEN = 10;
	public static final transient int FULL_NAME_LEN = 255;
/**
 * Railroad constructor comment.
 */
public Railroad() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:46:01 PM)
 * @return java.lang.String
 */
public java.lang.String getFullName() {
	return fullName;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:45:30 PM)
 * @return java.lang.String
 */
public java.lang.String getRrAbrev() {
	return rrAbrev;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:45:14 PM)
 * @return Integer
 */
public Integer getSerialNum() {
	return serialNum;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:45:45 PM)
 * @return java.lang.String
 */
public java.lang.String getShortName() {
	return shortName;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:46:01 PM)
 * @param newFullName java.lang.String
 */
public void setFullName(java.lang.String newFullName) {
	fullName = newFullName;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:45:30 PM)
 * @param newRrAbrev java.lang.String
 */
public void setRrAbrev(java.lang.String newRrAbrev) {
	rrAbrev = newRrAbrev;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:45:14 PM)
 * @param newSerialNum Integer
 */
public void setSerialNum(Integer newSerialNum) {
	serialNum = newSerialNum;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:45:45 PM)
 * @param newShortName java.lang.String
 */
public void setShortName(java.lang.String newShortName) {
	shortName = newShortName;
}
}
