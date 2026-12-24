package com.amtrak.entity;

import java.util.*;
/**
 * Insert the type's description here.
 * Creation date: (12/5/2001 9:51:33 AM)
 * @author: 
 */
public class TrainData extends com.amtrak.business.BusinessObject {
	public static transient final int BYTES_PER_TRAIN_DETAIL_ITEM = 45;
	private java.lang.String trainNumber = null;
	private java.lang.String trainDate = null;
	private java.util.ArrayList trainEmplData = new ArrayList();
	private int sqlCode = 0;
	private int editErrorCode = 0;
	private java.lang.String editErrorMsg = null;

/**
 * TrainData constructor comment.
 */
public TrainData() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (12/5/2001 10:06:08 AM)
 * @return int
 */
public int getEditErrorCode() {
	return editErrorCode;
}
/**
 * Insert the method's description here.
 * Creation date: (12/5/2001 10:06:46 AM)
 * @return java.lang.String
 */
public java.lang.String getEditErrorMsg() {
	return editErrorMsg;
}
/**
 * Insert the method's description here.
 * Creation date: (12/5/2001 10:05:52 AM)
 * @return int
 */
public int getSqlCode() {
	return sqlCode;
}
/**
 * Insert the method's description here.
 * Creation date: (12/5/2001 11:02:42 AM)
 * @return int
 */
public int getTableDepth() {
	return getTrainEmplData().size();
}
/**
 * Insert the method's description here.
 * Creation date: (12/5/2001 9:56:45 AM)
 * @return java.lang.String
 */
public java.lang.String getTrainDate() {
	return trainDate;
}
/**
 * Insert the method's description here.
 * Creation date: (12/5/2001 10:04:13 AM)
 * @return java.util.ArrayList
 */
public java.util.ArrayList getTrainEmplData() {
	return trainEmplData;
}
/**
 * Insert the method's description here.
 * Creation date: (12/5/2001 9:53:45 AM)
 * @return java.lang.Integer
 */
public java.lang.String getTrainNumber() {
	return trainNumber;
}
/**
 * Insert the method's description here.
 * Creation date: (12/5/2001 10:06:08 AM)
 * @param newEditErrorCode int
 */
public void setEditErrorCode(int newEditErrorCode) {
	editErrorCode = newEditErrorCode;
}
/**
 * Insert the method's description here.
 * Creation date: (12/5/2001 10:06:46 AM)
 * @param newEditErrorMsg java.lang.String
 */
public void setEditErrorMsg(java.lang.String newEditErrorMsg) {
	editErrorMsg = newEditErrorMsg;
}
/**
 * Insert the method's description here.
 * Creation date: (12/5/2001 10:05:52 AM)
 * @param newSqlCode int
 */
public void setSqlCode(int newSqlCode) {
	sqlCode = newSqlCode;
}
/**
 * Insert the method's description here.
 * Creation date: (12/5/2001 9:56:45 AM)
 * @param newTrainDate java.lang.String
 */
public void setTrainDate(java.lang.String newTrainDate) {
	trainDate = newTrainDate;
}
/**
 * When passed a string, parses it into individual data blocks and adds them to the array list
 * Creation date: (12/5/2001 10:04:13 AM)
 * @param newTrainData String
 */
public void setTrainEmplData(String trainDataString, int numEntries) throws IllegalArgumentException {
	trainEmplData.clear();
	if (trainDataString.length() != numEntries * BYTES_PER_TRAIN_DETAIL_ITEM) {
		throw new IllegalArgumentException ("Train data length " + trainDataString.length() + ", expected " + numEntries * BYTES_PER_TRAIN_DETAIL_ITEM);
	}
	for (int i=0; i<numEntries; i++) { 
		String subStr = trainDataString.substring(i*45, (i+1)*45);
		String craft = subStr.substring(0,1);
		String firstName = subStr.substring(1,14);
		String initial = subStr.substring(14,15);
		String lastName = subStr.substring(15,31);
		String signUpDate = subStr.substring(31,39);
		String signUpTime = subStr.substring(39,45);
		// parse into fields
		// create a new Train DetailData object
		// add the object to the array list
		TrainEmplData t = new TrainEmplData(craft, firstName, initial, lastName, signUpDate, signUpTime);
		trainEmplData.add(t);
	}
}
/**
 * Insert the method's description here.
 * Creation date: (12/5/2001 10:04:13 AM)
 * @param newTrainData java.util.ArrayList
 */
public void setTrainEmplData(java.util.ArrayList newTrainEmplData) {
	trainEmplData = newTrainEmplData;
}
/**
 * Insert the method's description here.
 * Creation date: (12/5/2001 9:53:45 AM)
 * @param newTrainNumber java.lang.Integer
 */
public void setTrainNumber(java.lang.String newTrainNumber) {
	trainNumber = newTrainNumber;
}
}
