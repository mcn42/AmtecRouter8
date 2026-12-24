package com.amtrak.timetable;

import java.text.*;
import java.util.*;
import java.io.*;


/**
 * RawTimeTableParser converts one or more time table files sent from the third floor
 * into a "RawTimeTable" class.  The timetable is received from the scheduling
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

 * 10/26/05  PJA  Take into account the "XH" & "XB" NJT Extras
 *
 */
public class RawTimeTableParser {
	public final static transient java.lang.String FILE_START = "PIF";
	public final static transient java.lang.String TRAIN_HEADER = "THD";
	public final static transient java.lang.String STATION_TIME = "TSP";
	public final static transient java.lang.String INTERLOCKING_TIME = "TMV";
	public final static transient java.lang.String TRAIN_END = "NTE";
	public final static transient java.lang.String FILE_END = "PIT";
	
	public final static transient java.lang.String UNUSED_LINES = "NTE PIT TDT TRF NWK TLK PLT LOC TLD";




		
	private FileParseState currentState = null;
	private RawTrain currentTrain = null;	

	private final RawTimeTable rawTimeTable = new RawTimeTable();
	private java.lang.String currentFileName;
	private int currentLineNumber;
	private java.io.BufferedReader reader = null;
	private java.lang.String currentLine;
	private java.lang.String currentRRCompany = null;
	private Calendar  currentFileDate = null;
	public final static transient java.lang.String AMTRAK = "AMTRAK";
	public final static transient java.lang.String SEPTA = "SEPTA";
	public final static transient java.lang.String NJT = "NJT";
	public final static transient java.lang.String MARC = "MARC";
	public final static transient String CDOT = "CDOT";
	public final static transient String MTBA = "MTBA";
	
	public final static transient String[][] RAW_PREFIXES =
			{ {"A", AMTRAK }, 
			  {"H", AMTRAK },
			  {"S", SEPTA },
			  {"K", SEPTA },
			  {"N", NJT },
			  {"M", MARC },
			  {"C", CDOT },
			  {"T", MTBA },
			  {"XA", AMTRAK }
			};

	// exception for the nextToken function
	private class NoMoreTokensException extends Exception {
		public NoMoreTokensException() {super();}
		public NoMoreTokensException(String e) {super(e); };
	}

	// exception for the convertDate and convertTime functions
	private class TimeConversionException extends Exception {
		public TimeConversionException() { super(); };
		public TimeConversionException(String e) {super(e);};
	}
	
	// private class for holding parsed train name / rrcompany information
	private class NameAndRRCompany {
		String name;
		String rrCompany;
		public NameAndRRCompany() {
			super();
		}
	}
	public final static transient java.text.SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm:ss");
/**
 * RawTimeTableParser constructor comment.
 */
public RawTimeTableParser() {
	super();
}
/**
 * Converts the date (format DD-MM-YYYY) into a calendar.
 * @return java.util.Calendar
 * @param dt java.lang.String
 * @param includeTime boolean
 */
private Calendar convertDate(String date, boolean dayFirst) throws TimeConversionException {
	StringTokenizer t = new StringTokenizer(date, "-/ \t");
	Calendar c = Calendar.getInstance();
	c.clear();

	String day, month, year;
	try {
	    if (dayFirst) {
			day = nextToken(t, "Day of month");
			month = nextToken(t, "Month");
	    } else {
	        month = nextToken(t, "Month");
	        day = nextToken(t, "Day of month");
	    }
		year = nextToken(t, "Year");
	} catch (Exception e) {
		throw new TimeConversionException("Unable to convert date");
	}

	int iDay, iMonth, iYear;
	iDay = Integer.parseInt(day);
	iMonth = Integer.parseInt(month);
	iYear = Integer.parseInt(year);

	// convert the parsed month to the format calendar wants
	switch (iMonth) {
		case 1: iMonth=Calendar.JANUARY; break;
		case 2: iMonth=Calendar.FEBRUARY; break;
		case 3: iMonth=Calendar.MARCH; break;
		case 4: iMonth=Calendar.APRIL; break;
		case 5: iMonth=Calendar.MAY;  break;
		case 6: iMonth=Calendar.JUNE;  break;
		case 7: iMonth=Calendar.JULY;   break;
		case 8: iMonth=Calendar.AUGUST;  break;
		case 9: iMonth=Calendar.SEPTEMBER;  break;
		case 10: iMonth=Calendar.OCTOBER;  break;
		case 11: iMonth=Calendar.NOVEMBER; break;
		case 12: iMonth=Calendar.DECEMBER; break;
		default:
			logError("RawTimeTableParser.convertDate(): Invalid month number (" + month + ") in date");
			throw new TimeConversionException("Unable to convert month");
	}

	if ((iDay <= 0) || (iDay >32)) {
		logError("RawTimeTableParser.convertDate(): Invalid day of the month (" + day + ") in date");
		throw new TimeConversionException("Unable to convert month");
	}

	if (iYear < 100) {
		iYear += 2000;
	}
	if ((iYear < 1999) || (iYear > 2100)) {
		logError("RawTimeTableParser.convertDate(): Invalid year (" + year + ") in date");
		throw new TimeConversionException("Unable to convert year");
	}

	c.set(Calendar.YEAR, iYear);
	c.set(Calendar.MONTH, iMonth);
	c.set(Calendar.DAY_OF_MONTH, iDay);

	return c;
}
/**
 * Converts the time from the third floor format into a calendar object.
 *
 * @return java.util.Calendar - converted time.
 * @param time java.lang.String - time to be converted.
 */
private Calendar convertTime(String time) throws TimeConversionException {
	Calendar c = Calendar.getInstance();
	c.clear();
	return convertTime(c, time);
}
/**
 * Converts the time from the third floor format into a calendar object.  It
 * returns a Calendar with the time of day from the string and the date from
 * date passed.
 *
 * @return java.util.Calendar - combination of the date from date and the time
 *          from the string.
 * @param date java.util.Calendar - date to use.
 * @param time java.lang.String - time to be converted.
 */
private Calendar convertTime(Calendar date, String time) throws TimeConversionException {

	Calendar c = Calendar.getInstance();
	Date d;

	try {
		d = TIME_FORMAT.parse(time);
	} catch (ParseException pe) {
		d=null;
	}
	if (d==null) {
		logError("Unable to parse time (" + time + "): expecting HH:MM:SS format");
		throw new TimeConversionException("Unable to parse time");
	}
	c.clear();
	c.setTime(d);
	c.set(Calendar.YEAR, date.get(Calendar.YEAR));
	c.set(Calendar.MONTH, date.get(Calendar.MONTH));
	c.set(Calendar.DAY_OF_MONTH, date.get(Calendar.DAY_OF_MONTH));
	return c;
}
/**
 * Converts the raw train name into a real train name.
 *
 * @return java.lang.String
 * @param rawName java.lang.String
 */
private NameAndRRCompany convertTrainName(String rawName) {
	StringBuffer name = new StringBuffer();
	StringBuffer prefix = new StringBuffer();
	StringBuffer postfix = new StringBuffer();
	char rawChars[] = rawName.toCharArray();
	NameAndRRCompany retValue = new NameAndRRCompany();

	int i;
	// extract non-numeric leaders
	for (i=0; (i<rawChars.length) && (!Character.isDigit(rawChars[i])); i++) {
		prefix.append(rawChars[i]);
	}

	// extract the train name
	for ( ; (i<rawChars.length) && Character.isDigit(rawChars[i]); i++) {
		name.append(rawChars[i]);
	}

	// extract trailers ...
	for ( ; i<rawChars.length; i++) {
		postfix.append(rawChars[i]);
	}
	
	// find the railroad company from the prefix.
	//    works for files from Tom Tryon (Amtrak)
	//    does not work for NJT supplied files.
	retValue.rrCompany="Unknown";
	for (i=0; i<RAW_PREFIXES.length; i++) {
		if (prefix.indexOf(RAW_PREFIXES[i][0])==0) {
			retValue.rrCompany = RAW_PREFIXES[i][1];
			break;
		}
	}
	
	// not found - base on file name.
	if (retValue.rrCompany.equalsIgnoreCase("Unknown")) {
	    retValue.rrCompany = getCurrentRRCompany();
	}
	
	// special processing
	if (retValue.rrCompany.equals(AMTRAK)) {
		// other special processing
		if (prefix.indexOf("H")==0) {
			// holiday train, append an A
			// name.append("A");
		}
		if (prefix.indexOf("X")>=0) {
			// extra, append an X
			name.append("X");
		}
	} else if (retValue.rrCompany.equals(NJT)) {
		int xIndex = prefix.indexOf("X");
		int hIndex = prefix.indexOf("H"); /* SPR-c417 */
		int bIndex = prefix.indexOf("B"); /* SPR-c417 */
		
		if (xIndex>=0) {
			// SPR-c417: There may also occur 1 of 2
			// special characters after the "X"
			if (hIndex >= 0) {
			  name.insert(0, "H");
			}
			if (bIndex >= 0) {
			  name.insert(0, "B");
			}
			// NJ Transit "X" train, prepend "X" 
			name.insert(0, "X"); 
		}
	} else if (retValue.rrCompany.equals(SEPTA)) {
		// look out for 6xxxx series
		int number = Integer.parseInt(name.toString());
		if (number >= 60000 && number <= 69999) {
			number %= 10000;
			name = new StringBuffer(Integer.toString(number));
		}
		
	}
	
	if (retValue.rrCompany.equals("Unknown")) {
		logError("RawTimeTableParser.convertTrainName(): Unable to determine RRCompany from " + rawName);
	}
	if (name.length() > 4) {
		logError("RawTimeTableParser.convertTrainName(): Train name " + name + "derived from Raw train name " + rawName + " is too long");
		name.deleteCharAt(0);
		logError("... truncated to " + name);
	}

	if (name.length()==0) {
		logError("RawTimeTableParser.convertTrainName(): Raw train name " + rawName + " is non-numeric");
		retValue.name = rawName;
	} else {
		retValue.name = name.toString();
	}
	
	// System.out.println(rawName + " converted to " + retValue.rrCompany + " " + retValue.name);
	return retValue;
}
/**
 * Extracts the railroad company from the filename
 * @return java.lang.String
 */
private String extractRRCompany() {

	String ucFilename = getCurrentFileName().toUpperCase();
	if (ucFilename.indexOf("AMT") >= 0) {
		return AMTRAK;
	} else if (ucFilename.indexOf("SEP") >= 0) {
		return SEPTA;
	} else if (ucFilename.indexOf("SPT") >= 0) {
		return SEPTA;
	} else if (ucFilename.indexOf("NJ") >= 0) {
		return NJT;
	} else if (ucFilename.indexOf("MARC") >= 0) {
		return MARC;
	}

	logError("RawTimeTableParser.extractRRCompany(): Unable to determine railroad company from filename\n" +
		     "Expecting " + getCurrentFileName() + " to contain " +
		     "AMT, SEP/SPT, NJ, or MARC");
	return null;
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 12:44:05 PM)
 * @return java.lang.String
 */
private java.lang.String getCurrentFileName() {
	return currentFileName;
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 12:52:22 PM)
 * @return java.lang.String
 */
private java.lang.String getCurrentLine() {
	return currentLine;
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 12:44:38 PM)
 * @return int
 */
private int getCurrentLineNumber() {
	return currentLineNumber;
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 3:44:02 PM)
 * @return java.lang.String
 */
private java.lang.String getCurrentRRCompany() {
	return currentRRCompany;
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 10:58:32 AM)
 * @return timetable.amtrak.com.FileParseState
 */
public FileParseState getCurrentState() {
	return currentState;
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 11:46:07 AM)
 * @return timetable.amtrak.com.RawTrain
 */
private RawTrain getCurrentTrain() {
	return currentTrain;
}
/**
 * Gets a line from the input stream, keeping track of the
 * current line number and line.
 * @return java.lang.String
 */
private String getLine() throws IOException {

	String line = getReader().readLine();
		
	if (line!=null) {
		line = line.trim();
		setCurrentLineNumber(getCurrentLineNumber()+1);
		setCurrentLine(line);
	} else {
		setCurrentLineNumber(-1);
		setCurrentLine(null);
	}
	return line;
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 12:37:34 PM)
 * @return timetable.amtrak.com.RawTimeTable
 */
public final RawTimeTable getRawTimeTable() {
	return rawTimeTable;
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 12:48:56 PM)
 * @return java.io.BufferedReader
 */
private java.io.BufferedReader getReader() {
	return reader;
}
/**
 * Logs an error
 * @param error java.lang.String
 */
private void logError(String error) {

	if (getCurrentLineNumber() >= 0) {
		if (getCurrentLine()!=null) {
			System.err.println("Line " + getCurrentLineNumber() +": " + getCurrentLine());
		} else {
			System.err.println("Line " + ":");
		}

		System.err.println("^^^ " + error);
	} else {
		System.err.println(error);
	}
	
}
/**
 * Insert the method's description here.
 * Creation date: (9/27/2002 8:51:57 AM)
 * @param args java.lang.String[]
 */
public static void main(String[] args) {
	
	RawTimeTableParser me = new RawTimeTableParser();

	try {
		if (args.length>0) {
			me.parse(args[0]);
		} else {
			me.parse("c:\\temp\\amtrakxyz.txt");
		}
	} catch (Exception e) {
		System.out.println("Exception occurred while processing: " + e.getMessage());
		return;
	}

	PrintStream p = System.out;
	if (args.length>1) {
		try {
			File f = new File(args[1]);
			if (f.exists()) {
				f.delete();
			}
			p = new PrintStream(new FileOutputStream(f));
		} catch (Exception e){}
	}

	SimpleDateFormat date = new SimpleDateFormat("mm/dd/yyyy");
	RawTimeTable t = me.getRawTimeTable();
	System.out.println("Timetable: " + t.getTimetableName() + " - " +
						date.format(t.getTimetableDate().getTime()));
	for (int i=0;i<t.getFilenames().size(); i++) {
		System.out.println("  File: " + t.getFilenames().get(i).toString());
	}

	RawTrain train;
	SimpleDateFormat dateTime = new SimpleDateFormat("mm/dd/yyyy HH:mm:ss");
	for (int i=0; i<t.getTrains().size(); i++) {
		train = (RawTrain) t.getTrains().get(i);
		System.out.println("  Train " + train.getTrainName() + " " +
			                train.getRRCompany() );
		System.out.println("    Runs on " + train.getRunsOn());

		RawScheduleTime time;
		for (int j=0; j<train.getScheduledTimes().size(); j++) {
			time = (RawScheduleTime) train.getScheduledTimes().get(j);
			System.out.println("    Loc " + time.getLocationName() +
								TIME_FORMAT.format(time.getDepartureTime().getTime()) + " " +
								TIME_FORMAT.format(time.getDepartureTime().getTime()) + " " +
								time.getSequenceNumber());
		}
			                
			                
	}



}
/**
 * Utility method for returning the next token, logging
 * an error if there is none.
 * @return java.lang.String
 * @param t java.util.StringTokenizer
 * @param fieldName java.lang.String - the name of the field we are looking for.  Used
 *  for error handling.
 */
private String nextToken(StringTokenizer t, String fieldName) throws NoMoreTokensException {

	if (!t.hasMoreTokens()) {
		logError("RawTimeTableParser.nextToken(): End of line encountered looking for " + fieldName);
		throw new NoMoreTokensException(fieldName);
	}
	return t.nextToken();
}

private List remainingTokens(StringTokenizer t) {
	
	List list = new ArrayList(10);
	
	while (t.hasMoreTokens()) {
		list.add(t.nextToken());
	}
	
	return list;
}
/**
 * Parses a file
 * @return boolean
 * @param filename java.lang.String
 * @param is java.io.InputStream
 */
private boolean parse() {

	// set the current state to the beginning of the file, flag that there is
	// no current train, save the file name & determine the current rrcompany.
	setCurrentState(FileParseState.STATE_BOF);
	setCurrentTrain(null);
	getRawTimeTable().getFilenames().add(getCurrentFileName());

	String rrcompany = extractRRCompany();
	if (rrcompany == null) {
		logError("RawTimeTableParser.parse(): Skipping file " + getCurrentFileName());
		return true;
	}
	setCurrentRRCompany(rrcompany);

	setCurrentTrain(null);

	try {
		// loop until there is no more data.
		for (String l=getLine(); l!=null; l=getLine()) {
			if (l.length() > 0) {
				java.util.StringTokenizer token = new java.util.StringTokenizer(l, ",\t");
				if (!token.hasMoreTokens()) {
					logError("RawTimeTableParser.parse(): Unable to convert line into tokens");
					continue;
				}

				// determine the type of line
				String lineType = token.nextToken().trim().toUpperCase();
				if (lineType.equals(FILE_START)) {
					parseFileStart(token);
				} else if (lineType.equals(TRAIN_HEADER)) {
					parseTrainHeader(token);
				} else if (lineType.equals(STATION_TIME)) {
					parseStationTime(token);
				} else if (lineType.equals(INTERLOCKING_TIME)) {
				    parseInterlockingTime(token);
				} else if (lineType.equals(FILE_END)) {
					parseFileEnd(token);
				} else if (UNUSED_LINES.indexOf(lineType) >= 0) {
					continue;
				} else {
					logError("RawTimeTableParser.parse(): Unable to determine line type: expecting one of " +
						     FILE_START + "," + TRAIN_HEADER + "," + INTERLOCKING_TIME + "," +
						     STATION_TIME + "," + TRAIN_END +"," + UNUSED_LINES  + ";\n" +
						     "Got " + lineType);
					continue;
				}
			}
		}

		// if there is a train remaining, force it out.
		if (getCurrentTrain()!=null) {
			processTrainEnd();
		}
	} catch (IOException ioe) {
		logError("RawTimeTableParser.parse(): I/O Error reading file " + getCurrentFileName() + ": " + ioe.getMessage());
		return false;
	}

			
			
				
	return true;
}
/**
 * Parses a file or a directory.
 *
 * @return boolean - true, parse succeeded.  false, parse failed.
 * @param file java.io.File - the file or directory to be parsed.
 */
private boolean parse(java.io.File file) {

	if (!file.exists()) {
		logError("RawTimeTableParser.parse(): Error: file " + file.getPath() + " does not exist");
		return false;
	}

	if (file.isDirectory()) {
		System.out.println("Parsing files in directory " + file.getPath());
		File[] children = file.listFiles();
		for (int i=0; i<children.length; i++) {
			if (!parse(children[i]) ) {
				return false;
			}
		}

	} else {
		try {
			System.out.println("Parsing " + file.getPath());
			setCurrentFileName(file.getName());
			BufferedReader r = new BufferedReader(
									new FileReader(file) );
			setReader(r);
			if (!parse()) {
				return false;
			}
		} catch (IOException ioe) {
			logError("RawTimeTableParser.parse(): Error opening file " + file.getName() + ": " +
				ioe.getMessage());
			return false;
		}
	}

	return true;
			
}
/**
 * Parses the file or directory specified by filename.
 * @return boolean - if true, file(s) were parsed.
 *                   if false, fatal error occurried.
 * @param filename - the file or directory to parse.
 */
public boolean parse(String filename) {

	File file = new File(filename);

	if (!parse(file)) {
		return false;
	}

	String errorMessage = getRawTimeTable().validate();
	if (errorMessage != null) {
		logError("RawTimeTableParser.parse(): " + errorMessage);
		return false;
	}

	return true;
}
/**
 * Handles a file end message by forcing out the last train.
 * @param t java.util.StringTokenizer
 */
public void parseFileEnd(StringTokenizer t) {
	if (getCurrentTrain()!=null) {
		processTrainEnd();
	}
	setCurrentState(FileParseState.STATE_FILE_END);
}
/**
 * Parses a file start line
 *
 * The file start line has the sequence
 *   PIF	1	FALL TIMETABLE 2001             	AM	30-09-2001 00:00:00	09-12-2001 00:00:00	I	B	31-10-2001 13:31:01	181
 *                                                  	^^^^^^^^^^^^^^^^^^^^ = start date
 *              ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^ - timetable name
 *   ^^^ - line type (already parsed)
 *
 * @param token java.util.StringTokenizer - the above line, tokenized by tabs.
 */
private void parseFileStart(java.util.StringTokenizer token) {

	String work;
	String timetableName;
	String startDate;
	Calendar cStartDate;

	try {
		// skip the first token
		nextToken(token, "Timetable Name");

		// get the timetable name
		timetableName = nextToken(token, "Timetable Name");

		// skip the next token
		nextToken(token, "Start Date");

		// get the start date 
		startDate = nextToken(token, "Start Date");
		cStartDate = convertDate(startDate, true);

		// success, update data & current state
		setCurrentState(FileParseState.STATE_FILE_START);
		getRawTimeTable().setTimetableName(timetableName);
		getRawTimeTable().setTimetableDate(cStartDate);
		
		setCurrentFileDate(cStartDate);

	} catch (Exception e) {
		// error is alreday logged, nothing to do
	}
	
	
}

/**
 * Parses a station time.
 *
 * A station time line looks like:
 *  TSP A 37 XWOOD 06:19:00 06:19:00
 *  111 2 33 44444 55555555 66666666
 *
 * where:
 *   1) line type id (always TSP), already parsed.
 *   2) unused
 *   3) sequence number (unused)
 *   4) location
 *   5) arrival time
 *   6) departure time (unused)
 *
 * The rest of the line is also not used.
 *
 * @param token java.util.StringTokenizer
 */
private void parseStationTime(StringTokenizer token) {
	
	try {
		String location;
		String arrival;
		String departure;
		String sequence;

		nextToken(token, "Sequence number");
		sequence = nextToken(token, "Sequence number");
		location = nextToken(token, "Location");
		arrival = nextToken(token, "Arrival");
		departure = nextToken(token, "Departure");

		// convert the times
		Calendar arrivalTime = convertTime(arrival);
		Calendar departureTime = arrivalTime;

		// some lines have a departure time, some do not.
		if (departure.length()>=8) {
			try {
				departureTime = convertTime(departure);
			} catch (Exception e) {}
		}
			
		int sequenceNo = Integer.parseInt(sequence.trim());

		// build a raw record
		RawScheduleTime scheduledTime = new RawScheduleTime();
		scheduledTime.setDepartureTime(departureTime);
		scheduledTime.setScheduledArrivalTime(arrivalTime);
		scheduledTime.setLocationName(location);
		scheduledTime.setSequenceNumber(sequenceNo);

		getCurrentTrain().addScheduledTimes(scheduledTime, true);

		setCurrentState(FileParseState.STATE_STATION_TIME);
	} catch (Exception e) {
		// already logged
	}
		
	
}
/**
 * Parses a train header line (THD)
 *
 * The train header line has the following two formats:
 *  THD	A AM A10 0 30-09-2001 00:00:00 YYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYNNNNNNN 10 WAS 19:10:00 SPG 03:51:00
 *  1-- 2 3- 4-- 5  6----------------- 7---------------------------------------------------------------------------- 8- 9-- 10------ 11- 12------
 *
 *  THD	A    A10 0 30-09-2001 00:00:00 YYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYNNNNNNN WAS 19:10:00 SPG 03:51:00
 *  1-- 2    4-- 5  6----------------- 7---------------------------------------------------------------------------- 9-- 10------ 11- 12------
 *
 * 1) - line type (always thd, already parsed)
 * 2) - unused
 * 3) - unused (optional)
 * 4) - train number
 * 5) - unused
 * 6) - first date train runs
 * 7) - days the train runs on.
 * 8) - the train number (again, optional)
 * 9) - final arrival location
 * 10) - final arrival time
 * 11) - final departure location
 * 12) - final departure time
 * @param t java.util.StringTokenizer- the line, neatly tokenized.
 */
private void parseTrainHeader(StringTokenizer t) {
	

	try {
		String train;
		String date;
		String activeDays;
		String departureLocation;
		String time;
		Calendar firstRunTime;
		NameAndRRCompany trainInfo;
		List lastTokens;

		nextToken(t, "Train Number");
		train = nextToken(t, "Train Number");
		if (train.equalsIgnoreCase("AM")) {
			train = nextToken(t, "Train Number");
		}

		nextToken(t, "First Run Date");
		date = nextToken(t, "First Run Date");
		activeDays = nextToken(t, "Activedays");
		
		lastTokens = remainingTokens(t);
		if (lastTokens.size()<2) {
			logError("RawTimeTableParser.parseTrainHeader(): End of line encountered looking for Departure Location and Time");
			throw new NoMoreTokensException("Departure Location/Time");
		}
		
		departureLocation = (String)lastTokens.get(lastTokens.size()-2);
		time = (String)lastTokens.get(lastTokens.size()-1);

		// convert the run date and time
//		firstRunTime = convertDate(date, false);
//		firstRunTime = convertTime(firstRunTime, time);

		// convert the train name
		trainInfo = convertTrainName(train);
		
		// create a new RawTrain
		RawTrain rawTrain = new RawTrain();
//		rawTrain.setFirstRunDate(firstRunTime);
		rawTrain.setRRCompany(trainInfo.rrCompany);
		rawTrain.setRunsOn(activeDays);
		rawTrain.setTrainName(trainInfo.name);
		rawTrain.setFileDate(getCurrentFileDate());
		rawTrain.setFileName(getCurrentFileName());

		// save it for more building (saving the previous if one exists)
		if (getCurrentTrain() != null) {
			 /* logError("New train line (" + this.TRAIN_HEADER + ")" +
				     " found before end train line (" + TRAIN_END + ")" +
				     " for " + getCurrentTrain().getTrainName()); */
			processTrainEnd();
		}
		setCurrentTrain(rawTrain);
		setCurrentState(FileParseState.STATE_TRAIN_HEADER);
	} catch (Exception e) {
		// messages already logged
	}
	
}
/**
 * Handles an end of train situation.
 */
private void processTrainEnd() {
	
	if (getCurrentTrain() != null) {
		String e = getCurrentTrain().validate();
		if (e != null) {
			logError("RawTimeTableParser.processTrainEnd(): Error validating train: " + e);
			return;
		}
		
		getRawTimeTable().getTrains().add(getCurrentTrain());
		setCurrentTrain(null);
	}	
	
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 12:44:05 PM)
 * @param newCurrentFileName java.lang.String
 */
private void setCurrentFileName(java.lang.String newCurrentFileName) {
	currentFileName = newCurrentFileName;
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 12:52:22 PM)
 * @param newCurrentLine java.lang.String
 */
private void setCurrentLine(java.lang.String newCurrentLine) {
	currentLine = newCurrentLine;
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 12:44:38 PM)
 * @param newCurrentLineNumber int
 */
private void setCurrentLineNumber(int newCurrentLineNumber) {
	currentLineNumber = newCurrentLineNumber;
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 3:44:02 PM)
 * @param newCurrentRRCompany java.lang.String
 */
private void setCurrentRRCompany(java.lang.String newCurrentRRCompany) {
	currentRRCompany = newCurrentRRCompany;
}
/**
 * Sets the current parsing state, validating it.
 * @param newCurrentState timetable.amtrak.com.FileParseState
 */
public void setCurrentState(FileParseState newCurrentState) {

	// define the allowable states transitions
	FileParseState Bof[] = 			{ FileParseState.STATE_FILE_START };
	
	FileParseState FileStart[] = 	{ FileParseState.STATE_TRAIN_HEADER };
	
	FileParseState TrainHeader[] = 	{ FileParseState.STATE_INTERLOCKING_TIME,
		                              FileParseState.STATE_STATION_TIME };
	
	FileParseState Time[] = 		{ FileParseState.STATE_INTERLOCKING_TIME,
		                     		  FileParseState.STATE_STATION_TIME,
		                     		  FileParseState.STATE_TRAIN_HEADER,
		                     		  FileParseState.STATE_FILE_END };

	FileParseState FileEnd[] = new FileParseState[0];

	boolean changeState = false;
	FileParseState allowedStates[] = null;


	// Beginning of file is always allowed
	if ( newCurrentState == FileParseState.STATE_BOF ) {
		currentState=newCurrentState;
		return;
	}

	// get the allowed transitions
	if ( getCurrentState()==FileParseState.STATE_BOF ) {
		allowedStates = Bof;
		
	} else if ( getCurrentState()==FileParseState.STATE_FILE_START ) {
		allowedStates = FileStart;
		
	} else if ( (getCurrentState()==FileParseState.STATE_INTERLOCKING_TIME ) ||
	            (getCurrentState()==FileParseState.STATE_STATION_TIME) ) {
		allowedStates = Time;
		
	} else if ( getCurrentState()==FileParseState.STATE_FILE_END ) {
		allowedStates = FileEnd;
	
	} else if ( getCurrentState()==FileParseState.STATE_TRAIN_HEADER ) {
		allowedStates = TrainHeader;
	} else {
		logError("RawTimeTableParser.setCurrentState(): Unable to determine allowed next states for " +
			                newCurrentState);
		return;
	}

	// verify the state change
	for (int i=0; i<allowedStates.length; i++) {
		if (newCurrentState == allowedStates[i]) {
			currentState = newCurrentState;
			return;
		}
	}

	logError("RawTimeTableParser.setCurrentState(): Unexpected line: last line processed was a " + currentState + 
		     "current line is a" + newCurrentState);
	currentState = newCurrentState;
		
}
/**
 * Insert the method's description here.
 * Creation date: (9/24/2002 11:46:07 AM)
 * @param newCurrentTrain timetable.amtrak.com.RawTrain
 */
private void setCurrentTrain(RawTrain newCurrentTrain) {
	currentTrain = newCurrentTrain;
}
/**
 * Sets the reader and initializes the file tracking variables.
 * @param newReader java.io.BufferedReader
 */
private void setReader(java.io.BufferedReader newReader) {
	reader = newReader;
	setCurrentLine(null);
	setCurrentLineNumber(-1);
}
	/**
	 * @return
	 */
	public Calendar getCurrentFileDate() {
		return currentFileDate;
	}

	/**
	 * @param calendar
	 */
	public void setCurrentFileDate(Calendar calendar) {
		currentFileDate = calendar;
	}
    /**
     * Parses a station time.
     *
     * A station time line looks like:
     *  TMV A  38  XCNT JRSY 4 02:37:00 02:37:30 -1  0   +00'00  +00'00  +00'00  +00'00
     *  111   2  33  4444  5555 6 7777777 8888888  99 9    999999 999999  999999  999999                
     *
     * where:
     *   1) line type id (always TMV), already parsed.
     *   2) unused
     *   3) sequence number (unused)
     *   4) from location
     *   5) to location (unused)
     *   6) track
     *   7) from (exit) time
     *   8) to (entrance) time (unused)
     *   9) unsed fields
     *
     * The rest of the line is also not used.
     *
     * @param token java.util.StringTokenizer
     */
    private void parseInterlockingTime(StringTokenizer token) {
    	
    	try {
    		String location;
    		String arrival;
    		String departure;
    		String sequence;
    		String track;
    
    		nextToken(token, "Sequence number");
    		sequence = nextToken(token, "Sequence number");
    		location = nextToken(token, "From Location");
    		nextToken(token, "To Location");
    		track = nextToken(token, "Track");
    		departure = nextToken(token, "Departure");
    
    		// convert the times
    		Calendar departureTime = convertTime(departure);
    		Calendar arrivalTime = departureTime;
    
    			
    		int sequenceNo = Integer.parseInt(sequence.trim());
    
    		// build a raw record
    		RawScheduleTime scheduledTime = new RawScheduleTime();
    		scheduledTime.setDepartureTime(departureTime);
    		scheduledTime.setScheduledArrivalTime(arrivalTime);
    		scheduledTime.setLocationName(location);
    		scheduledTime.setSequenceNumber(sequenceNo);
    		scheduledTime.setTrack(track);
    
    		getCurrentTrain().addScheduledTimes(scheduledTime, true);
    
    		setCurrentState(FileParseState.STATE_INTERLOCKING_TIME);
    	} catch (Exception e) {
    		// already logged
    	}
    		
    	
    }

}
