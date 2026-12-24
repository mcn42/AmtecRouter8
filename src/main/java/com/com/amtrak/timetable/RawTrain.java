package com.amtrak.timetable;

import java.util.*;
/**
 * Raw data from reading the 3rd floor file for trains
 * @author: John Hoffmann
 */
public class RawTrain {
	private java.lang.String trainName = null;
//	private java.util.Calendar firstRunDate = null;
	private java.lang.String runsOn = null;
	private java.lang.String RRCompany = null;
	private String fileName = null;
	private Calendar fileDate = null;
	public final java.util.List scheduledTimes = new ArrayList();
/**
 * RawTrain constructor comment.
 */
public RawTrain() {
	super();
}
///**
// * Insert the method's description here.
// * Creation date: (9/24/2002 11:04:44 AM)
// * @return java.util.Calendar
// */
//public java.util.Calendar getFirstRunDate() {
//	return firstRunDate;
//}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 12:25:29 PM)
 * @return java.lang.String
 */
public java.lang.String getRRCompany() {
	return RRCompany;
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 11:05:20 AM)
 * @return java.lang.String
 */
public java.lang.String getRunsOn() {
	return runsOn;
}
/**
 * Insert the method's description here.
 * Creation date: (9/26/2002 11:39:12 AM)
 * @return java.util.List
 */
public final java.util.List getScheduledTimes() {
	return scheduledTimes;
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 11:02:00 AM)
 * @return java.lang.String
 */
public java.lang.String getTrainName() {
	return trainName;
}
///**
// * Insert the method's description here.
// * Creation date: (9/24/2002 11:04:44 AM)
// * @param newFirstRunDate java.util.Calendar
// */
//public void setFirstRunDate(java.util.Calendar newFirstRunDate) {
//	firstRunDate = newFirstRunDate;
//}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 12:25:29 PM)
 * @param newRRCompany java.lang.String
 */
public void setRRCompany(java.lang.String newRRCompany) {
	RRCompany = newRRCompany;
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 11:05:20 AM)
 * @param newRunsOn java.lang.String
 */
public void setRunsOn(java.lang.String newRunsOn) {
	runsOn = newRunsOn;
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 11:02:00 AM)
 * @param newTrainName java.lang.String
 */
public void setTrainName(java.lang.String newTrainName) {
	trainName = newTrainName;
}
/**
 * Validates that we have all of the information
 * @return String - message describing missing field.
 *                  null, successful
 */
public String validate() {

	if (getTrainName()==null) {
		return "No train name";
//	} else if (getFirstRunDate()==null) {
//		return "First run time is missing for " + getTrainName();
	} else if (getRRCompany()==null) {
		return "Railroad company is missing for " + getTrainName();
	} else if (getRunsOn()==null) {
		return "Days train runs is missing for " + getTrainName();
	} else if (getScheduledTimes().size()==0) {
		return "No timings for " + getTrainName();
	}
		
	return null;
}
	/**
	 * @return
	 */
	public Calendar getFileDate() {
		return fileDate;
	}

	/**
	 * @return
	 */
	public String getFileName() {
		return fileName;
	}

	/**
	 * @param calendar
	 */
	public void setFileDate(Calendar calendar) {
		fileDate = calendar;
	}

	/**
	 * @param string
	 */
	public void setFileName(String string) {
		fileName = string;
	}
    /**
     * Adds a schedule time to the train.
     * @param scheduledTime
     * @param replace - if true, any existing time for the location will be replaced.
     *                          if false, the existing time will be kept and the new one ignored.
     */
    public void addScheduledTimes(RawScheduleTime scheduledTime, boolean replace) {
        
        for (int i=0; i<getScheduledTimes().size(); i++) {
            RawScheduleTime existing = (RawScheduleTime) getScheduledTimes().get(i);
            if (existing.getLocationName().equals(scheduledTime.getLocationName())) {
                if (replace) {
                    getScheduledTimes().set(i, scheduledTime);
                }
                return;
            }
        }
        
        // not in the list, add it
        getScheduledTimes().add(scheduledTime);
    }

}
