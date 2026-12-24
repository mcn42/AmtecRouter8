/*
 * Created on Oct 7, 2003
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 *
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.util;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


/**
 * @author jhoffmann
 *
 * Zips all of the files in directory and deletes them.
 */
public class ScheduledDirectoryZip extends Timer {
	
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
	String fileSuffix = "";
	String filePrefix = "";
	String fileExtension = "zip";
	String dateFormat="yyyyMMdd";
	File directory=null;
	FileFilter filter = null;
	boolean recurseDirectory = true;

	/**
	 * Schedules the zip to occur at the passed time of day.
	 * @param pStartTime
	 */
	public ScheduledDirectoryZip(Calendar pStartTime) {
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
	 * Creates a timer to zip the file at 12:00AM 
	 */
	public ScheduledDirectoryZip() {
		super();
		Calendar c = Calendar.getInstance();
		c.set(Calendar.HOUR_OF_DAY, 0);
		c.set(Calendar.MINUTE, 0);
		c.set(Calendar.SECOND, 1);
		c.set(Calendar.MILLISECOND, 0);
		init(c);
		
	}
	
	/**
	 * Creates a timer to zip the file at the specified hour and minute
	 * @param hour - the hour (24 hour clock, 0 relative)
	 * @param minute - the minute.
	 */
	public ScheduledDirectoryZip(int hour, int minute) {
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
			ScheduledDirectoryZip zipper = new ScheduledDirectoryZip(now);
			zipper.setFilePrefix("Z");
			zipper.setFileSuffix("X");
			zipper.setDirectory(dir);
			zipper.schedule();
		} catch (Exception e) {
			System.out.println("Exception thrown scheduling ZIP task");
			System.exit(-1);
		}
		
		try {
			Thread.sleep(24*60*60*1000);
		} catch (InterruptedException e1) {
			//e1.printStackTrace();
		}

	}
	/**
	 * Gets a the date format property (defaults to yyyymmdd)
	 * @return - the date format string.
	 */
	public String getDateFormat() {
		return dateFormat;
	}

	/**
	 * Gets the directory to be zipped.
	 * @return File - the directory to be zipped.
	 */
	public File getDirectory() {
		return directory;
	}

	/**
	 * Gets the extension of the zip file.  Defaults to "zip"
	 * @return - zip file extension.
	 */
	public String getFileExtension() {
		return fileExtension;
	}

	/**
	 * Gets the file prefix - the part prior to the date
	 * @return - the file prefix.
	 */
	public String getFilePrefix() {
		return filePrefix;
	}

	/**
	 * Gets the file suffix - after the date.
	 * @return
	 */
	public String getFileSuffix() {
		return fileSuffix;
	}

	/**
	 * Sets the date format.
	 * @param string
	 */
	public void setDateFormat(String string) {
		dateFormat = string;
	}

	/**
	 * Sets the directory to be zipped
	 * @param file
	 */
	public void setDirectory(File file) {
		directory = file;
	}

	/**
	 * Sets the extension of the zipp'd files
	 * @param string - the file extension
	 */
	public void setFileExtension(String string) {
		fileExtension = string;
	}
	
	/**
	 * Get all the files in the directory to be zipped.  Recurse
	 * the directory if necessary.
	 * @param d - the directory
	 * @param l - list of files.
	 */
	private void findFilesInDirectory(File d, List l) {
		File files[] = d.listFiles(getFilter());
		for (int i=0; i<files.length; i++) {
			if (!isZipOrDirectory(files[i])) {
				l.add(files[i]);
			} 
		}
		
		if (isRecurseDirectory()) {
			files = d.listFiles();
			for (int i=0; i<files.length; i++) {
				if (files[i].isDirectory()) {
					findFilesInDirectory(files[i], l);
				}
			}
		}
	}
	
	/**
	 * Zip all matching files.
	 * @param delete - if true, the zip'd file will be removed.
	 * @return void
	 */
	public void zipFiles(boolean delete) {
		try {
			// first, see if there is anything to zip

			List files = new ArrayList();
			findFilesInDirectory(getDirectory(), files);
			if (files.size()==0) {
				LogManager.getLogger(this.getClass().getName()).info("No files to zip in directory " + getDirectory().getPath());
				return;		
			}
	
			// now zip them.		
			File file = createZipFile();
			ZipOutputStream zipOS = new ZipOutputStream(
						new BufferedOutputStream(
								new FileOutputStream(file)));
			byte[] buffer = new byte[1000];
			for (int i=0; i<files.size(); i++) {
				
				// skip zips and directories
				File f = (File)files.get(i);
				if (isZipOrDirectory(f)) {
					continue;
				}
				ZipEntry zipEntry = new ZipEntry(f.getName());
				zipEntry.setComment(f.getPath());
				zipEntry.setTime(f.lastModified());
				zipEntry.setSize(f.length());
				zipOS.putNextEntry(zipEntry);
				
				InputStream is = new BufferedInputStream(new FileInputStream(f));
				int length;
				do {
					length = is.read(buffer);
					if (length>0) {
						zipOS.write(buffer, 0, length);
					}
				} while (length >= 0);
				
				zipOS.closeEntry();
				is.close();
			}
			zipOS.close();
			
			if (delete) {
				for (int i=0; i<files.size(); i++) {
					File f = (File) files.get(i);
					if (!isZipOrDirectory(f)) {
						boolean success = f.delete();
						if (!success) {
							LogManager.getLogger(this.getClass().getName()).error("Unable to delete " + f.getName());
						}
					}
				}
			}
		} catch (Exception e) {
			LogManager.getLogger(this.getClass().getName()).error("Unable to zip files", e);
		}
	}



	/**
	 * Checks to see if the passed file is a zip file, if
	 * it is, returns true.
	 * @param file - the file to be checked.
	 * @return
	 */
	private boolean isZipOrDirectory(File file) {

		String name = file.getName();
		if (name.endsWith("." + getFileExtension()) ) {
			return true;
		}
		return file.isDirectory();
	}


	/**
	 * Creates a zip file
	 * @return - the file descriptor for the zip file.
	 */
	private File createZipFile() throws IOException {
		DateFormat f = new SimpleDateFormat(getDateFormat());
		int instance = 0;
		for ( ; ; instance++) {
			String date = f.format(Calendar.getInstance().getTime());
			StringBuffer b = new StringBuffer(getFilePrefix());
			b.append(date);
			if (instance>0) {
				b.append('-');
				b.append(instance);
			}
			b.append(getFileSuffix());
			b.append('.');
			b.append(getFileExtension());
			File zip = new File(getDirectory(), b.toString());
			if (!zip.exists()) {
				zip.createNewFile();
				return zip;
			}
			
		}

	}


	/**
	 * Sets the file prefix
	 * @param string - the file prefix
	 */
	public void setFilePrefix(String string) {
		filePrefix = string;
	}

	/**
	 * Sets the file suffix.
	 * @param string - the file suffix
	 */
	public void setFileSuffix(String string) {
		fileSuffix = string;
	}

	/**
	 * Processes a timeout by zipping and removing files.
	 * @see com.amtrak.util.TimeoutHandler#processTimeout()
	 */
	public void processTimeout() {
		zipFiles(true);
	}

	/**
	 * @return
	 */
	public FileFilter getFilter() {
		if (filter==null) {
			filter = new AllFileFilter();
		}
		return filter;
	}

	/**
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

}
