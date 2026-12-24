package com.amtrak.timetable;

import java.util.*;
import java.text.*;
/**
 * Insert the type's description here.
 * Creation date: (9/30/2002 10:21:47 PM)
 * @author: 
 */
public class TimeTable {
	/**
	 * @author jhoffmann
	 *
	 * Comparator for the train list.
	 */
	public class CompareByEntryTime implements Comparator {

		public CompareByEntryTime() {
			super();
		}
		
		/**
		 * Get entry time from a train
		 */
		private Calendar getEntryTime(Train t) {

			if (t.getScheduleTimes().size()==0) {
				return null;
			} 
				
			ScheduleTime s = (ScheduleTime) t.getScheduleTimes().get(0);
			return s.getTime();
		}

		/* (non-Javadoc)
		 * @see java.util.Comparator#compare(java.lang.Object, java.lang.Object)
		 */
		public int compare(Object o1, Object o2) {
			Train t1 = (Train) o1;
			Train t2 = (Train) o2;
			
			Calendar entryTime1 = getEntryTime(t1);
			Calendar entryTime2 = getEntryTime(t2);
			if (entryTime1==null) {
				if (entryTime2==null) {
					return 0;
				} else {
					return 1;
				}
			} else if (entryTime2==null) {
				return -1;
			}
			
			if (entryTime1.equals(entryTime2)) {
				return 0;
			} else if (entryTime1.before(entryTime2)) {
				return -1;
			} else {
				return 1;
			}
		}

	}
	private final java.util.List files = new ArrayList();
	public final java.util.List trains = new ArrayList();
	private java.util.Calendar timetableDate = null;
	private java.lang.String description = null;
	public final static transient java.text.DateFormat DATE_FORMAT = new SimpleDateFormat("MM/dd/yyyy");;
	public final static transient java.text.DateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm");;
/**
 * TimeTable constructor comment.
 */
public TimeTable() {
	super();
}
/**
 * Creates a file header (comments including
 * date file created and timetable files used in the creation.
 *
 * @return java.lang.String - the header.
 */
private String createFileHeader() {
    StringBuffer b = new StringBuffer(200);
    b.append(";\n" + "; PIFTSCH\n" + ";    Updated ");
    
    Calendar now = Calendar.getInstance();
    b.append(DATE_FORMAT.format(now.getTime()));
    b.append(" ");
    b.append(TIME_FORMAT.format(now.getTime()));
    b.append("\n");

    
    b.append(";\n"
                + "; Train schedule PIF file.  \n"
                + ";\n"
                + "; Created from the files provided by the 3 rd Floor.  This data is\n"
                + "; then manipulated to create a more PSCC Software friendly schedule file -\n"
                + "; this file. There can be multiple PIFTSCH files - one for each timetable.\n"
                + ";\n");
    
    if (getFiles().size()>0) {
	    b.append("; This file was created from:\n");
    	for(int i=0; i<getFiles().size(); i++) {
	    	b.append(";   " + getFiles().get(i).toString() + "\n");
    	}
    }
    
    return b.toString();
}
/**
 * Creates the timetable section
 * @return java.lang.String
 */
private String createTimetableSection() {
    StringBuffer b = new StringBuffer(100);
    b.append(
        "\n"
            + ";\n"
            + "; SCHEDULE\n"
            + ";\n"
            + "; This section lists the basic information about the schedule\n"
            + ";\n"
            + "[SCHEDULE]\n");

    b.append("NAME=");
    if (getDescription() != null) {
        b.append(getDescription());
    } else {
        b.append("Unknown");
    }
    b.append("\n");

    b.append("EFFECTIVEDATE=");
    if (getTimetableDate() != null) {
        b.append(DATE_FORMAT.format(getTimetableDate().getTime()));
    } else {
        b.append(DATE_FORMAT.format(Calendar.getInstance().getTime()));
    }
    b.append("\n");

    return b.toString();
}
/**
 * Creates the train list section ([Trains])
 *
 * @return java.lang.String
 */
private String createTrainListSection() {
    StringBuffer b = new StringBuffer(200);
    b.append(
        "\n"+ "; TRAINS\n"
            + ";\n"
            + "; This section lists all of the trains in the schedule.  \n"
            + "; Each entry is identified by the company (eg AMTRAK),\n"
            + "; the train run number (eg 102), and an occurrance, to\n"
            + "; allow multiple schedules for the same train.  These\n"
            + "; are separated by a . - so that an entry for Amtrak\n"
            + "; train number 102 looks like Train=Amtrak.102.1\n"
            + ";\n"
            + "\n"
            + "[TRAINS]\n");

    for (int i = 0; i < getTrains().size(); i++) {
        Train t = (Train) getTrains().get(i);
        b.append("TRAIN=");
        b.append(t.getRailroadCompany());
        b.append(".");
        b.append(t.getTrainName());
        b.append(".");
        b.append(i);
        b.append("\n");
    }
    return b.toString();
}
/**
 * Creates the train sections.
 *
 * @return java.lang.String
 */
private String createTrainSections() {
	StringBuffer b = new StringBuffer(1000);

	// section header
	b.append("\n;\n" +
"; Each of the following sections lists information for a specific train\n" +
";\n" +
"; Keywords:\n" +
";    NAME = <name>\n" +
";           the name of the train.\n" +
";    RRCOMPANY = <rrcompany>\n" +
";           the railroad company\n" +
";    FIRSTRUN = <first run date>\n" +
";           the first run date in the timetable.\n" +
";    RUNS = <day array>\n" +
";		   the days of the week the train runs on, starting with\n" +
";           Sunday.  A \"Y\" in the appropriate column indicates that\n" +
";           the train runs on the corresponding day, an \"N\" means\n" +
";           that it does not.  Sunday is entry 0, Saturday entry 6.\n" +
";    <date> = true | false\n" +
";          specifies a date that train either runs or does not\n" +
";           run, overriding the information in Runs.  If the value = \"true\",\n" +
";           then the train runs on that date.  If the value = \"false\", \n" +
";           the train does not run on the date.\n" +
";	 <name> = <time>,<offset>,<track>\n" +
";		   specifies an OSLocation (<name>), the scheduled time <time> in the\n" +
";           format HH:MM (24hr clock), and the offset in days between the scheduled\n" +
";           time and the rundate, for trains that start off-territory in the previous\n" +
";           date, followed by the scheduled track\n" +
";\n");

	// sections
	for (int i=0; i<getTrains().size(); i++) {
		Train t = (Train)getTrains().get(i);
		
		b.append("[");
		b.append(t.getRailroadCompany());
		b.append(".");
		b.append(t.getTrainName());
		b.append(".");
		b.append(i);
		b.append("]\n");

		b.append(t.toString());

	}

	return b.toString();
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:27:04 PM)
 * @return java.lang.String
 */
public java.lang.String getDescription() {
	return description;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:24:49 PM)
 * @return java.util.List
 */
public final java.util.List getFiles() {
	return files;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:26:20 PM)
 * @return java.util.Calendar
 */
public java.util.Calendar getTimetableDate() {
	return timetableDate;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:25:13 PM)
 * @return java.util.List
 */
public final java.util.List getTrains() {
	return trains;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:27:04 PM)
 * @param newDescription java.lang.String
 */
public void setDescription(java.lang.String newDescription) {
	description = newDescription;
}
/**
 * Insert the method's description here.
 * Creation date: (9/30/2002 10:26:20 PM)
 * @param newTimetableDate java.util.Calendar
 */
public void setTimetableDate(java.util.Calendar newTimetableDate) {
	timetableDate = newTimetableDate;
}
/**
 * Override of Object.toString() method.
 *
 * Formats a pif file.
 *
 * @return java.lang.String
 */
public String toString() {
	// sort the file by entry times
	Comparator c = new CompareByEntryTime();
	Collections.sort(getTrains(), c);
	
	StringBuffer b = new StringBuffer(10000);
	b.append(createFileHeader());
	b.append(createTimetableSection());
	b.append(createTrainListSection());
	b.append(createTrainSections());
	return b.toString();
}
}
