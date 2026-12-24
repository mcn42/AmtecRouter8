package com.amtrak.rdt.entity.track;

/**
 * Represents a row in the Track table in the RDT SQL database.
 * Creation date: (12/10/2002 12:51:38 PM)
 * @author: 
 */
public class Track extends com.amtrak.business.BusinessObject {
	public java.lang.Integer trackId;
	public java.lang.Integer locationId;
	public java.lang.String trackName;
	// 
	public static final transient int TRACK_NAME_LEN = 5;
	//
	
/**
 * Territory constructor comment.
 */
public Track() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (12/16/2002 3:35:02 PM)
 * @return java.lang.Integer
 */
public java.lang.Integer getLocationId() {
	return locationId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/16/2002 3:34:34 PM)
 * @return java.lang.Integer
 */
public java.lang.Integer getTrackId() {
	return trackId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/16/2002 3:35:23 PM)
 * @return java.lang.String
 */
public java.lang.String getTrackName() {
	return trackName;
}
/**
 * Insert the method's description here.
 * Creation date: (12/16/2002 3:35:02 PM)
 * @param newLocationId java.lang.Integer
 */
public void setLocationId(java.lang.Integer newLocationId) {
	locationId = newLocationId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/16/2002 3:34:34 PM)
 * @param newTrackId java.lang.Integer
 */
public void setTrackId(java.lang.Integer newTrackId) {
	trackId = newTrackId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/16/2002 3:35:23 PM)
 * @param newTrackName java.lang.String
 */
public void setTrackName(java.lang.String newTrackName) {
	trackName = newTrackName;
}
}
