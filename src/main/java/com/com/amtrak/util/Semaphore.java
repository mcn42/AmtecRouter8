package com.amtrak.util;

/**
 * Implements a simple semphore.  Threads can wait for the semphore to
 * be fired by calling Semaphore.waitForSemaphore.  Those threads can be
 * released by a thread calling fireSemaphore().
 *
 * @author:
 *  John Hoffmann
 *  
 */
public class Semaphore {
/**
 * Semaphore constructor comment.
 */
public Semaphore() {
	super();
}
/**
 * Wakes anybody waiting for this semaphore up.
 */
public synchronized void fireSemaphore() {
	notifyAll();
}
/**
 * Wait for the semaphore to be flagged.
 */
public synchronized void waitForSemaphore() {
	
	boolean done=false;
	while (!done) {
		try {
			wait();
			done = true;
		} catch (InterruptedException ie) {};
	}
}
}
