/***
 * 01/11/2022 BB  UN-2495 update to log4j2
 **/
package com.amtrak.util;

import java.io.*;
import java.text.*; 
import java.util.*;
import org.apache.logging.log4j.*;
/**
 * Creation date: (11/02/2000 4:03:41 PM)
 * @author: R. Ploeg
 */
public final class StringUtil {
	private static StringUtil myStringUtil = null;
	private static SimpleDateFormat dashedFormatter = new SimpleDateFormat("yyyy-MM-dd");
	private final static SimpleDateFormat TIMESTAMP_FORMATTER = 
		new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
	private final static SimpleDateFormat DATE_STRING_FORMATTER = 
		new SimpleDateFormat("yyyyMMdd");
	private final static SimpleDateFormat TIME_STRING_FORMATTER = 
		new SimpleDateFormat("HH:mm:ss");
	private final static SimpleDateFormat DATE_TIME_STRING_FORMATTER = 
		new SimpleDateFormat("yyyyMMdd HH:mm:ss");
	public static final char BLANK_CHAR = ' ';
	public static final byte BLANK_BYTE = (byte) BLANK_CHAR;
	private static transient Logger logger = LogManager.getLogger(StringUtil.class.getName());
/**
 * TSUtil constructor comment.
 */
private StringUtil() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:06:51 PM)
 * @return byte[]
 * @param len int
 */
public static byte[] blankBytes(int len) throws IllegalArgumentException {
	return initializedBytes(BLANK_BYTE, len);
}
/**
 * Creation date: (4/4/2001 1:10:47 PM)
 * 
 * @return java.lang.String
 * @param param java.sql.Timestamp
 */
public static String calendarToDashedString(Calendar cal) {
	Date date = new Date(cal.getTime().getTime());
	return dashedFormatter.format(date).toString();
}
/**
 * Converts a calendar to a date string in the format YYYYMMDD (eg, August 7, 1954
 * is converted to "19540807".
 * @return java.lang.String
 * @param c java.util.Calendar
 */
public static String calendarToDateString(Calendar c) {
	
	return DATE_STRING_FORMATTER.format(c.getTime());
	
}
/**
 * Converts a calendar to a date and time string in the format YYYYMMDD HHMMSS 
 * (eg, August 7, 1954 11:10:09pm is converted to "19540807 231009".
 * @return java.lang.String
 * @param c java.util.Calendar
 */
public static String calendarToDateTimeString(Calendar c) {
	
	return DATE_TIME_STRING_FORMATTER.format(c.getTime());
	
}
/**
 * Creation date: (4/4/2001 1:10:47 PM)
 * 
 * @return java.lang.String
 * @param param java.sql.Timestamp
 */
public static String calendarToString(Calendar cal) {
	return calendarToString(cal, DateFormat.SHORT);
}
/**
 * Creation date: (4/4/2001 1:10:47 PM)
 * 
 * @return java.lang.String
 * @param param java.sql.Timestamp
 */
public static String calendarToString(Calendar cal, int dateFormat) {
	DateFormat format = DateFormat.getDateInstance(dateFormat);
	Date ts = new Date(cal.getTime().getTime());
	return format.format(ts);
}
/**
 * Converts a calendar to a time string in the format HHMMSS (eg, 10:11:12PM 
 * is converted to "221112".
 * @return java.lang.String
 * @param c java.util.Calendar
 */
public static String calendarToTimeString(Calendar c) {
	
	return TIME_STRING_FORMATTER.format(c.getTime());
	
}
/**
 * Converts a date to a string in the format YearMnDyHrMnSdMil - usefull for
 * unique file names.
 *
 * @return java.lang.String
 * @param inDate java.util.Date
 */
public static Date dateFromYYYYMMDDHHMMSSMMM(String s) {
	SimpleDateFormat df = new SimpleDateFormat("yyyyMMddHHmmssSSS");
	Date d = null;
	try {
		d = df.parse(s);
	}
	catch (ParseException pe) {
		logger.error("Error parsing date: " + pe.getMessage(), pe);
		throw new IllegalArgumentException("Unable to parse date " + s + ": expecting format 19991231115959999");
	}
		
	return d;
}
/**
 * Insert the method's description here.
 * Creation date: (7/5/2001 8:39:46 AM)
 * @return java.lang.String
 * @param inDate java.util.Date
 */
public static String dateToHHMM(Date inTS) {
	Calendar c = Calendar.getInstance();
	c.clear();
	c.setTime(inTS);
	String str = zeroPaddedInt(c.get(Calendar.HOUR_OF_DAY),2) + 
				 zeroPaddedInt(c.get(Calendar.MINUTE),2);
	return str;
}
/**
 * Insert the method's description here.
 * Creation date: (7/5/2001 8:39:46 AM)
 * @return java.lang.String
 * @param inDate java.util.Date
 */
public static String dateToHHMMColon(Date inTS) {
	Calendar c = Calendar.getInstance();
	c.clear();
	c.setTime(inTS);
	String str = zeroPaddedInt(c.get(Calendar.HOUR_OF_DAY),2) + ":" +
				 zeroPaddedInt(c.get(Calendar.MINUTE),2);
	return str;
}
/**
 * Insert the method's description here.
 * Creation date: (7/5/2001 8:39:46 AM)
 * @return java.lang.String
 * @param inDate java.util.Date
 */
public static String dateToMMDD(Date inTS) {
	Calendar c = Calendar.getInstance();
	c.clear();
	c.setTime(inTS);
	String str = zeroPaddedInt(c.get(Calendar.MONTH)+1,2) + 
				 zeroPaddedInt(c.get(Calendar.DAY_OF_MONTH),2);
	return str;
}
/**
 * Insert the method's description here.
 * Creation date: (7/5/2001 8:39:46 AM)
 * @return java.lang.String
 * @param inDate java.util.Date
 */
public static String dateToYYYYMMDD(Date inTS) {
	Calendar c = Calendar.getInstance();
	c.clear();
	c.setTime(inTS);
	String str = String.valueOf(c.get(Calendar.YEAR)) + 
				 zeroPaddedInt(c.get(Calendar.MONTH)+1,2) + 
				 zeroPaddedInt(c.get(Calendar.DAY_OF_MONTH),2);
	return str;
}
/**
 * Converts the current time to a string in the format YearMnDyHrMnSdMil - usefull for
 * unique file names.
 *
 * @return java.lang.String
 */
public static String dateToYYYYMMDDHHMMSSMMM() {
	return dateToYYYYMMDDHHMMSSMMM(new Date());
}
/**
 * Converts a date to a string in the format YearMnDyHrMnSdMil - usefull for
 * unique file names.
 *
 * @return java.lang.String
 * @param inDate java.util.Date
 */
public static String dateToYYYYMMDDHHMMSSMMM(Date inTS) {
	SimpleDateFormat df = new SimpleDateFormat("yyyyMMddHHmmssSSS");
	return df.format(inTS);
}
/**
 * Insert the method's description here.
 * Creation date: (7/5/2001 8:39:46 AM)
 * @return java.lang.String
 * @param inDate java.util.Date
 */
public static String dateToYYYYMMDDSlashes(Date inTS) {
	Calendar c = Calendar.getInstance();
	c.clear();
	c.setTime(inTS);
	String str = String.valueOf(c.get(Calendar.YEAR)) + "/" +
				 zeroPaddedInt(c.get(Calendar.MONTH)+1,2) + "/" +
				 zeroPaddedInt(c.get(Calendar.DAY_OF_MONTH),2);
	return str;
}
/**
 * Converts the String (which should have been created by serializeToString()
 * back to its original form.
 * @return java.lang.Object - the deserialized object
 * @param serializedObject java.lang.String - the object in ascii serialized format.
 */
public static Object deserializeFromString(String serializedObject) throws IOException, ClassNotFoundException {
	ByteArrayInputStream bais = new ByteArrayInputStream(serializedObject.getBytes());
	ObjectInputStream ois = new ObjectInputStream(new HexInputStream(bais));
	return ois.readObject();
}
/**
 * Converts a String timestamp to a calendar (date & time)
 * 
 * @return java.lang.String - the converted string
 * @param cal - the calendar to be converted.
 */
public static Calendar fromStringTimestamp(String s) {

	try {
		Calendar c = Calendar.getInstance();
		c.setTime(TIMESTAMP_FORMATTER.parse(s));
		return c;
	}
	catch (ParseException pe) {
		logger.error("Error parsing time: " + s + " - " + pe.getMessage(), pe);
		return Calendar.getInstance();
	}
	
}
/**
 * Insert the method's description here.
 * Creation date: (11/02/2000 4:06:42 PM)
 * @return com.cmr.util.StringUtil
 */
public static StringUtil getStringUtil() {
	if (myStringUtil == null) {
		// prevent being invoked by another thread while executing the constructor
		synchronized( StringUtil.class ) {
			if (myStringUtil == null) { 
				myStringUtil = new StringUtil();
			}
		}
	}
	return myStringUtil;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:09:45 PM)
 * @return byte[]
 * @param initValue byte
 * @param len int
 */
public static byte[] initializedBytes(byte initValue, int len) throws IllegalArgumentException {
	if (len < 1) {
		throw new IllegalArgumentException ("Invalid length: " + len);
	}
	byte[] bytes = new byte[len];
	for (int i=0; i<len; i++) {
		bytes[i] = initValue;
	}
	return bytes;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:09:45 PM)
 * @return byte[]
 * @param initChar char
 * @param len int
 */
public static byte[] initializedBytes(char initChar, int len) throws IllegalArgumentException {
	if (len < 1) {
		throw new IllegalArgumentException ("Invalid length: " + len);
	}
	byte initByte = (byte) initChar;
	byte[] bytes = new byte[len];
	for (int i=0; i<len; i++) {
		bytes[i] = initByte;
	}
	return bytes;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:09:45 PM)
 * @return byte[]
 * @param initValue int
 * @param len int
 */
public static byte[] initializedBytes(int initValue, int len) throws IllegalArgumentException {
	if (len < 1) {
		throw new IllegalArgumentException ("Invalid length: " + len);
	}
	byte initByte = (byte) initValue;
	byte[] bytes = new byte[len];
	for (int i=0; i<len; i++) {
		bytes[i] = initByte;
	}
	return bytes;
}
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 * @param inString java.lang.String
 * @param len int
 */
public static String leftPaddedString(String inString, int len) {
	StringBuffer sb = new StringBuffer();
	if (inString == null) {
		for (int i=sb.length();i<len;i++) {
			sb.append(' ');
		}
	}
	else {
		if (inString.length() >= len) {
			sb.append(inString.substring(0,len));
		}
		else {
			for (int i=inString.length();i<len;i++) {
				sb.append(' ');
			}
			sb.append(inString);
		}
	}
	return sb.toString();
}
/**
 * This method was created in VisualAge.
 * @return boolean
 * @param s java.lang.String
 * @param pattern java.lang.String
 */
public static boolean matchesPattern(String s, String pattern) {
	// pattern specifiers
	//      A - alphabetic
	//		N - numeric
	//		  - blank
	if (s.length() != pattern.length()) {
		return false;
	}
	for (int i=0; i<pattern.length(); i++) {
		if (pattern.charAt(i) == 'N') {
			if ((s.charAt(i) < '0') || (s.charAt(i) > '9')) {
				return false;
			}
		}
		else if (pattern.charAt(i) == 'A') {
			if ((s.charAt(i) < 'A') || (s.charAt(i) > 'Z')) {
				return false;
			}
		}
		else if (pattern.charAt(i) == ' ') {
			if (s.charAt(i) != ' ') {
				return false;
			}
		}
	}
	return true;
}
/**
 * Returns a string that is guaranteed to be non-null and non-empty.
 * If the source is null or empty, a string with a single character
 * is returned.  Otherwise, the source is returned.
 *
 * Note:  apparently printing (actually drawing) a label with an
 * empty string can cause an illegal argument exception in VAJ 3.5.
 * This is usefull for table models to insure that there are no empty
 * strings.
 *
 * @return java.lang.String
 * @param source java.lang.String
 */
public final static String nonEmptyString(String source) {

	if ((source==null) || (source.length()==0)) {
		return " ";
	} else {
		return source;
	}

}
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 * @param number int
 * @param len int
 */
public static String rightJustifiedInt (char fillChar, int number, int len) {
	StringBuffer sb = new StringBuffer();
	String s = Integer.toString(number);
	int diff = len - s.length();
	if (diff < 0) {
		// too long
		for (int i=0;i<len;i++) sb.append('*');
	}
	else {
		// blank fill	
		for (int i=0;i<diff;i++) sb.append(fillChar);
		// append number
		sb.append(number);
	}
	return sb.toString();
}
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 * @param number int
 * @param len int
 */
public static String rightJustifiedInt (int number, int len) {
	StringBuffer sb = new StringBuffer();
	String s = Integer.toString(number);
	int diff = len - s.length();
	if (diff < 0) {
		// too long
		for (int i=0;i<len;i++) sb.append('*');
	}
	else {
		// blank fill	
		for (int i=0;i<diff;i++) sb.append(' ');
		// append number
		sb.append(number);
	}
	return sb.toString();
}
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 * @param inString java.lang.String
 * @param len int
 */
public static String rightPaddedString(String inString, int len) {
	StringBuffer sb = new StringBuffer();
	if (inString == null) {
		for (int i=sb.length();i<len;i++) {
			sb.append(' ');
		}
	}
	else {
		if (inString.length() >= len) {
			sb.append(inString.substring(0,len));
		}
		else {
			sb.append(inString);
			for (int i=sb.length();i<len;i++) {
				sb.append(' ');
			}
		}
	}
	return sb.toString();
}
/**
 * Serializes the passed object
 * @return java.lang.String
 */
public static String serializeToString(Serializable object) throws IOException {

	ByteArrayOutputStream baos = new ByteArrayOutputStream();
	ObjectOutputStream oos = new ObjectOutputStream(new HexOutputStream(baos));
	oos.writeObject(object);

	return new String(baos.toByteArray());
}
/**
 * Creation date: (02/01/2001 11:18:48 AM)
 * @return java.lang.String
 * @param o java.lang.Object
 */
public static String shortClassName(Object o) {
	// parse class name and return the last token as the short name for the class
	return shortClassName(o.getClass().getName());

}
/**
 * Creation date: (02/01/2001 11:18:48 AM)
 * @return java.lang.String
 * @param o java.lang.Object
 */
public static String shortClassName(String className) {
	// parse class name and return the last token as the short name for the class
	String shortName = null;
	StringTokenizer st = new StringTokenizer(className, ".");
	while (st.hasMoreTokens()) {
		shortName = st.nextToken();
	}
	return shortName;
}
/**
 * Convert a string to a target byte array, padding with blanks if necessary.
 * Creation date: (9/19/2002 11:38:29 AM)
 * @param fromString java.lang.String
 * @param len int 
 * @exception java.lang.IllegalArgumentException - thrown if the target byte array 
 *                                                 is null or the source string is too long.
 */
public static byte[] stringToBytesPadded(String fromString, int len) throws java.lang.IllegalArgumentException {
	return stringToBytesPadded(fromString, len, BLANK_CHAR, true);  // truncate by default
}
/**
 * Convert a string to a target byte array, padding with blanks if necessary.
 * Creation date: (9/19/2002 11:38:29 AM)
 * @param fromString java.lang.String
 * @param len int 
 * @exception java.lang.IllegalArgumentException - thrown if the target byte array is null
 *                                                 or the source string is too long and truncation not requested.
 */
public static byte[] stringToBytesPadded(String fromString, int len, char fillChar, boolean truncate) throws java.lang.IllegalArgumentException {
	if (len < 1) {
		throw new IllegalArgumentException("Target byte array length must not greater than 0");
	}
	if (fromString == null) {
		fromString = "";
	}
	String s = fromString.trim();
	int diffLen = len - s.length();
	if (diffLen < 0) {
		if (truncate) {
			s = s.substring(0, len);
		}
		else {
			throw new IllegalArgumentException("String length " + s.length() + " exceeds byte array size " + len + ": " + s);
		}
	}
	else if (diffLen > 0) {
		StringBuffer sb = new StringBuffer(s);
		for (int i=0; i<diffLen; i++) {
			sb.append(fillChar);
		}
		s = sb.toString();
	}
	return s.getBytes();
}
/**
 * Converts a string (created by calendarToString()) to a calendar.
 * @return java.util.Calendar - the converted Calendar
 * @param stringCal java.lang.String - the string
 */
public static Calendar stringToCalendar(String stringCal) {
	return null;
}
/**
 * Converts a string date (format "YYYYMMDD" to a calendar.
 * @return java.util.Calendar
 * @param s java.lang.String
 */
public static Calendar stringToDateCalendar(String s) {
	Calendar c = Calendar.getInstance();
	c.clear();
	try {
		c.setTime(DATE_STRING_FORMATTER.parse(s));
	} catch (Exception e) {
		logger.error("Unable to parse '" + s + "' into a date (expecting YYYYMMDD", e);
		return null;
	}
	return c;
}
/**
 * Converts a string date and time (format "YYYYMMDD HHMMSS" to a calendar.
 * @return java.util.Calendar
 * @param s java.lang.String
 */
public static Calendar stringToDateTimeCalendar(String s) {
	Calendar c = Calendar.getInstance();
	c.clear();
	try {
		c.setTime(DATE_TIME_STRING_FORMATTER.parse(s));
	} catch (Exception e) {
		logger.error("Unable to parse '" + s + "' into a date and time (expecting YYYYMMDD HHMMSS", e);
		return null;
	}
	return c;
}
/**
 * Converts a string time (format "HHMMSS" to a calendar.
 * @return java.util.Calendar
 * @param s java.lang.String
 */
public static Calendar stringToTimeCalendar(String s) {
	Calendar c = Calendar.getInstance();
	c.clear();
	try {
		c.setTime(TIME_STRING_FORMATTER.parse(s));
	} catch (Exception e) {
		logger.error("Unable to parse '" + s + "' into a time (expecting HHMMSS", e);
		return null;
	}
	return c;
}
/**
 * Creation date: (4/4/2001 1:10:47 PM)
 * 
 * @return java.lang.String
 * @param param java.sql.Timestamp
 */
public static String timestampToString(java.sql.Timestamp ts) {
	DateFormat format = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);
	return format.format(ts);
}
/**
 * Converts a calendar to a string timestamp (date & time)
 * 
 * @return java.lang.String - the converted string
 * @param cal - the calendar to be converted.
 */
public static String toStringTimestamp(Calendar cal) {
	String s = TIMESTAMP_FORMATTER.format(cal.getTime());
	return s;
}
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 * @param number int
 * @param len int
 */
public static String zeroPaddedInt (int number, int len) {
	StringBuffer sb = new StringBuffer();
	String s = Integer.toString(number);
	int diff = len - s.length();
	if (diff < 0) {
		// too long
		for (int i=0;i<len;i++) sb.append('*');
	}
	else {
		// zero fill	
		for (int i=0;i<diff;i++) sb.append('0');
		// append number
		sb.append(number);
	}
	return sb.toString();
}
}
