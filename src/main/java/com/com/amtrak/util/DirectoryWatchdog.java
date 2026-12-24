package com.amtrak.util;

import java.util.*;
import java.io.*;
/**
 * Watches for changes on files within a directory.
 *
 * To use:
 *   Instantiate an instance of this, add a FileEventListener (for notification),
 *   and call start() to start the monitoring.
 *
 *   When the monitoring starts, any listeners that are configured will get
 *   a file created event for existing files.  If you don't want to be notified
 *   initially, call start(), then add the listeners.
 * @author: 
 */
public class DirectoryWatchdog extends FileEventSupport implements TimeoutHandler {
	private java.io.File dir = null;
	private Timer timer = null;
	private int interval = 0;
	private final java.util.Map fileInfo = new java.util.HashMap();
	public final java.util.Set existingFiles = new java.util.HashSet();
/**
 * FileWatch constructor comment.
 */
public DirectoryWatchdog(File f, int secondsBetweenChecks) throws IOException {
	super();
	dir = f;
	init(secondsBetweenChecks);
}
/**
 * FileWatch constructor comment.
 */
public DirectoryWatchdog(String fname, int secondsBetweenChecks) throws IOException {
	super();
	dir = new File(fname);
	init(secondsBetweenChecks);
}
/**
 * Cancels the watch on the file.
 */
public void cancel() {
	
	if (timer != null) {
		timer.cancel();
	}
	timer = null;	
}
/**
 * Compares the current list of files to the last list of files.
 *
 * @param files java.io.File[]
 */
private void doHandleFiles(File[] files) {

	// make sure we always have an array.
	if (files==null) {
		files = new File[0];
	}

	// save the existing list of files, so that we can
	//  know what was deleted.
	getExistingFiles().clear();
	getExistingFiles().addAll(getFileInfo().keySet());

	for (int i=0; i<files.length; i++) {

		// ignore directories
		if (files[i].isDirectory()) {
			continue;
		}

		// see if we already have any info on this file.
		File existing = (File) getFileInfo().get(files[i].getName());
		if (existing != null) {

			// has this file changed?
			if (existing.lastModified() != files[i].lastModified()) {
				// handle a change event.
				fireFileEvent(files[i], FileEvent.FILE_MODIFIED);
			}

			// remove this from the set of files so we can see what was deleted
			getExistingFiles().remove(files[i].getName());
		} else {

			// this file is new
			fireFileEvent(files[i], FileEvent.FILE_CREATED);
			getFileInfo().put(files[i].getName(), files[i]);
		}

	}

	// whats left in existing files no longer exist - so flag them as deleted
	if (getExistingFiles().size()>0) {
		Iterator i = getExistingFiles().iterator();
		while (i.hasNext()) {
			Object o = i.next();
			String deletedName = (String) i.next();
			File deleted = (File) getFileInfo().get(deletedName);
			// handle deleted file
			fireFileEvent(deleted, FileEvent.FILE_REMOVED);
			getFileInfo().remove(deletedName);
		}
	}
	
}
/**
 * Insert the method's description here.
 * Creation date: (4/3/2003 11:47:43 AM)
 * @return java.util.Set
 */
private final java.util.Set getExistingFiles() {
	return existingFiles;
}
/**
 * Insert the method's description here.
 * Creation date: (4/3/2003 11:46:20 AM)
 * @return java.util.Map
 */
private java.util.Map getFileInfo() {
	return fileInfo;
}
/**
 * Insert the method's description here.
 * Creation date: (1/7/2003 4:37:44 PM)
 */
private void init(int secondsBetweenChecks) throws IOException {

	if (!dir.exists()) {
		throw new IOException("Directory " + dir.getName() + " does not exist");
	}

	if (!dir.isDirectory()) {
		throw new IOException(dir.getName() + " is not a directory");
	}
	
	interval = secondsBetweenChecks;


}
/**
 * Called when a timer expires.
 *
 */
public void processTimeout() {

	// get the files to compare to the last time.
	File[] files = dir.listFiles();
	doHandleFiles(files);

	
}
/**
 * Starts the monitoring.
 */
public void start() {

	// cancel any outstanding timers
	cancel();

	// set the initial state
	File[] files = dir.listFiles();
	doHandleFiles(files);

	// and start timing.
	timer = new Timer(this, interval, Calendar.SECOND, true);
	timer.schedule();

		
	
}
/**
 * Returns a String that represents the value of this object.
 * @return a string representation of the receiver
 */
public String toString() {
	// Insert code to print the receiver here.
	// This implementation forwards the message to super. You may replace or supplement this.
	return this.getClass().getName() + " directory: " + dir.getName() + 
				"; checking " + interval + " seconds";

}
}
