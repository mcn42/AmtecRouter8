package com.amtrak.timetable;

import java.util.*;
/**
 * Insert the type's description here.
 * Creation date: (9/30/2002 10:28:00 PM)
 * @author: 
 */
public class Train extends Object {
	private java.lang.String railroadCompany;
	public java.lang.String trainName = null;
	private boolean monday = false;
	private boolean tuesday = false;
	private boolean wednesday = false;
	private boolean thursday = false;
	private boolean friday = false;
	private boolean saturday = false;
	private boolean sunday = false;
	private final java.util.List runsOn = new ArrayList();
	private final java.util.List doesNotRun = new ArrayList();
	private java.util.Calendar firstRun = null;
	private final java.util.List scheduleTimes = new ArrayList();
	private Calendar fileDate;
	private String fileName;
/**
 * Train constructor comment.
 */
public Train() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:35:54 PM)
 * @return java.util.List
 */
public final java.util.List getDoesNotRun() {
	return doesNotRun;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:36:29 PM)
 * @return java.util.Calendar
 */
public java.util.Calendar getFirstRun() {
	return firstRun;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:28:44 PM)
 * @return java.lang.String
 */
public java.lang.String getRailroadCompany() {
	return railroadCompany;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:35:10 PM)
 * @return java.util.List
 */
public final java.util.List getRunsOn() {
	return runsOn;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:37:53 PM)
 * @return java.util.List
 */
public final java.util.List getScheduleTimes() {
	return scheduleTimes;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:29:03 PM)
 * @return java.lang.String
 */
public java.lang.String getTrainName() {
	return trainName;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:33:27 PM)
 * @return boolean
 */
public boolean isFriday() {
	return friday;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:29:33 PM)
 * @return boolean
 */
public boolean isMonday() {
	return monday;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:33:41 PM)
 * @return boolean
 */
public boolean isSaturday() {
	return saturday;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:33:58 PM)
 * @return boolean
 */
public boolean isSunday() {
	return sunday;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:30:27 PM)
 * @return boolean
 */
public boolean isThursday() {
	return thursday;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:29:56 PM)
 * @return boolean
 */
public boolean isTuesday() {
	return tuesday;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:30:08 PM)
 * @return boolean
 */
public boolean isWednesday() {
	return wednesday;
}
/**
 * Figures out whether a train runs on a given day of the week
 * @return boolean
 * @param dayOfWeek int - the day of week (based upon the Calendar literals
 */
public boolean runsOn(int dayOfWeek) {
	switch (dayOfWeek) {
		case Calendar.SUNDAY:
			return isSunday();
			
		case Calendar.MONDAY:
			return isMonday();
			
		case Calendar.TUESDAY:
			return isTuesday();
			
		case Calendar.WEDNESDAY:
			return isWednesday();
			
		case Calendar.THURSDAY:
			return isThursday();
			
		case Calendar.FRIDAY:
			return isFriday();
			
		case Calendar.SATURDAY:
			return isSaturday();

		default:
			System.out.println("Error - invalid day of the week " + dayOfWeek);
			System.exit(1);
			break;
	}
			
	return false;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:36:29 PM)
 * @param newFirstRun java.util.Calendar
 */
public void setFirstRun(java.util.Calendar newFirstRun) {
	firstRun = newFirstRun;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:33:27 PM)
 * @param newFriday boolean
 */
public void setFriday(boolean newFriday) {
	friday = newFriday;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:29:33 PM)
 * @param newMonday boolean
 */
public void setMonday(boolean newMonday) {
	monday = newMonday;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:28:44 PM)
 * @param newRailroadCompany java.lang.String
 */
public void setRailroadCompany(java.lang.String newRailroadCompany) {
	railroadCompany = newRailroadCompany;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:33:41 PM)
 * @param newSaturday boolean
 */
public void setSaturday(boolean newSaturday) {
	saturday = newSaturday;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:33:58 PM)
 * @param newSunday boolean
 */
public void setSunday(boolean newSunday) {
	sunday = newSunday;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:30:27 PM)
 * @param newThursday boolean
 */
public void setThursday(boolean newThursday) {
	thursday = newThursday;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:29:03 PM)
 * @param newTrainName java.lang.String
 */
public void setTrainName(java.lang.String newTrainName) {
	trainName = newTrainName;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:29:56 PM)
 * @param newTuesday boolean
 */
public void setTuesday(boolean newTuesday) {
	tuesday = newTuesday;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:30:08 PM)
 * @param newWednesday boolean
 */
public void setWednesday(boolean newWednesday) {
	wednesday = newWednesday;
}
/**
 * Override of Object.toString()
 *
 * Creates keyword description of the trian.
 *
 * @return java.lang.String
 */
public String toString() {
	StringBuffer b = new StringBuffer(200);
	
	b.append ("; From ");
	b.append (getFileName());
	b.append("(");
	b.append(TimeTable.DATE_FORMAT.format(getFileDate().getTime()));
	b.append(")\n");

	b.append("NAME=");
	b.append(getTrainName());
	b.append("\n");

	b.append("RRCOMPANY=");
	b.append(getRailroadCompany());
	b.append("\n");

	if (getFirstRun()!=null) {
		b.append("FIRSTRUN=");
		b.append(TimeTable.DATE_FORMAT.format(getFirstRun().getTime()));
		b.append("\n");
	}

	// Standard day array the train runs on.
	b.append("RUNS=");
	b.append(isSunday()?"Y":"N");
	b.append(isMonday()?"Y":"N");
	b.append(isTuesday()?"Y":"N");
	b.append(isWednesday()?"Y":"N");
	b.append(isThursday()?"Y":"N");
	b.append(isFriday()?"Y":"N");
	b.append(isSaturday()?"Y":"N");
	b.append("\n");

	// Days that are different
	for (int i=0; i<getRunsOn().size(); i++) {
		Calendar c = (Calendar) getRunsOn().get(i);
		b.append(TimeTable.DATE_FORMAT.format(c.getTime()));
		b.append("=TRUE\n");
	}
		
	for (int i=0; i<getDoesNotRun().size(); i++) {
		Calendar c = (Calendar) getDoesNotRun().get(i);
		b.append(TimeTable.DATE_FORMAT.format(c.getTime()));
		b.append("=FALSE\n");
	}

	// OSTimes
	for (int i=0; i<getScheduleTimes().size(); i++) {
		b.append(getScheduleTimes().get(i).toString());
	}

	b.append("\n");
	
	return b.toString();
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

}
