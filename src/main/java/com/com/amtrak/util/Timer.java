package com.amtrak.util;

/*
 * 07/28/2017 Ron P/BB Add a name parameter to some constructors for debugging
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
import java.text.DateFormat;
import java.util.*;
import org.apache.logging.log4j.*;

/**
 * Utility class for implementing timers that perform an action at a specified time.
 *
 * Timed events, like threads, can be created in two different ways.  You (the developer)
 * can extend Timer and override the method "processTimeout()", or, you can create create
 * a TimeoutHandler object and pass it in the constructor to Timer.
 *
 * Just creating the timer causes it to be scheduled.  It can be cancelled by calling the
 * cancel() method.
 *
 * @author: John Hoffmann
 */
public class Timer implements TimeoutHandler {
	private static final List timers = Collections.synchronizedList(new LinkedList());
	private static Thread timerThread = new TimerThread();
	private static class TimerThread extends Thread {
		TimerThread() {
			super();
			if (Timer.daemon) {
				setName("TimerDaemonThread");
			} else {
				setName("TimerApplicationThread");
			}
			super.setDaemon(Timer.daemon);
			start();
		};
		public void run() {
			// call the static method in timer that actually implements the loop
			timerLoop();
		};
	};

			
	private boolean reoccurring = false;
	private int offsetType = Calendar.SECOND;
	private int offset = 0;
	private java.util.Calendar startTime = null;
	private TimeoutHandler timeoutHandler = null;
	private String nameTag = new String("Unnamed timer");
	private java.util.Calendar scheduledTime = null;
	private boolean separateThread = false;
	private static boolean daemon = true;

/**
 * Timer constructor comment.
 */
protected Timer() {
	super();
}
/**
 * Constructs a timer that runs once at a specific number of seconds from the current time (as specified by
 * the pOffset and pOffsetType values), executing in the timerloop's thread.
 *
 * @param pOffset int
 */
protected Timer(int pOffset) {
	super();
	
	setTimeoutHandler(null);
	setOffset(pOffset);
	setOffsetType(Calendar.SECOND);
	setStartTime(null);
	setReoccurring(false);
	setSeparateThread(false);

}
/**
 * Constructs a timer that runs once at a specific offset from the current time (as specified by
 * the pOffset and pOffsetType values), executing in the timerloop's thread.
 *
 * @param pOffset int
 * @param pOffsetType int
 */
protected Timer(int pOffset, int pOffsetType) {
	super();
	
	setTimeoutHandler(null);
	setOffset(pOffset);
	setOffsetType(pOffsetType);
	setStartTime(null);
	setReoccurring(false);
	setSeparateThread(false);

}
/**
 * Constructs a timer that runs at a specific offset from the current time (as specified by
 * the pOffset and pOffsetType values), executing in the timerloop's thread.
 *
 * @param pOffset int
 * @param pOffsetType int
 * @param paramStartTime java.util.Calendar
 * @param pReoccurring boolean
 */
protected Timer(int pOffset, int pOffsetType, boolean pReoccurring) {
	super();
	
	setTimeoutHandler(null);
	setOffset(pOffset);
	setOffsetType(pOffsetType);
	setStartTime(null);
	setReoccurring(pReoccurring);
	setSeparateThread(false);

}
/**
 * Constructs a timer that runs at a specific offset from the current time (as specified by
 * the pOffset and pOffsetType values).
 *
 * @param pOffset int
 * @param pOffsetType int
 * @param pReoccurring boolean
 * @param pSeparateThread boolean
 */
protected Timer(int pOffset, int pOffsetType, boolean pReoccurring, boolean pSeparateThread) {
	super();
	
	setTimeoutHandler(null);
	setOffset(pOffset);
	setOffsetType(pOffsetType);
	setStartTime(null);
	setReoccurring(pReoccurring);
	setSeparateThread(pSeparateThread);

}
/**
 * Constructs a timer that runs once at a specific number of seconds from the current time (as specified by
 * the pOffset and pOffsetType values), executing in the timerloop's thread.
 *
 * @param handler TimeoutHandler
 * @param pOffset int
 * @param pOffsetType int
 */
public Timer(TimeoutHandler handler, int pOffset) {
	super();
	
	setTimeoutHandler(handler);
	setOffset(pOffset);
	setOffsetType(Calendar.SECOND);
	setStartTime(null);
	setReoccurring(false);
	setSeparateThread(false);

}
public Timer(TimeoutHandler handler, int pOffset, String name) {
	super();
	
	setTimeoutHandler(handler);
	setOffset(pOffset);
	setOffsetType(Calendar.SECOND);
	setNameTag(name);
	setStartTime(null);
	setReoccurring(false);
	setSeparateThread(false);

}

/**
 * Constructs a timer that runs once at a specific offset from the current time (as specified by
 * the pOffset and pOffsetType values), executing in the timerloop's thread.
 *
 * @param handler 
 * @param pOffset int
 * @param pOffsetType int
 */
public Timer(TimeoutHandler handler, int pOffset, int pOffsetType) {
	super();
	
	setTimeoutHandler(handler);
	setOffset(pOffset);
	setOffsetType(pOffsetType);
	setStartTime(null);
	setReoccurring(false);
	setSeparateThread(false);

}
/**
 * Constructs a timer that runs at a specific offset from the current time (as specified by
 * the pOffset and pOffsetType values), executing in the timerloop's thread.
 *
 * @param handler 
 * @param pOffset int
 * @param pOffsetType int
 * @param paramStartTime java.util.Calendar
 * @param pReoccurring boolean
 * @param paramSeparateThread boolean
 */
public Timer(TimeoutHandler handler, int pOffset, int pOffsetType, boolean pReoccurring) {
	super();
	
	setTimeoutHandler(handler);
	setOffset(pOffset);
	setOffsetType(pOffsetType);
	setStartTime(null);
	setReoccurring(pReoccurring);
	setSeparateThread(false);

}
/**
 * Constructs a timer that runs at a specific offset from the current time (as specified by
 * the pOffset and pOffsetType values).
 *
 * @param handler 
 * @param pOffset int
 * @param pOffsetType int
 * @param paramStartTime java.util.Calendar
 * @param pReoccurring boolean
 * @param pSeparateThread boolean
 */
public Timer(TimeoutHandler handler, int pOffset, int pOffsetType, boolean pReoccurring, boolean pSeparateThread) {
	super();
	
	setTimeoutHandler(handler);
	setOffset(pOffset);
	setOffsetType(pOffsetType);
	setStartTime(null);
	setReoccurring(pReoccurring);
	setSeparateThread(pSeparateThread);


}
/**
 * Constructs a timer that runs once at a specified time. Equaivalent to
 * Timer(runnable, startTime, 0, Calendar.SECOND, false, false);
 *
 * @param pTimeoutHandler - the timeout handler
 * @param pStartTime java.util.Calendar
 */
public Timer(TimeoutHandler pTimeoutHandler, Calendar pStartTime) {
	super();
	
	setTimeoutHandler(pTimeoutHandler);
	setOffset(0);
	setOffsetType(Calendar.SECOND);
	setStartTime(pStartTime);
	setReoccurring(false);
	setSeparateThread(false);

}

public Timer(TimeoutHandler pTimeoutHandler, Calendar pStartTime, String name) {
	super();
	
	setTimeoutHandler(pTimeoutHandler);
	setOffset(0);
	setOffsetType(Calendar.SECOND);
	setStartTime(pStartTime);
	setNameTag(name);
	setReoccurring(false);
	setSeparateThread(false);

}

public void setNameTag(String name) {
	nameTag = name;
	
}

public String getNameTag() {
	return( nameTag );
	
}

/**
 * Constructs a timer that does not run in separate thread and is not reoccurring - equivalent to
 * Timer(runnable, startTime, offset, offsetType, false, false);
 *
 * @param handler 
 * @param pOffset int
 * @param pOffsetType int
 * @param pStartTime java.util.Calendar
 */
public Timer(TimeoutHandler handler, Calendar pStartTime, int pOffset, int pOffsetType) {
	super();
	
	setTimeoutHandler(handler);
	setOffset(pOffset);
	setOffsetType(pOffsetType);
	setStartTime(pStartTime);
	setReoccurring(false);
	setSeparateThread(false);

}
/**
 * Constructs a timer that does not run in separate thread - equivalent to
 * Timer(runnable, startTime, offset, offsetType, reoccuring, false);
 *
 * @param handler 
 * @param pOffset int
 * @param pOffsetType int
 * @param pStartTime java.util.Calendar
 * @param pReoccurring boolean
 */
public Timer(TimeoutHandler handler, Calendar pStartTime, int pOffset, int pOffsetType, boolean pReoccurring) {
	super();
	
	setTimeoutHandler(handler);
	setOffset(pOffset);
	setOffsetType(pOffsetType);
	setStartTime(pStartTime);
	setReoccurring(pReoccurring);
	setSeparateThread(false);

}
/**
 * Standard constructor for the Timer object.
 *
 * Other constructors typically invoke this constructor.
 *
 * @param handle
 * @param pOffset int
 * @param pOffsetType int
 * @param pStartTime java.util.Calendar
 * @param pReoccurring boolean
 * @param pSeparateThread boolean
 */
public Timer(TimeoutHandler handler, Calendar pStartTime, int pOffset, int pOffsetType, boolean pReoccurring, boolean pSeparateThread) {
	super();
	
	setTimeoutHandler(handler);
	setOffset(pOffset);
	setOffsetType(pOffsetType);
	setStartTime(pStartTime);
	setReoccurring(pReoccurring);
	setSeparateThread(pSeparateThread);

}
/**
 * Constructs a timer that runs once at a specified time for classes derived from Timer. Equaivalent to
 * Timer(null, startTime, 0, Calendar.SECOND, false, false);
 *
 * @param pStartTime java.util.Calendar
 */
protected Timer(Calendar pStartTime) {
	super();
	
	setTimeoutHandler(null);
	setOffset(0);
	setOffsetType(Calendar.SECOND);
	setStartTime(pStartTime);
	setReoccurring(false);
	setSeparateThread(false);

}
/**
 * Constructs a timer that does not run in separate thread and is not reoccurring - equivalent to
 * Timer(null, startTime, offset, offsetType, false, false);
 *
 * @param pOffset int
 * @param pOffsetType int
 * @param pStartTime java.util.Calendar
 */
protected Timer(Calendar pStartTime, int pOffset, int pOffsetType) {
	super();
	
	setTimeoutHandler(null);
	setOffset(pOffset);
	setOffsetType(pOffsetType);
	setStartTime(pStartTime);
	setReoccurring(false);
	setSeparateThread(false);

}
/**
 * Constructs a timer that does not run in separate thread - equivalent to
 * Timer(runnable, startTime, offset, offsetType, reoccuring, false);
 *
 * @param pOffset int
 * @param pOffsetType int
 * @param pStartTime java.util.Calendar
 * @param pReoccurring boolean
 */
protected Timer(Calendar pStartTime, int pOffset, int pOffsetType, boolean pReoccurring) {
	super();
	
	setTimeoutHandler(null);
	setOffset(pOffset);
	setOffsetType(pOffsetType);
	setStartTime(pStartTime);
	setReoccurring(pReoccurring);
	setSeparateThread(false);

}
/**
 * Standard constructor for the Timer object.
 *
 * Other constructors typically invoke this constructor.
 *
 * @param pOffset int
 * @param pOffsetType int
 * @param pStartTime java.util.Calendar
 * @param pReoccurring boolean
 * @param pSeparateThread boolean
 */
protected Timer(Calendar pStartTime, int pOffset, int pOffsetType, boolean pReoccurring, boolean pSeparateThread) {
	super();
	
	setTimeoutHandler(null);
	setOffset(pOffset);
	setOffsetType(pOffsetType);
	setStartTime(pStartTime);
	setReoccurring(pReoccurring);
	setSeparateThread(pSeparateThread);

}
/**
 * Adds this event to the list
 */
protected Logger getLogger() {
	return LogManager.getLogger(this.getClass().getName());
}

private void addToList() {
	
	synchronized (timers) {
		ListIterator i = timers.listIterator();
		while (i.hasNext()) {
			Timer t = (Timer) i.next();
			if (t.getScheduledTime().after(getScheduledTime())) {
				// back up one to insert this prior to the Timer t.
				i.previous();
				i.add(this);
				return;
			}
		}
		
		// if we got this far, we need to add it to the end of the list
		i.add(this);	
		
	}
	
}
/**
 * Cancel this event from being processed.
 */
public void cancel() {
	// remove this from the list
	removeFromList();
	
}
/**
 * Cancel all of the terminals
 */
public static void cancelAll() {

	synchronized (timers) {
		timers.clear();
	}
	
}
/**
 * For timers that get invoked in a separate thread, this function creates
 * a runnable object for the thread.
 * @return java.lang.Runnable
 */
private Runnable createRunnable() {
	return new Runnable() {
		public void run() { processTimeout(); };
	};
}
/**
 * Returns the number of units in the future the event should be scheduled for,
 * relative to the start time.  The type of units (hours, minutes, days, ...) is
 * specified by offsetType and its accessors.
 *
 * @return int - the number of units in the future the event should be scheduled for.
 */
protected int getOffset() {
	return offset;
}
/**
 * Returns the type of units (days, months, hours, seconds, etc.) returned contained
 * in the offset field.  These types corresponding to the Calendar class constants -
 * Calendar.DAY, Calendar.MINUTE, etc.
 *
 * @return int - the offset type.
 */
protected int getOffsetType() {
	return offsetType;
}
/**
 * Returns the time the event is scheduled for.
 * @return java.util.Calendar - the time the event is scheduled for.
 */
public java.util.Calendar getScheduledTime() {
	return scheduledTime;
}
/**
 * Calculates the amount of time (in milleseconds) to sleep prior to the next event.
 * @return long
 */
private static long getSleepAmount() {

	if (timers.size()>0) {
		Timer t = (Timer) timers.get(0);
		long wait = t.getScheduledTime().getTime().getTime() - System.currentTimeMillis();
		return Math.max(wait, 0);
	} else {
		return 24*60*60*1000;		// wait a day ...
	}

}
/**
 * Gets the first time the event should be scheduled.
 * @return java.util.Calendar
 */
protected java.util.Calendar getStartTime() {
	return startTime;
}
/**
 * Gets the TimeoutHandler that actually processes the timeout.
 *
 * @return TimeoutHandler - the handler implementing the interface.
 */
protected TimeoutHandler getTimeoutHandler() {
	return timeoutHandler;
}
/**
 * Gets the timer thread
 * @return java.lang.Thread
 */
public static Thread getTimerThread() {
	return timerThread;
}
/**
 * Returns whether or not the timer thread should run as a daemon.
 * @return boolean
 */
public static final boolean isDaemon() {
	return daemon;
}
/**
 * Returns true if the event is re-occuring - ie, if the event should be rescheduled
 * after the it has elapsed.
 * @return boolean - true, the event is reoccuring.
 */
public boolean isReoccurring() {
	return reoccurring;
}
/**
 * Returns true if the timeout should be invoked in a separate thread.
 * @return boolean
 */
protected boolean isSeparateThread() {
	return separateThread;
}
/**
 * Default processTimeout() method.
 *
 * Classes overriding Timer should implement this method, which will be called
 * everytime the timer expires.  The base class Timer() takes care of all of the
 * scheduling issues - this method should just perform the functionality needed to
 * process the timeout.
 *
 * This one calles the "processTimeout()" method of the TimeoutHandler passed in the creation.
 */
public void processTimeout() {
	if (getTimeoutHandler()!=null) {
		getTimeoutHandler().processTimeout();
	}
}
/**
 * Processes a timer event
 * @param t com.amtrak.util.Timer
 */
private static void processTimerEvent(Timer timer) {

	if (timer.isSeparateThread()) {
		Thread t = new Thread(timer.createRunnable());
		t.start();
	} else {
		timer.processTimeout();
	}

	timer.reschedule();
								
	
}
/**
 * Removes this timer from the list.
 */
private void removeFromList() {

	synchronized (timers) {
		timers.remove(this);
	}	
}
/**
 * rechedules this event for execution.
 *
 */
public void reschedule() {

	removeFromList();

	if (!isReoccurring()) {
		return;
	}

	if (getScheduledTime()==null) {
		throw new IllegalArgumentException("Timer.reschedule() called for an event that has not be scheduled");
	}

	getScheduledTime().add(getOffsetType(), getOffset());

	addToList();

	
}
/**
 * Adds this event to the list of timer events to be scheduled.
 */
public void schedule() {

	Calendar work = null;
	if (getStartTime()!= null) {
		work = (Calendar) getStartTime().clone();
	} else {
		work = Calendar.getInstance();
	}
	
	// reoccurring and oto's are handled slightly differently.
	//   for otos, the time of execution is always the start time plus the
	//   offset.
	//   for reoccuring, the first time of execution is either the start time, if
	//   it is after now, or the first occurrence of start plus the offset that is 
	//   after now.
	if (isReoccurring()) {
		Calendar now = Calendar.getInstance();
		now.add(Calendar.MILLISECOND, 10);	// add a little slop
		// before we go into an infinite loop, do a sanity check
		if (getOffset()<=0) {
			throw new IllegalArgumentException("Timer.schedule() - offset has to be > 0 for reoccurring events");
		}
		while (work.before(now)) {
			work.add(getOffsetType(), getOffset());
		}
		setScheduledTime(work);
		
	} else {
		// not reoccurring
		work.add(getOffsetType(), getOffset());
		setScheduledTime(work);
	}

	// add it to the list of timers (which is maintained in sorted orer)
	addToList();

	// see if we need to wake up the timer thread to reschedule stuff
	if ((timerThread!=Thread.currentThread()) && (timers.get(0)==this)) {
		timerThread.interrupt();
	}
	
}
/**
 * Sets the daemon property for the timer thread.
 */
public final static synchronized void setDaemon(boolean paramDaemon) {
	if (paramDaemon!=daemon) {
		daemon = paramDaemon;
	}
	timerThread.interrupt();
		
}
/**
 * Sets the offset - the number of units from the start time the event should wait
 * prior to invoking processTimout.
 * @param newOffset int - the delay time.
 */
protected void setOffset(int newOffset) {
	if (newOffset<0) {
		throw new IllegalArgumentException("setOffset(): illegal offset passed (" +
			                               newOffset + ")");
	}
	if (isReoccurring() && (newOffset==0)) {
		throw new IllegalArgumentException("setOffset():  event can not reoccur with a 0 offset (delay)");
	}
	offset = newOffset;
}
/**
 * Sets the type of offset - which needs to be one of the calendar constants.
 * @param newOffsetType int
 */
protected void setOffsetType(int newOffsetType) {
	switch (newOffsetType) {
		case Calendar.MILLISECOND:
		case Calendar.SECOND:
		case Calendar.MINUTE:
		case Calendar.HOUR:
		case Calendar.HOUR_OF_DAY:
		case Calendar.DAY_OF_MONTH:
		case Calendar.DAY_OF_WEEK:
		case Calendar.DAY_OF_WEEK_IN_MONTH:
		case Calendar.DAY_OF_YEAR:
		case Calendar.MONTH:
		case Calendar.YEAR:
			break;
		default:
			throw new IllegalArgumentException("setOffsetType() - invalid type passed (" +
												newOffsetType + ")");
	}
	offsetType = newOffsetType;
}
/**
 * Sets whether or not this event reoccurs
 * @param newReoccurring boolean - if true, event will reoccur.
 */
protected void setReoccurring(boolean newReoccurring) {
	if (newReoccurring && (getOffset()==0)) {
		throw new IllegalArgumentException("setReoccurring():  event can not reoccur with a 0 offset (delay)");
	}
	reoccurring = newReoccurring;
}
/**
 * Sets the time the should be scheduled.  
 * @param newScheduledTime java.util.Calendar
 */
protected synchronized void setScheduledTime(java.util.Calendar newScheduledTime) {

//	StringBuffer sb = new StringBuffer();
//	if (timeoutHandler != null) {
//		if (nameTag != null) {
//			sb.append(nameTag + ": ");
//		}
//	}
//	final ThreadLocal<DateFormat> THREADLOCAL_FORMAT = 
//			new ThreadLocal<DateFormat>() {
//				@Override protected DateFormat initialValue() {
//						return DateFormat.getDateTimeInstance();
//				}
//	};
	
//	String timeStr= THREADLOCAL_FORMAT.get().format(newScheduledTime.getTime());
//	sb.append(" : *** Setting scheduled time to: ");
//	sb.append(timeStr);
//	getLogger().info(sb);
	scheduledTime = newScheduledTime;
}
/**
 * Sets a flag indicating whether or not the timeout processing should be
 * done in a separate thread.
 * @param newSeparateThread boolean - true, a separate thread should be started.
 */
protected void setSeparateThread(boolean newSeparateThread) {
	separateThread = newSeparateThread;
}
/**
 * Set the base time the event should be scheduled.  The event will be scheduled
 * at the base time plus the offset.
 *
 * @param newStartTime java.util.Calendar
 */
protected void setStartTime(java.util.Calendar newStartTime) {
	startTime = newStartTime;
}
/**
 * Sets the handler to be invoked when the timeout occurs.
 * @param netTimeoutHandler TimeoutHandler
 */
protected void setTimeoutHandler(TimeoutHandler handler) {
	timeoutHandler = handler;
}
/**
 * This method implements the timer loop, essentially waiting until the
 * next timeout to wake up, then call the times for the appropriate timers.
 */
private static void timerLoop() {
	
	List expiredTimers = new ArrayList();

	// loop forever
	while (true) {

		// process the expired timers.
		//   copy all to a separate array (so that the timers list can be modified
		//   by the events called
		//   unlock the timers list
		//   process the events.
		Iterator i;
		Calendar now = Calendar.getInstance();
		expiredTimers.clear();
		synchronized (timers) {
			i = timers.iterator();
			while (i.hasNext()) {
				Timer t = (Timer) i.next();
				if (t.getScheduledTime().after(now)) {
					// unexpired timer
					break;
				}
				expiredTimers.add(t);
			}
		}

		// now process the expired timers.
		i = expiredTimers.iterator();
		while (i.hasNext()) {
			processTimerEvent((Timer) i.next());
		}

		// now sleep until the next event
		if (Thread.currentThread().isDaemon() == isDaemon()) {
			try {
				Thread.sleep(getSleepAmount());
			} catch (InterruptedException e) {};
		}

		// check to see if we are running as the proper thread type.
		//   if we aren't, switch
		if (Thread.currentThread().isDaemon() != isDaemon()) {
			// create a new timer thread, and exit this one
			timerThread = new TimerThread();
			return;
		}
	}

	
	
}
}
