package com.amtrak.rdt.entity.location;

/**
 * Represents a row in the Location table in the RDT SQL database.
 * Creation date: (12/10/2002 12:59:03 PM)
 * @author: 
 */
public class Location extends com.amtrak.business.BusinessObject {
	public Integer locationId;
	public Integer territoryId;
	public java.lang.String locationName;
	public java.lang.String locationType;
	public Integer printOrder;
	//
	public static final transient int LOCATION_NAME_LEN = 255;
	public static final transient int LOCATION_TYPE_LEN = 4;
/**
 * Location constructor comment.
 */
public Location() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:59:14 PM)
 * @return Integer
 */
public Integer getLocationId() {
	return locationId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:59:39 PM)
 * @return java.lang.String
 */
public java.lang.String getLocationName() {
	return locationName;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:59:50 PM)
 * @return java.lang.String
 */
public java.lang.String getLocationType() {
	return locationType;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 1:00:29 PM)
 * @return Integer
 */
public Integer getPrintOrder() {
	return printOrder;
}

/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:59:26 PM)
 * @return Integer
 */
public Integer getTerritoryId() {
	return territoryId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:59:14 PM)
 * @param newLocationId Integer
 */
public void setLocationId(Integer newLocationId) {
	locationId = newLocationId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:59:39 PM)
 * @param newLocationName java.lang.String
 */
public void setLocationName(java.lang.String newLocationName) {
	locationName = newLocationName;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:59:50 PM)
 * @param newLocationType java.lang.String
 */
public void setLocationType(java.lang.String newLocationType) {
	locationType = newLocationType;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 1:00:29 PM)
 * @param newPrintOrder Integer
 */
public void setPrintOrder(Integer newPrintOrder) {
	printOrder = newPrintOrder;
}

/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:59:26 PM)
 * @param newTerritoryId Integer
 */
public void setTerritoryId(Integer newTerritoryId) {
	territoryId = newTerritoryId;
}
}
