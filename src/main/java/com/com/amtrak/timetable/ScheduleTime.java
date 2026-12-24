package com.amtrak.timetable;

/**
 * Insert the type's description here.
 * Creation date: (9/30/2002 10:38:42 PM)
 * @author: 
 */
public class ScheduleTime  {
	private java.util.Calendar time = null;
	private java.lang.String location = null;
	private int daysBack = 0;
	private String track = "";
	
/**
 * OSTime constructor comment.
 */
public ScheduleTime() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:41:16 PM)
 * @return int
 */
public int getDaysBack() {
	return daysBack;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:40:15 PM)
 * @return java.lang.String
 */
public java.lang.String getLocation() {
	return location;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:39:55 PM)
 * @return java.util.Calendar
 */
public java.util.Calendar getTime() {
	return time;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:41:16 PM)
 * @param newDaysBack int
 */
public void setDaysBack(int newDaysBack) {
	daysBack = newDaysBack;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:40:15 PM)
 * @param newLocation java.lang.String
 */
public void setLocation(java.lang.String newLocation) {
	location = newLocation;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:39:55 PM)
 * @param newTime java.util.Calendar
 */
public void setTime(java.util.Calendar newTime) {
	time = newTime;
}
/**
 * Override of the object toString() method.
 *
 * Formats the ostime in the format
 *   location=time,offset
 *
 * where
 *   location is the OS location
 *   time is the scheduled time (HH:MM)
 *   offset is the number of days the train has run since starting, to handle
 *   trains that run over midnight.
 *
 * @return java.lang.String
 */
public String toString() {
	StringBuffer b = new StringBuffer();
	b.append(getLocation().toUpperCase());
	b.append("=");
	b.append(TimeTable.TIME_FORMAT.format(getTime().getTime()));
	b.append(",");
	b.append(getDaysBack());
	b.append(",");
	b.append(getTrack());
	b.append("\n");
	return b.toString();
}
    /**
     * Returns the track.  May be null
     * @return Returns the track.
     */
    public String getTrack() {
        return track;
    }
    /**
     * Sets the track.  May be null.
     * @param track The track to set.
     */
    public void setTrack(String track) {
        this.track = track;
    }
}
