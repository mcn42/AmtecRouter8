/***
 * 01/11/2022 BB  UN-2495 update to log4j2
 **/
package com.amtrak.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MemoryMonitor implements Runnable {

	private Runtime r = Runtime.getRuntime();
	private long availMem = 0L;
	private long thresholdMem = 0L;
	private long sleepTime = 30000L;
	private MemoryMonitorResponder responder = null;
	
	public MemoryMonitor (long thresholdMem, MemoryMonitorResponder responder) {
		super();
		this.thresholdMem = thresholdMem;
		this.responder = responder;
	}
	
	public void run() {
		while (true){
			availMem = r.freeMemory();
			if (availMem < thresholdMem) {
				responder.doLowMemory(availMem, thresholdMem);
			}
			try {
				Thread.sleep(sleepTime);
			} catch (InterruptedException e) {
				getLogger().error(e.getMessage());
			}
		}
	}
	
	

	private Logger getLogger() {
		return LogManager.getLogger(this.getClass().getName());
	}
}
