package com.amtrak.util;

import java.util.*;
import java.text.*;
import java.sql.Timestamp;
/**
 * Creation date: (3/30/2001 9:52:06 AM)
 */
public class TSUtil {
	public final static int JAN = 1;
	public final static int FEB = 2;
	public final static int MAR = 3;
	public final static int APR = 4;
	public final static int MAY = 5;
	public final static int JUN = 6;
	public final static int JUL = 7;
	public final static int AUG = 8;
	public final static int SEP = 9;
	public final static int OCT = 10;
	public final static int NOV = 11;
	public final static int DEC = 12;
/**
 * TSUtil constructor comment.
 */
public TSUtil() {
	super();
}
/**
 * Creates a timestamp at the current date and time.
 * @return java.sql.Timestamp
 */
public static final Timestamp createTimestamp() {
	return createTimestamp(Calendar.getInstance());
}
/**
 * Creates a timestamp at the specified date and time
 * @param year - the year (ex: 2001)
 * @param month - the month (ex: 0 - for January) << 0 relative
 * @param day - the day of the month (ex: 1, the 1st) << 1 relative
 * @return java.sql.Timestamp
 */
public static final Timestamp createTimestamp(int year, int month, int day) {
	return createTimestamp(year, month, day, 0, 0, 0);
}
/**
 * Creates a timestamp at the specified date and time
 * @param year - the year (ex: 2001)
 * @param month - the month (ex: 0 - for January) << 0 relative
 * @param day - the day of the month (ex: 1, the 1st) << 1 relative
 * @param hour - the hour of the day
 * @param minute - the minute of day
 * @return java.sql.Timestamp
 */
public static final Timestamp createTimestamp(int year, int month, int day, int hour, int minute) {
	return createTimestamp(year, month, day, hour, minute, 0);
}
/**
 * Creates a timestamp at the specified date and time
 * @param year - the year (ex: 2001)
 * @param month - the month (ex: 0 - for January) << 0 relative
 * @param day - the day of the month (ex: 1, the 1st) << 1 relative
 * @param hour - the hour of day (0-23)
 * @param minute - the minue (0-59)
 * @return java.sql.Timestamp
 */
public static final Timestamp createTimestamp(int year, int month, int day, int hour, int minute, int second) {
	Calendar c = Calendar.getInstance();
	c.clear();
	c.set(Calendar.YEAR, year);
	c.set(Calendar.MONTH, month-1);
	c.set(Calendar.DAY_OF_MONTH, day);
	c.set(Calendar.HOUR_OF_DAY, hour);
	c.set(Calendar.MINUTE, minute);
	c.set(Calendar.SECOND, second);
	c.set(Calendar.MILLISECOND, 0);
	
	return createTimestamp(c);
}
/**
 * Creates a timestamp based upon the calendar
 * @param calendar - the calendar with the time in it.
 * @return java.sql.Timestamp
 */
public static final Timestamp createTimestamp(Calendar c) {
	return new Timestamp(c.getTime().getTime());
}
/**
 * Creation date: (3/30/2001 9:53:46 AM)
 * 
 * @return java.util.Date
 * @param indate java.util.Date
 */
public static final Date dateOnlyDate(Date inDate) {
	
	Calendar cInDate = Calendar.getInstance();
	cInDate.clear();
	cInDate.setTime(inDate);

	Calendar cDate = Calendar.getInstance();
	cDate.clear();
	cDate.set(cInDate.get(Calendar.YEAR), cInDate.get(Calendar.MONTH), cInDate.get(Calendar.DATE), 0, 0, 0);

	return (cDate.getTime());
}
/**
 * Creation date: (3/30/2001 9:53:46 AM)
 * 
 * @return java.util.Date
 * @param indate java.util.Date
 */
public static final java.sql.Timestamp dateOnlySQLTimestamp(Date inDate) {
	return (new java.sql.Timestamp(TSUtil.dateOnlyDate(inDate).getTime()));
}
/**
 * Creation date: (3/26/2001 3:01:50 PM)
 * 
 * @param date java.lang.String
 */
public static final Calendar dateStringToCalendar(String dateString) {
	try {
		DateFormat dateFormat = DateFormat.getDateInstance(DateFormat.SHORT);
		Calendar cal = Calendar.getInstance();
		cal.clear();
		cal.setTime(dateFormat.parse(dateString));
		return cal;
	}
	catch (ParseException e) {
		return null;
	}
}
/**
 * Calculates the difference in minutes for two events, rounding
 * @return int
 * @param start java.util.Calendar - start time
 * @param end java.util.Calendar - end time.
 */
public static int diffInMinutes(Calendar start, Calendar end) {

	return Math.round(((float)diffInSeconds(start, end)) / 60f);

	// return (diffInSeconds(start, end) + 30) / 60;


}
/**
 * Calculates the difference in seconds for two events, rounding
 * @return int
 * @param start java.util.Calendar - start time
 * @param end java.util.Calendar - end time.
 */
public static int diffInSeconds(Calendar start, Calendar end) {
	long seconds = (end.getTime().getTime() - start.getTime().getTime()) / 1000;
	return (int) seconds;
}
/**
 * Insert the method's description here.
 * Creation date: (5/17/2001 1:01:24 PM)
 * @return java.lang.String
 * @param cal java.util.Calendar
 */
public static String getWeekDayName(Calendar cal) {
	if (cal == null) {
		return "DATE IS NULL";
	}
	int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
	switch (dayOfWeek) {
		case 1: return "SUNDAY";
		case 2: return "MONDAY";
		case 3: return "TUESDAY";
		case 4: return "WEDNESDAY";
		case 5: return "THURSDAY";
		case 6: return "FRIDAY";
		case 7: return "SATURDAY";
	}
	return "UNKNOWN WEEKDAY " + String.valueOf(dayOfWeek);
}
/**
 * Checks to see if this time is ambiguous during the fallback adjustment
 * for daylight savings time.
 *
 * When DST is being adjusted during the fall, there are two times at 1:00am,
 * two times at 1:01am, and so on to 1:59am.  This function returns true
 * if the time is during one of these periods.
 *
 * @return boolean - true: time may be ambiguous.
 *                   false: time may not be ambiguous.
 *
 * @param c java.util.Calendar
 */
public static boolean isAfterDST(Calendar c) {


	TimeZone tz = TimeZone.getTimeZone("EST");
	
	Calendar work = (Calendar) c.clone();
	work.set(Calendar.HOUR_OF_DAY, 0);
	work.set(Calendar.MINUTE, 0);
	work.set(Calendar.SECOND, 0);
	work.set(Calendar.MILLISECOND, 0);

	if (tz.inDaylightTime(work.getTime())) {
		work.add(Calendar.HOUR_OF_DAY, 3);
		if (!tz.inDaylightTime(work.getTime())) {
			work.add(Calendar.HOUR_OF_DAY, -2);
			if (!work.after(c)) {
				return true;
			}
		}
	}

	return false;
				
}
/**
 * Creation date: (3/26/2001 3:01:50 PM)
 * 
 * @param date java.lang.String
 */
public static final Calendar stringToCalendar(String dateString) {
	return stringToCalendar(dateString, DateFormat.SHORT);
}
/**
 * Creation date: (3/26/2001 3:01:50 PM)
 * 
 * @param date java.lang.String
 */
public static final Calendar stringToCalendar(String dateString, int format) {
	try {
		DateFormat dateFormat = DateFormat.getDateInstance(format);
		Calendar cal = Calendar.getInstance();
		cal.clear();
		cal.setTime(dateFormat.parse(dateString));
		return cal;
	}
	catch (ParseException e) {
		return null;
	}
}

/**
 * Extracts the month number (1 relative) from a calendar
 * @param c - the calendar object
 * @return int - the month number (January=1)
 * @author jhoffmann
 *
 */
public static final int getMonthNumber(Calendar c) {
	return c.get(Calendar.MONTH)+1;
}

/**
 * Sets the month number (1 relative in the calendar object
 * @param c the calendar to be updated.
 * @param month the one relative month number (January=1)
 * @author jhoffmann
 * @return the passed calendar object
 */
public static final Calendar setMonthNumber(Calendar c, int month) {
	c.set(Calendar.MONTH, month+1);
	return c;
}
}
