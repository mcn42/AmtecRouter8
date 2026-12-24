package com.amtrak.rdt.db.crewassignment;

/**
 * Represents a row in the CrewAssignment table in the RDT SQL database.
 * Creation date: (12/10/2002 12:40:15 PM)
 * @author: 
 */
public class CrewAssignment extends com.amtrak.business.BusinessObject {
	public Integer trainId;
	public Integer territoryId;
	public java.lang.String name;
	public java.lang.String job;
	public java.sql.Timestamp timeOnDuty;
	//
	public static final transient String JOB_ENGINEER = "Engineer";
	public static final transient String JOB_CONDUCTOR = "Conductor";
	//
	public static final transient int NAME_LEN = 255;
	public static final transient int JOB_LEN = 255;
/**
 * CrewAssignment constructor comment.
 */
public CrewAssignment() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:41:23 PM)
 * @return java.lang.String
 */
public java.lang.String getJob() {
	return job;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:41:12 PM)
 * @return java.lang.String
 */
public java.lang.String getName() {
	return name;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:40:54 PM)
 * @return Integer
 */
public Integer getTerritoryId() {
	return territoryId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:41:54 PM)
 * @return java.sql.Timestamp
 */
public java.sql.Timestamp getTimeOnDuty() {
	return timeOnDuty;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:40:37 PM)
 * @return Integer
 */
public Integer getTrainId() {
	return trainId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:41:23 PM)
 * @param newJob java.lang.String
 */
public void setJob(java.lang.String newJob) {
	job = newJob;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:41:12 PM)
 * @param newName java.lang.String
 */
public void setName(java.lang.String newName) {
	name = newName;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:40:54 PM)
 * @param newTerritoryId Integer
 */
public void setTerritoryId(Integer newTerritoryId) {
	territoryId = newTerritoryId;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:41:54 PM)
 * @param newTimeOnDuty java.sql.Timestamp
 */
public void setTimeOnDuty(java.sql.Timestamp newTimeOnDuty) {
	timeOnDuty = newTimeOnDuty;
}
/**
 * Insert the method's description here.
 * Creation date: (12/10/2002 12:40:37 PM)
 * @param newTrainId Integer
 */
public void setTrainId(Integer newTrainId) {
	trainId = newTrainId;
}
}
