package com.amtrak.interfaces;

import java.io.*;
/**
 * Insert the type's description here.
 * Creation date: (11/13/2002 8:35:18 AM)
 * @author: 
 */
public abstract class AbstractCETCInputFile extends AbstractCETCFile {
	private boolean inputSuspended = true;
/**
 * AbstractCETCInputFile constructor comment.
 */
public AbstractCETCInputFile() {
	super();
}
/**
 * AbstractCETCInputFile constructor comment.
 * @param name java.lang.String
 * @param config com.amtrak.config.CETCConfiguration
 * @param tracing boolean
 */
public AbstractCETCInputFile(String name, com.amtrak.config.CETCConfiguration config) {
	super(name, config);
}
/**
 * Insert the method's description here.
 * Creation date: (11/12/2002 9:49:26 AM)
 * @return boolean
 */
public synchronized boolean isInputSuspended() {
	return inputSuspended;
}
/**
 * Insert the method's description here.
 * Creation date: (11/13/2002 8:24:53 AM)
 */
protected abstract void processInput();
	/**
	 * When an object implementing interface <code>Runnable</code> is used 
	 * to create a thread, starting the thread causes the object's 
	 * <code>run</code> method to be called in that separately executing 
	 * thread. 
	 * <p>
	 * The general contract of the method <code>run</code> is that it may 
	 * take any action whatsoever.
	 *
	 * @see     java.lang.Thread#run()
	 */
public void run() {

	while (true) {
		if (!isInputSuspended()) {
			try {
				open();
				processInput();
				close();
			}
			catch (IOException e) {
				getLogger().error (e);
			}
		}
		try {
			Thread.sleep( 30000L );
		}
		catch (Exception e) {
			getLogger().error(e);
		}
	}
		
}
/**
 * Insert the method's description here.
 * Creation date: (11/12/2002 9:49:26 AM)
 * @param newInputSuspended boolean
 */
public synchronized void setInputSuspended(boolean newInputSuspended) {
	if (newInputSuspended != inputSuspended) {
		inputSuspended = newInputSuspended;
		if (getLogger().isDebugEnabled()) {
			if (inputSuspended) {
				getLogger().debug("Input suspended");
			}
			else {
				getLogger().debug("input started / resumed");
			}
		}
	}
}
}
