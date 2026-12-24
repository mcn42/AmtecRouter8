/*
 * Created on Oct 7, 2003
 *
 * Deletes files in directories older than specified.
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.util;

import java.io.File;
import java.io.FileFilter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


/**
 * @author jhoffmann
 *
 * Deletes all of the files in directory older than daysback.
 */
public class ScheduledDirectoryCleanup extends Timer {
	
	/**
	 * @author jhoffmann
	 *
	 * FileFilter that passes all files.
	 */
	public class AllFileFilter implements FileFilter {

		/**
		 * Constructor
		 */
		public AllFileFilter() {
			super();
			
		}

		/* (non-Javadoc)
		 * @see java.io.FileFilter#accept(java.io.File)
		 */
		public boolean accept(File pathname) {
			return true;
		}

	}

	File directory=null;
	FileFilter filter = null;
	boolean recurseDirectory = true;
	int daysBack = 7;

	/**
	 * Schedules the delete to occur at the passed time of day.
	 * @param pStartTime
	 */
	public ScheduledDirectoryCleanup(Calendar pStartTime) {
		super();
		init(pStartTime);
	}

	/**
	 * Initializes the class
	 * @param pStartTime
	 */
	private void init(Calendar pStartTime) {
		setOffset(24);
		setOffsetType(Calendar.HOUR_OF_DAY);
		setReoccurring(true);
		setStartTime(pStartTime);
		setSeparateThread(true);
		
	}

	/**
	 * Creates a timer to delete the files at 12:00AM 
	 */
	public ScheduledDirectoryCleanup() {
		super();
		Calendar c = Calendar.getInstance();
		c.set(Calendar.HOUR_OF_DAY, 0);
		c.set(Calendar.MINUTE, 0);
		c.set(Calendar.SECOND, 1);
		c.set(Calendar.MILLISECOND, 0);
		init(c);
		
	}
	
	/**
	 * Creates a timer to delete the file at the specified hour and minute
	 * @param hour - the hour (24 hour clock, 0 relative)
	 * @param minute - the minute.
	 */
	public ScheduledDirectoryCleanup(int hour, int minute) {
		super();
		Calendar c = Calendar.getInstance();
		c.set(Calendar.HOUR_OF_DAY, hour);
		c.set(Calendar.MINUTE, minute);
		c.set(Calendar.SECOND, 0);
		c.set(Calendar.MILLISECOND, 0);
		init(c);
		
	}


	public static void main(String[] args) {
		
		// get the directory
		try {
			if (args.length==0) {
				System.out.println("No directory passed");
				System.exit(-1);
			}
			File dir = new File(args[0]);
			if (!dir.exists() || !dir.isDirectory()) {
				System.out.println(dir.getPath() + " is not a directory");
				System.exit(-1);
			}
			Calendar now = Calendar.getInstance();
			now.add(Calendar.SECOND, 5);
			ScheduledDirectoryCleanup cleanup = new ScheduledDirectoryCleanup(now);
			cleanup.setDirectory(dir);
			cleanup.schedule();
		} catch (Exception e) {
			System.out.println("Exception thrown scheduling CLEANUP task");
			System.exit(-1);
		}
		
		try {
			Thread.sleep(24*60*60*1000);
		} catch (InterruptedException e1) {
			//e1.printStackTrace();
		}

	}


	/**
	 * Gets the directory to be zipped.
	 * @return File - the directory to be zipped.
	 */
	public File getDirectory() {
		return directory;
	}

	/**
	 * Sets the directory to be zipped
	 * @param file
	 */
	public void setDirectory(File file) {
		directory = file;
	}

	/**
	 * Get all the files in the directory to be zipped.  Recurse
	 * the directory if necessary.
	 * @param d - the directory
	 * @param l - list of files.
	 */
	private void findFilesInDirectory(File d, List l, Calendar olderThan) {
		File files[] = d.listFiles(getFilter());
		for (int i=0; i<files.length; i++) {
			if (!files[i].isDirectory()) {
				if (shouldBeDeleted(files[i], olderThan)) {
					l.add(files[i]);
				}
			}
		}
		
		if (isRecurseDirectory()) {
			files = d.listFiles();
			for (int i=0; i<files.length; i++) {
				if (files[i].isDirectory()) {
					findFilesInDirectory(files[i], l, olderThan);
				}
			}
		}
	}
	
	/**
	 * Returns true if the file should be deleted.
	 * @param file - the file to check
	 * @param oldThan - the date the calendar should be older than
	 * @return
	 */
	private boolean shouldBeDeleted(File file, Calendar olderThan) {
		
		Calendar c = Calendar.getInstance();
		c.setTimeInMillis(file.lastModified());
		if (c.before(olderThan)) {
			return true;
		}
		
		return false;
	}

	/**
	 * Remove all matching files.
	 */
	private void removeFiles() {
		try {
			
			// Figure out the cutover time
			Calendar c = Calendar.getInstance();
			c.set(Calendar.HOUR_OF_DAY, 0);
			c.set(Calendar.MINUTE, 0);
			c.set(Calendar.SECOND, 0);
			c.set(Calendar.MILLISECOND, 0);
			c.add(Calendar.DAY_OF_MONTH, -getDaysBack());
			
			// first, see if there is anything to remove

			List files = new ArrayList();
			findFilesInDirectory(getDirectory(), files, c);
			if (files.size()==0) {
				LogManager.getLogger(this.getClass().getName()).info("Cleanup task: No files to remove in directory " + getDirectory().getPath());
				return;		
			}
	
			// now remove them.		
			for (int i=0; i<files.size(); i++) {
				File f = (File) files.get(i);
				boolean success = f.delete();
				if (success) {
					LogManager.getLogger(this.getClass().getName()).info("Cleanup task: Removed file "+ f.getName());
				} else {
					LogManager.getLogger(this.getClass().getName()).error("Cleanup task: Unable to delete " + f.getName());
				}
			}
		} catch (Exception e) {
			LogManager.getLogger(this.getClass().getName()).error("Unable to delete files", e);
		}
	}
	/**
	 * Processes a timeout by removing files.
	 * @see com.amtrak.util.TimeoutHandler#processTimeout()
	 */
	public void processTimeout() {
		removeFiles();
	}

	/**
	 * Gets the file name filter - the files that will be deleted.
	 * @return
	 */
	public FileFilter getFilter() {
		if (filter==null) {
			filter = new AllFileFilter();
		}
		return filter;
	}

	/**
	 * Sets the file name filter.
	 * @param filter
	 */
	public void setFilter(FileFilter filter) {
		this.filter = filter;
	}

	/**
	 * @return
	 */
	public boolean isRecurseDirectory() {
		return recurseDirectory;
	}

	/**
	 * @param b
	 */
	public void setRecurseDirectory(boolean b) {
		recurseDirectory = b;
	}

	/**
	 * Gete the days back property - files older than
	 * days back will be deleted.
	 * @return - the number of days old the file must be
	 * to delete.
	 */
	public int getDaysBack() {
		return daysBack;
	}

	/**
	 * Sets the days back property - files older than
	 * days back will be delete.
	 * @param i - the number of days old the file should be.
	 */
	public void setDaysBack(int i) {
		daysBack = i;
	}

}
