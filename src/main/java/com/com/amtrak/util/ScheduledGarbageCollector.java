/*
 * Created on Sep 9, 2003
 *
 * Copyright (c) Amtrak 2003
 */
package com.amtrak.util;

import java.util.Calendar;

/**
 * Utility class to schedule garbage collection.
 *  
 * * @author jhoffmann
  */
public class ScheduledGarbageCollector implements TimeoutHandler {

	/**
	 * Creates a timeout handler for garbage collecting
	 */
	public ScheduledGarbageCollector() {
		super();
	}

	/**
	 * Schedules a daily garbage collection at the time passed.
	 * @param time - time of day the collection should be done.
	 */
	public static void scheduleGarbageCollection(Calendar time) {
		
		ScheduledGarbageCollector gc = new ScheduledGarbageCollector();
		Timer t = new Timer(time, 24, Calendar.HOUR, true, true);
		t.setTimeoutHandler(gc);
		t.schedule();
	}
	/**
	 * Requests a garbage collection.
	 * @see com.amtrak.util.TimeoutHandler#processTimeout()
	 */
	public void processTimeout() {
		System.gc();
	}

}
