/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.messagebean.beans;

import org.apache.logging.log4j.*;
import com.amtrak.messagebean.*;
import com.amtrak.util.*;
import java.io.*;
import java.net.*;
/**
 * The SimpleTCPConnection accepts connections from a remote system, allowing
 * messages to be exchanged between the remote system and the router.
 *
 * @author: John Hoffmann
 */
public class SimpleTCPClientConnection extends AbstractSimpleTCPConnection {

	private java.lang.String fieldUrl = new String();
	private final com.amtrak.util.Semaphore connectionLostSemaphore = new Semaphore();
	private int retryDelay = 1000; // delay one second
	private int retryCount = -1; // loop forever
	private int retryLogCount = 60; // one message per minute.
	private boolean allowConnection = true;
	/**
	 * SimpleTCPClientConnection constructor.
	 */
	public SimpleTCPClientConnection() {
		super();

	}
	/**
	 * Restarts the connection.
	 */
	public boolean connect() {
		return startMainThread();
	}
	/**
	 * Should return true if the connection is allowed, otherwise,
	 * log an error and return false.
	 *
	 * Since I am doing the connecting, my connection is always allowed.
	 *
	 * @return boolean - true, the connection is allowed.
	 *                   false, the connection is not allowed.
	 *
	 * @param connectionSocket java.net.Socket - the connected socket.
	 */
	protected boolean connectionAllowed(java.net.Socket connectionSocket) {
		//return true;
		return allowConnection;  // 8/3/2009 RP
	}
	/**
	 * Handles a lost connection.
	 */
	protected void connectionTerminated() {

		// wake me up
		getConnectionLostSemaphore().fireSemaphore();
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (10/22/2002 4:59:04 PM)
	 * @return com.amtrak.util.Semaphore
	 */
	private final com.amtrak.util.Semaphore getConnectionLostSemaphore() {
		return connectionLostSemaphore;
	}
	/**
	 * Returns the default name.
	 * @return java.lang.String
	 */
	protected java.lang.String getDefaultName() {
		return "TCP Client:" + getUrl() + "::" + getPort();
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (1/13/2003 3:54:00 PM)
	 * @return org.apache.log4j.Logger
	 */
	protected Logger getLogger() {
		return LogManager.getLogger(this.getClass().getName());
	}
	/**
	 * Gets the url property (java.lang.String) value.
	 * @return The url property value.
	 * @see #setUrl
	 */
	public java.lang.String getUrl() {
		return fieldUrl;
	}
	/**
	 * When an object implementing interface <code>Runnable</code> is used 
	 * to create a thread, starting the thread causes the object's 
	 * <code>run</code> method to be called in that separately executing 
	 * thread. 
	 * <p>
	 * The general contract of the method <code>run</code> is that it may 
	 * take any action whatsoever.
	 * <p>
	 * This implementation attempts to publish on the specified port, and
	 * then accepts incoming connects.  It runs forever, in the event of an
	 * error, it will wait 10 second, retry, wait 20 seconds, retry, wait 40 seconds,
	 * retry, until it is waiting 10 minutes before retry.
	 *
	 * @see     java.lang.Thread#run()
	 */
	public void mainThreadBody() {

		int retries = getRetryCount();
		int retryLogInterval = 0;

		while (!getTerminateMainThread()) {
			boolean log = ((retryLogInterval % Math.max(1, getRetryLogCount())) == 0);
			try {

				// try and get the connection.
				if (log) {
					getLogger().info(getName() + ": Attempting to connect to " + getUrl() + "::" + getPort());
				}
				
				Socket connection = new Socket(getUrl(), getPort());
				acceptConnection(connection);
				getIOStreamFormatter().setOutputStream(connection.getOutputStream());
				getLogger().info(
					getName() + ": Connection " + getUrl() + "::" + getPort() + " complete");

				// wait for it to be lost.
				getConnectionLostSemaphore().waitForSemaphore();
				getLogger().info(
					getName() + ": Connection " + getUrl() + "::" + getPort() + " dropped");

				// connection lost, reset the various counters for retry and logging.
				retries = getRetryCount();
				retryLogInterval = 0;

				// wait before retrying
				if (!getTerminateMainThread()) {
					try {
						Thread.sleep(Math.max(getRetryDelay(), 10));
					} catch (Exception se) {
					};
				}

			} catch (IOException e) {

				// see if we have exhausted our retries.
				if (retries > 0) {
					retries--;

					if (retries == 0) {
						getLogger().error(
							getName()
								+ ":  Reached the maximum number of retries for connecting to "
								+ getUrl()
								+ "::"
								+ getPort()
								+ ", stopping");
						setTerminateMainThread(true);
					}
				}

				// log the error and wait a spiralling amount of time.
				if (!getTerminateMainThread()) {

					if (log) {
						getLogger().error(
							getName() + ":  Unable to connect to " + getUrl() + "::" + getPort());
						getLogger().error(
							getName() + ":  " + e.getMessage());
					}
					retryLogInterval++;

					try {
						Thread.sleep(Math.max(getRetryDelay(), 1));
					} catch (Exception sleepException) {
					};
				}
			}

		}

	}

	/**
	 * Returns true if all of the required properties for a connection have been set.
	 *
	 * @return boolean
	 */
	protected boolean requiredPropertiesSet() {
		if (getUrl() != null) {
			return true;
		}
		return false;
	}
	/**
	 * Sets the url property (java.lang.String) value.
	 * @param url The new value for the property.
	 * @see #getUrl
	 */
	public void setUrl(java.lang.String url) {
		fieldUrl = url;
	}
	/**
	 * Override of the toStringMethod()
	 * @return java.lang.String
	 */
	public java.lang.String toString() {
		return null;
	}
	/**
	 * Gets the retryCount property - the number of times a connect should be tried until
	 * the bean gives up.  <0 -> it will try forever.
	 * @return the retryCount;
	 */
	public int getRetryCount() {
		return retryCount;
	}

	/**
	 * Gets the retry delay - the number of milleseconds the bean will wait prior to
	 * trying to reconnect.
	 * @return - the retry delay
	 */
	public int getRetryDelay() {
		return retryDelay;
	}

	/**
	 * Gets the retry log count propety - the number of a times a connection is retried prior
	 * to issuing an error message.  The first failed attempt eill be logged, and thereafter
	 * the n'th failed attempt will be logged, where n is the retry log count.
	 * @return - the retry log count.
	 */
	public int getRetryLogCount() {
		return retryLogCount;
	}

	/**
	 * Sets the retryCount property - the number of times a connect should be tried until
	 * the bean gives up.  <0 -> it will try forever
	 * 	 * @param i - the retry count.
	 */
	public void setRetryCount(int i) {
		retryCount = i;
	}

	/**
	 * Sets the retry delay - the number of milleseconds the bean will wait prior to
	 * trying to reconnect.
	 * @param i - the retry delay.
	 */
	public void setRetryDelay(int i) {
		retryDelay = i;
	}

	/**
	 * Gets the retry log count propety - the number of a times a connection is retried prior
	 * to issuing an error message.  The first failed attempt eill be logged, and thereafter
	 * the n'th failed attempt will be logged, where n is the retry log count.
	 * @param n - the retry log count.
	 */
	public void setRetryLogCount(int n) {
		retryLogCount = n;
	}

}
