package com.amtrak.rdt.db.reportedtrain;


/**
 * Represents a row in the ReportedTrain table in the RDT SQL database.
 * Creation date: (12/10/2002 12:56:50 PM)
 * @author: 
 */
public class ReportedTrain extends com.amtrak.business.BusinessObject {
	public Integer trainId;
	public Integer locationId;
	public Integer trackId;
	public java.sql.Timestamp time;


	/**
	 * ReportedTrain constructor comment.
	 */
	public ReportedTrain() {
		super();
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (12/10/2002 12:57:25 PM)
	 * @return Integer
	 */
	public Integer getLocationId() {
		return locationId;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (12/10/2002 12:57:54 PM)
	 * @return java.sql.Timestamp
	 */
	public java.sql.Timestamp getTime() {
		return time;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (12/10/2002 12:57:36 PM)
	 * @return Integer
	 */
	public Integer getTrackId() {
		return trackId;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (12/10/2002 12:57:02 PM)
	 * @return Integer
	 */
	public Integer getTrainId() {
		return trainId;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (12/10/2002 12:57:25 PM)
	 * @param newLocationId Integer
	 */
	public void setLocationId(Integer newLocationId) {
		locationId = newLocationId;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (12/10/2002 12:57:54 PM)
	 * @param newTime java.sql.Timestamp
	 */
	public void setTime(java.sql.Timestamp newTime) {
		time = newTime;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (12/10/2002 12:57:36 PM)
	 * @param newTrackId Integer
	 */
	public void setTrackId(Integer newTrackId) {
		trackId = newTrackId;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (12/10/2002 12:57:02 PM)
	 * @param newTrainId Integer
	 */
	public void setTrainId(Integer newTrainId) {
		trainId = newTrainId;
	}


}
