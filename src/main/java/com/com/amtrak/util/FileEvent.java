package com.amtrak.util;

import java.io.*;
/**
 * Event indicating a file has changed.
 * @author: John Hoffmann
 */
public class FileEvent extends java.util.EventObject  {
	
	public final static transient int FILE_CREATED = 1;
	public final static transient int FILE_REMOVED = 2;
	public final static transient int FILE_MODIFIED = 3;
	public int changeType;
/**
 * FileChangeEvent constructor 
 * @param source the file that changed
 */
public FileEvent(File source, int theChangeType) {
	super(source);
	changeType = theChangeType;
	
}
/**
 * Gets the type of change to the file: FILE_CREATED, FILE_CHANGED, FILE_REMOVED.
 * @return int - the type of change.
 */
public int getChangeType() {
	return changeType;
}
/**
 * Get the file that changed.
 * @return java.io.File
 */
public File getFile() {
	return (File) getSource();
}
/**
 * Returns true if the file was created.
 * @return boolean
 */
public boolean isCreated() {
	return (getChangeType()==FILE_CREATED);
}
/**
 * Returns true if the file was modified.
 * @return boolean
 */
public boolean isModified() {
	return (getChangeType()==FILE_MODIFIED);
}
/**
 * Returns true if the file was removed.
 * @return boolean
 */
public boolean isRemoved() {
	return (getChangeType()==FILE_REMOVED);
}
/**
 * Insert the method's description here.
 * Creation date: (4/3/2003 2:02:07 PM)
 * @return java.lang.String
 */
public String toString() {
	String change;
	switch (getChangeType()) {
		case FILE_CREATED:
			change = "created";
			break;
		case FILE_MODIFIED:
			change = "modified";
			break;
		case FILE_REMOVED:
			change = "removed";
			break;
		default:
			change = "unknown due to programming error";
			break;
	}
	
	return this.getClass().getName() + ": " + getFile().getPath() + " " + change;

}
}
