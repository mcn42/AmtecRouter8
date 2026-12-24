package com.amtrak.rdt.db.ostimesched;

import com.amtrak.database.NullableSQLObject;
import java.sql.Types;
/**
 * Represents a row in the OSTime table in the RDT SQL database.
 * Creation date: (12/10/2002 1:04:59 PM)
 * @author: 
 */
public class OsTimeSched extends com.amtrak.business.BusinessObject {
	public Integer trainId;
	public Integer locationId;
	public final NullableSQLObject trackId = 
			new NullableSQLObject(Types.INTEGER);
	public final NullableSQLObject automatic =
			new NullableSQLObject(Types.CHAR);
	public final NullableSQLObject actTime = 
			new NullableSQLObject(Types.TIMESTAMP);
	public final NullableSQLObject schedTime =
			new NullableSQLObject(Types.TIMESTAMP);
	public final NullableSQLObject dir =
			new NullableSQLObject(Types.CHAR);
	//
	public static final transient String MANUAL = "M";
	public static final transient String AUTOMATIC = "A";
	public static final transient String DIR_UNKNOWN = "";
	public static final transient String DIR_NORTH = "N";
	public static final transient String DIR_EAST = "E";
	public static final transient String DIR_SOUTH = "S";
	public static final transient String DIR_WEST = "W";
	//
/**
 * OsTime constructor comment.
 */
public OsTimeSched() {
	super();
}
/**
 * Returns the actual OS time (may be null)
 * @return java.sql.Timestamp
 */
public java.sql.Timestamp getActTime() {
	return (java.sql.Timestamp) actTime.getValue();
}
/**
 * Returns the automatic flag (possibly null)
 * @return String
 */
public String getAutomatic() {
	return (String) automatic.getValue();
}
/**
 * Returns the direction
 * @return String
 */
public String getDir() {
	return (String) dir.getValue();
}
/**
 * Insert the method's description here.
 * Creation date: (4/30/2003 2:38:57 PM)
 * @return java.lang.Integer
 */
public java.lang.Integer getLocationId() {
	return locationId;
}
/**
 * Returns the secheduled OS time (may be null)
 * @return java.sql.Timestamp
 */
public java.sql.Timestamp getSchedTime() {
	return (java.sql.Timestamp) schedTime.getValue();
}
/**
 * Returns the track id (possibly null)
 * @return Integer
 */
public Integer getTrackId() {
	return (Integer) trackId.getValue();
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 1:05:10 PM)
 * @return Integer
 */
public Integer getTrainId() {
	return trainId;
}
/**
 * Sets the os time.
 * @param newActTime java.sql.Timestamp
 */
public void setActTime(java.sql.Timestamp newActTime) {
	actTime.setValue(newActTime);
}
/**
 * Sets the  automatic flag
 * @param newAutomatic String
 */
public void setAutomatic(String newAutomatic) {
	automatic.setValue(newAutomatic);
}
/**
 * Sets the direction.
 * @param newDir String
 */
public void setDir(String newDir) {
	dir.setValue(newDir);
}
/**
 * Sets the location id
 * @param newLocationId java.lang.Integer
 */
public void setLocationId(java.lang.Integer newLocationId) {
	locationId = newLocationId;
}
/**
 * Sets the scheduled os time.
 * @param newSchedTime java.sql.Timestamp
 */
public void setSchedTime(java.sql.Timestamp newSchedTime) {
	schedTime.setValue(newSchedTime);
}
/**
 * Sets the os track
 * @param newTrackId Integer
 */
public void setTrackId(Integer newTrackId) {
	trackId.setValue(newTrackId);
}
/**
 * Sets the train id
 * @param newTrainId Integer
 */
public void setTrainId(Integer newTrainId) {
	trainId = newTrainId;
}
}
