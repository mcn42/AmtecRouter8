package com.amtrak.timetable;

/**
 * Typesafe enum maintaining the state of the parsing (basically, where we are in the
 * file and what we are doning).
 * 
 * @author: John Hoffmann
 *  
 */
class FileParseState {
	private String state;
	public static final FileParseState STATE_BOF = new FileParseState("Beginning of file");
	public static final FileParseState STATE_FILE_START = new FileParseState("File Start record (PIF)");
	public static final FileParseState STATE_TRAIN_HEADER = new FileParseState("Train header record (THD)");
	public static final FileParseState STATE_STATION_TIME = new FileParseState("Station time record (TSP");
	public static final FileParseState STATE_INTERLOCKING_TIME = new FileParseState("Interlocking time record TMV");
	public static final FileParseState STATE_TRAIN_END = new FileParseState("Train end record (NTE)");
	public static final FileParseState STATE_FILE_END = new FileParseState("File end record (PIT)");
/**
 * Private creator
 * @param stateName java.lang.String
 */
private FileParseState(String stateName) {
	state = stateName;
}
/**
 * toStrin() override - returns the state name.
 * @return java.lang.String
 */
public String toString() {
	return state;
}
}
