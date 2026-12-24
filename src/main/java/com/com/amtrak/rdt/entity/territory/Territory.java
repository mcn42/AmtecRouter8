package com.amtrak.rdt.entity.territory;

/**
 * Represents a row in the Territory table in the RDT SQL database.
 * Creation date: (12/10/2002 12:51:38 PM)
 * @author: 
 */
public class Territory extends com.amtrak.business.BusinessObject {
	public Integer territoryId;
	public java.lang.String territoryName;
	public java.lang.String controlCenter;
	// 
	public static final transient int TERRITORY_NAME_LEN = 255;
	public static final transient int CONTROL_CENTER_LEN = 255;
/**
 * Territory constructor comment.
 */
public Territory() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:52:32 PM)
 * @return java.lang.String
 */
public java.lang.String getControlCenter() {
	return controlCenter;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:51:56 PM)
 * @return Integer
 */
public Integer getTerritoryId() {
	return territoryId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:52:13 PM)
 * @return java.lang.String
 */
public java.lang.String getTerritoryName() {
	return territoryName;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:52:32 PM)
 * @param newControlCenter java.lang.String
 */
public void setControlCenter(java.lang.String newControlCenter) {
	controlCenter = newControlCenter;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:51:56 PM)
 * @param newTerritoryId Integer
 */
public void setTerritoryId(Integer newTerritoryId) {
	territoryId = newTerritoryId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:52:13 PM)
 * @param newTerritoryName java.lang.String
 */
public void setTerritoryName(java.lang.String newTerritoryName) {
	territoryName = newTerritoryName;
}
}
