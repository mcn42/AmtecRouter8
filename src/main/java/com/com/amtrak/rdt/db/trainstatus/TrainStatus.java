package com.amtrak.rdt.db.trainstatus;

/**
 * Represents a row in the LastOS table in the RDT SQL database.
 * Creation date: (12/10/2002 1:06:38 PM)
 * @author: 
 */
public class TrainStatus extends com.amtrak.business.BusinessObject {
	public Integer trainId;
	public Integer territoryId;
	
	//TODO - make TIMESTAMP non-nullable.
	public final com.amtrak.database.NullableSQLObject entryTime =
			new com.amtrak.database.NullableSQLObject(java.sql.Types.TIMESTAMP);
	public final com.amtrak.database.NullableSQLObject exitTime =
			new com.amtrak.database.NullableSQLObject(java.sql.Types.TIMESTAMP);

	public final com.amtrak.database.NullableSQLObject locationId =
				new com.amtrak.database.NullableSQLObject(java.sql.Types.INTEGER);
	public final com.amtrak.database.NullableSQLObject trackId =
				new com.amtrak.database.NullableSQLObject(java.sql.Types.INTEGER);
	public final com.amtrak.database.NullableSQLObject lastOSTime =
				new com.amtrak.database.NullableSQLObject(java.sql.Types.TIMESTAMP);
	public String offTerrFlag;
	//
	public static final transient String OFF_TERR_TRUE = "1";
	public static final transient String OFF_TERR_FALSE = "0";
	//
/**
 * LastOs constructor comment.
 */
public TrainStatus() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:27:45 PM)
 * @return java.sql.Timestamp
 */
public java.sql.Timestamp getEntryTime() {
	return (java.sql.Timestamp) entryTime.getValue();
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:28:02 PM)
 * @return java.sql.Timestamp
 */
public java.sql.Timestamp getExitTime() {
	return (java.sql.Timestamp) exitTime.getValue();
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 1:07:18 PM)
 * @return java.sql.Timestamp
 */
public java.sql.Timestamp getLastOSTime() {
	return (java.sql.Timestamp) lastOSTime.getValue();
}
/**
 * Returns the location for the last OS
 * @return Integer
 */
public Integer getLocationId() {
	return (Integer) locationId.getValue();
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 1:07:49 PM)
 * @return String
 */
public String getOffTerrFlag() {
	return offTerrFlag;
}
/**
 * Insert the method's description here.
 * Creation date: (4/30/2003 11:55:57 AM)
 * @return java.lang.Integer
 */
public java.lang.Integer getTerritoryId() {
	return territoryId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 1:07:06 PM)
 * @return Integer
 */
public Integer getTrackId() {
	return (Integer)trackId.getValue();
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 1:06:50 PM)
 * @return Integer
 */
public Integer getTrainId() {
	return trainId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:27:45 PM)
 * @param newEntryTime java.sql.Timestamp
 */
public void setEntryTime(java.sql.Timestamp newEntryTime) {
	entryTime.setValue( newEntryTime);
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:28:02 PM)
 * @param newExitTime java.sql.Timestamp
 */
public void setExitTime(java.sql.Timestamp newExitTime) {
	exitTime.setValue(newExitTime);
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 1:07:18 PM)
 * @param newTime java.sql.Timestamp
 */
public void setLastOSTime(java.sql.Timestamp newTime) {
	lastOSTime.setValue(newTime);
}
/**
 * Sets the location id
 * @param newLocationId Integer
 */
public void setLocationId(Integer newLocationId) {
	locationId.setValue(newLocationId);
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 1:07:49 PM)
 * @param newOffTerrFlag String
 */
public void setOffTerrFlag(String newOffTerrFlag) {
	offTerrFlag = newOffTerrFlag;
}
/**
 * Insert the method's description here.
 * Creation date: (4/30/2003 11:55:57 AM)
 * @param newTerritoryId java.lang.Integer
 */
public void setTerritoryId(java.lang.Integer newTerritoryId) {
	territoryId = newTerritoryId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 1:07:06 PM)
 * @param newTrackId Integer
 */
public void setTrackId(Integer newTrackId) {
	trackId.setValue(newTrackId);
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 1:06:50 PM)
 * @param newTrainId Integer
 */
public void setTrainId(Integer newTrainId) {
	trainId = newTrainId;
}
}
