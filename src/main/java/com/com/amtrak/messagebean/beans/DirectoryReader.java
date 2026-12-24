package com.amtrak.messagebean.beans;

import com.amtrak.util.*;
import java.io.*;
/**
 * Insert the type's description here.
 * Creation date: (4/3/2003 2:56:10 PM)
 * @author: 
 */
public class DirectoryReader extends com.amtrak.messagebean.AbstractMessageSource implements FileEventListener {
	private com.amtrak.messagebean.InputStreamFormatter inputStreamFormatter = null;
	public java.io.File directory = null;
	private int interval = -1;
	private com.amtrak.util.DirectoryWatchdog watchDog = null;
/**
 * DirectoryReader constructor comment.
 */
public DirectoryReader() {
	super();
}
/**
 * Called when a file is changed.
 *
 * @param event com.amtrak.util.FileChangeEvent
 */
public void fileChanged(FileEvent event) {

	if (event.isCreated() || event.isModified()) {
		MessageFileReader mfr = new MessageFileReader();
		mfr.setInputStreamFormatter(getInputStreamFormatter());
		mfr.setMessageListener(this.getMessageListener());
		mfr.setMessageSource(event.getFile().getPath());
		try {
			mfr.setFile(event.getFile());
			mfr.readStream();
		} catch (IOException ioe) {
			getLogger().error("Read of " + event.getFile().getPath() + " failed", ioe);
		}
	}	
}
/**
 * Insert the method's description here.
 * Creation date: (4/3/2003 3:22:15 PM)
 * @return java.io.File
 */
public java.io.File getDirectory() {
	return directory;
}
/**
 * Insert the method's description here.
 * Creation date: (4/3/2003 3:21:58 PM)
 * @return com.amtrak.messagebean.InputStreamFormatter
 */
public com.amtrak.messagebean.InputStreamFormatter getInputStreamFormatter() {
	return inputStreamFormatter;
}
/**
 * Insert the method's description here.
 * Creation date: (4/3/2003 3:23:11 PM)
 * @return int
 */
public int getInterval() {
	return interval;
}
/**
 * Insert the method's description here.
 * Creation date: (4/3/2003 3:23:48 PM)
 * @return com.amtrak.util.DirectoryWatchdog
 */
public com.amtrak.util.DirectoryWatchdog getWatchDog() {
	return watchDog;
}
/**
 * Insert the method's description here.
 * Creation date: (4/3/2003 3:22:15 PM)
 * @param newDirectory java.io.File
 */
public void setDirectory(java.io.File newDirectory) {
	directory = newDirectory;
}
/**
 * Insert the method's description here.
 * Creation date: (4/3/2003 3:21:58 PM)
 * @param newInputStreamFormatter com.amtrak.messagebean.InputStreamFormatter
 */
public void setInputStreamFormatter(com.amtrak.messagebean.InputStreamFormatter newInputStreamFormatter) {
	inputStreamFormatter = newInputStreamFormatter;
}
/**
 * Insert the method's description here.
 * Creation date: (4/3/2003 3:23:11 PM)
 * @param newInterval int
 */
public void setInterval(int newInterval) {
	interval = newInterval;
}
/**
 * Override of the AbstractMessageSource.setMessageListener().
 *
 * @param l com.amtrak.messagebean.MessageListener
 */
public void setMessageListener(com.amtrak.messagebean.MessageListener l) {
	super.setMessageListener(l);

}
/**
 * Insert the method's description here.
 * Creation date: (4/3/2003 3:23:48 PM)
 * @param newWatchDog com.amtrak.util.DirectoryWatchdog
 */
public void setWatchDog(com.amtrak.util.DirectoryWatchdog newWatchDog) {
	watchDog = newWatchDog;
}
/**
 * If everything has been set, starts watching the directory.
 */
public void start() {

	try {
		if (java.beans.Beans.isDesignTime()) {
			return;
		}

		// check for required parameters being set
		if ((getInputStreamFormatter() == null)	||
			(getInterval() <= 1) ||
			(getDirectory() == null) ) {
			return;
		}

		if (!getDirectory().exists() ||
			!getDirectory().isDirectory()) {
			return;
		}

		if (watchDog != null) {
			return;
		}

		watchDog = new DirectoryWatchdog(getDirectory(), getInterval());
		watchDog.addFileEventListener(this);
		watchDog.start();
	} catch (Exception e) {
		getLogger().fatal("Unable to monitor " + getDirectory().getPath(), e);
		System.exit(1);
	}
		
	
}
}
