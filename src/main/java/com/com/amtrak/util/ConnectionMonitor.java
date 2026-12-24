/***
 * 01/11/2022 BB  UN-2495 update to log4j2
 **/
package com.amtrak.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.messagebean.AbstractSimpleTCPConnection;

public class ConnectionMonitor implements Runnable {

	private long sleepTime = 5000L;
	private AbstractSimpleTCPConnection connection = null;
	private boolean keepRunning = true;
	private boolean isConnected = false;
	private int maxSkips = 6;
	private int skipCount = maxSkips; // to force report on first pass
	
	public ConnectionMonitor (AbstractSimpleTCPConnection connectionToMonitor) {
		super();
		this.connection = connectionToMonitor;
	}
	
	public void run() {
		while (keepRunning){
			if (connection.getConnected() != isConnected || skipCount >= maxSkips) {
				getLogger().info(connection.getName() + " connected = " + connection.getConnected());
				isConnected = connection.getConnected();
				skipCount = 0;
			} else {
				skipCount++;
			}
			try {
				Thread.sleep(sleepTime);
			} catch (InterruptedException e) {
				getLogger().error(e.getMessage());
			}
		}
	}
	
	public synchronized void shutdown() {
		keepRunning = false;
	}
	
	private Logger getLogger() {
		return LogManager.getLogger(this.getClass().getName());
	}

	public void setSleepTime(long sleepTime) {
		this.sleepTime = sleepTime;
	}

	public void setMaxSkips(int maxSkips) {
		this.maxSkips = maxSkips;
	}
}
