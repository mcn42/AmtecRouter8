package com.amtrak.timetable;

import java.util.*;
/**
 * RawTimeTable represents a timetable with data parsed from one more of the
 * files sent from the third floor.  The timetable is received from the scheduling
 * program as an ascii table, with tab-deliminated fields.  The first field in
 * the line is the line type, the remaining fields are dependent on the type
 * of line.
 *
 * The types of lines are:
 *    PIF   File header, containing schedule creation information                               
 *    THD   Train header, containing Train name, Train Division, Days of week           
 *    TDT   Unused                                            
 *    TSP   Station timing point.               
 *    TMV   Interlocking timing point
 *    TRF   Unused                                           
 *    NTE   End of train                     
 *    PIT   Last record in file
 *
 * @author: John Hoffmann
 */
public class RawTimeTable {
	private java.lang.String timetableName = null;
	private Calendar timetableDate = null;
	private final java.util.List trains = new ArrayList(1000);
	public final java.util.List filenames = new ArrayList(5);

/**
 * RawTrainData constructor comment.
 */
public RawTimeTable() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (9/21/2002 3:28:54 PM)
 * @return java.util.List
 */
public final java.util.List getFilenames() {
	return filenames;
}
/**
 * Insert the method's description here.
 * Creation date: (9/21/2002 3:26:57 PM)
 * @return java.lang.String
 */
public Calendar getTimetableDate() {
	return timetableDate;
}
/**
 * Insert the method's description here.
 * Creation date: (9/21/2002 3:24:58 PM)
 * @return java.lang.String
 */
public java.lang.String getTimetableName() {
	return timetableName;
}
/**
 * Insert the method's description here.
 * Creation date: (9/21/2002 3:27:59 PM)
 * @return java.util.List
 */
public final java.util.List getTrains() {
	return trains;
}
/**
 * Insert the method's description here.
 * Creation date: (9/21/2002 3:26:57 PM)
 * @param newTimetableDate java.lang.String
 */
public void setTimetableDate(Calendar newTimetableDate) {
	timetableDate = newTimetableDate;
}
/**
 * Insert the method's description here.
 * Creation date: (9/21/2002 3:24:58 PM)
 * @param newTimetableName java.lang.String
 */
public void setTimetableName(java.lang.String newTimetableName) {
	timetableName = newTimetableName;
}
/**
 * Validates this object for completeness.
 *
 * @return - not null, a descriptive error message.
 *           null, no errors.
 */
protected String validate() {

	if (getFilenames().size()==0) {
		return("No files processed");
	}
	
	if (getTrains().size()==0) {
		return("No trains found");
		
	}
	
	if (getTimetableDate()==null) {
		return("Effective date for timetable not found");
		
	}
	
	if (getTimetableName()==null) {
		return("Timetable name not found");
		
	} 
	
	return null;	
	
}
}
