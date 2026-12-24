package com.amtrak.rdt.db.consist;

/**
 * Represents a row in the Consist table in the RDT SQL database.
 * Creation date: (12/10/2002 12:42:44 PM)
 * @author: 
 */
public class Consist extends com.amtrak.business.BusinessObject {
	public Integer trainId;
	public Integer territoryId;
	public java.lang.String engineNum;
	public Integer numOfEngs;
	public Integer numOfCars;
	//
	public static final transient int ENGIN_NUM_LEN = 14;
/**
 * Consist constructor comment.
 */
public Consist() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:43:45 PM)
 * @return java.lang.String
 */
public java.lang.String getEngineNum() {
	return engineNum;
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2002 8:59:27 AM)
 * @return java.lang.Integer
 */
public java.lang.Integer getNumOfCars() {
	return numOfCars;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:44:01 PM)
 * @return Integer
 */
public Integer getNumOfEngs() {
	return numOfEngs;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:43:28 PM)
 * @return Integer
 */
public Integer getTerritoryId() {
	return territoryId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:43:15 PM)
 * @return Integer
 */
public Integer getTrainId() {
	return trainId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:43:45 PM)
 * @param newEngineNum java.lang.String
 */
public void setEngineNum(java.lang.String newEngineNum) {
	engineNum = newEngineNum;
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2002 8:59:27 AM)
 * @param newNumOfCars java.lang.Integer
 */
public void setNumOfCars(java.lang.Integer newNumOfCars) {
	numOfCars = newNumOfCars;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:44:01 PM)
 * @param newNumOfEng Integer
 */
public void setNumOfEngs(Integer newNumOfEngs) {
	numOfEngs = newNumOfEngs;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:43:28 PM)
 * @param newTerritoryId Integer
 */
public void setTerritoryId(Integer newTerritoryId) {
	territoryId = newTerritoryId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:43:15 PM)
 * @param newTrainId Integer
 */
public void setTrainId(Integer newTrainId) {
	trainId = newTrainId;
}
}
