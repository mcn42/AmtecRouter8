package com.amtrak.rdt.db.train;

import com.amtrak.rdt.entity.railroad.*;
/**
 * Insert the type's description here.
 * Creation date: (12/10/2002 12:21:55 PM)
 * @author: 
 */
public class Train extends com.amtrak.business.BusinessObject {
	public Integer trainId;
	public String uniqueTrainId;
	public java.lang.String trainName;
	public String rrAbbr;
	public String dir;
	public java.sql.Timestamp runDate;
	public java.lang.String trainType;
	// public java.sql.Timestamp entryTime;
	// public java.sql.Timestamp exitTime;
	//
	public static final transient int TRAIN_NAME_LEN = 8;
	public static final transient int TRAIN_TYPE_LEN = 10;
	public static final transient int RR_ABBREV_LEN = Railroad.RR_ABBREV_LEN;
	public static final transient String DIR_UNKNOWN = "";
	public static final transient String DIR_NORTH = "N";
	public static final transient String DIR_EAST = "E";
	public static final transient String DIR_SOUTH = "S";
	public static final transient String DIR_WEST = "W";

/**
 * Train constructor comment.
 */
public Train() {
	super();
}
/**
 * Gets the direction
 * @return java.lang.String
 */
public java.lang.String getDir() {
	return dir;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:25:55 PM)
 * @return String
 */
public String getRrAbbr() {
	return rrAbbr;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:26:22 PM)
 * @return java.sql.Timestamp
 */
public java.sql.Timestamp getRunDate() {
	return runDate;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:25:24 PM)
 * @return Integer
 */
public Integer getTrainId() {
	return trainId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:25:42 PM)
 * @return java.lang.String
 */
public java.lang.String getTrainName() {
	return trainName;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:27:23 PM)
 * @return java.lang.String
 */
public java.lang.String getTrainType() {
	return trainType;
}
/**
 * Sets the direction
 * @param newDir java.lang.String
 */
public void setDir(java.lang.String newDir) {
	dir = newDir;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:25:55 PM)
 * @param newRrAbbr String
 */
public void setRrAbbr(String newRrAbbr) {
	rrAbbr = newRrAbbr;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:26:22 PM)
 * @param newRunDate java.sql.Timestamp
 */
public void setRunDate(java.sql.Timestamp newRunDate) {
	runDate = newRunDate;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:25:24 PM)
 * @param newTrainId Integer
 */
public void setTrainId(Integer newTrainId) {
	trainId = newTrainId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:25:42 PM)
 * @param newTrainName java.lang.String
 */
public void setTrainName(java.lang.String newTrainName) {
	trainName = trim(newTrainName);;
	
}
/**
 * Trims a train name to the appropriate length
 * @param newTrainName - the train name to be trimmed
 * @return - a train name less than TRAIN_NAME_LEN characters long.
 */
static public String trim(String newTrainName) {
	String trimmed = newTrainName.trim();
	trimmed = newTrainName.substring(0, Math.min(TRAIN_NAME_LEN, trimmed.length()));
	return trimmed;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:27:23 PM)
 * @param newTrainType java.lang.String
 */
public void setTrainType(java.lang.String newTrainType) {
	trainType = newTrainType;
}


	/**
	 * Gets the unique train id.
	 * @return - the unique train id.
	 */
	public String getUniqueTrainId() {
		return uniqueTrainId;
	}

	/**
	 * Sets the unique train id.
	 * @param string
	 */
	public void setUniqueTrainId(String string) {
		uniqueTrainId = string;
	}

}
