package com.amtrak.messagebean.beans;

import com.amtrak.messagebean.*;
import com.amtrak.messageevent.*;
/**
 * Insert the type's description here.
 * Creation date: (12/6/2001 5:40:31 PM)
 * @author: 
 */
public class JunitTestPipe extends AbstractMessagePipe implements Controllable {
	private boolean processed = false;

	private static int globalProcessedCount = 0;
	private int countProcessed = 0;
	private static int globalControlCount = 0;
	private boolean controlProcessed = false;
	private int countControlsProcessed = 0;
	private int sequenceNumber = -1;
	private int controlSequenceNumber = 0;
	private boolean consumeControls = false;
	private com.amtrak.messageevent.MessageEvent lastMessage = null;
/**
 * JunitTestListener constructor comment.
 */
public JunitTestPipe() {
	super();
}
/**
 * Clears the flags and counts for this message listener.
 */
public void clear() {
	setControlProcessed(false);
	setProcessed(false);
	setCountControlsProcessed(0);
	setCountProcessed(0);
}
/**
 * Clears the count of countrol messages processed by all JunitTestListeners
 */
public static void clearGlobalControlCount() {
	globalControlCount=0;
}
/**
 * Clears the count processed by all JunitTestListeners
 */
public static void clearGlobalProcessedCount() {
	globalProcessedCount=0;
}
/**
 * Insert the method's description here.
 * Creation date: (1/17/2002 10:56:57 AM)
 * @return int
 */
protected int getControlSequenceNumber() {
	return controlSequenceNumber;
}
/**
 * Returns and clears the number of control messages processed by this bean.
 * @return int
 */
public int getCountControlsProcessed() {
	int returnValue = countControlsProcessed;
	setCountControlsProcessed(0);
	return returnValue;
}
/**
 * Returns and clears the count of messages processed by this bean.
 * @return int
 */
public int getCountProcessed() {
	int returnValue = countProcessed;
	setCountProcessed(0);
	return returnValue;
}
/**
 * Insert the method's description here.
 * Creation date: (1/17/2002 10:50:54 AM)
 * @return int
 */
public static int getGlobalControlCount() {
	return globalControlCount;
}
/**
 * Returns the global count of processed messages
 * @return int
 */
public static int getGlobalProcessedCount() {
	return globalProcessedCount;
}
/**
 * Insert the method's description here.
 * Creation date: (2/26/2002 4:00:07 PM)
 * @return com.amtrak.messageevent.MessageEvent
 */
public com.amtrak.messageevent.MessageEvent getLastMessage() {
	return lastMessage;
}
/**
 * Insert the method's description here.
 * Creation date: (1/17/2002 10:56:38 AM)
 * @return int
 */
protected int getSequenceNumber() {
	return sequenceNumber;
}
/**
 * Insert the method's description here.
 * Creation date: (1/17/2002 12:59:35 PM)
 * @return boolean
 */
public boolean isConsumeControls() {
	return consumeControls;
}
/**
 * Insert the method's description here.
 * Creation date: (1/17/2002 10:52:19 AM)
 * @return boolean
 */
public boolean isControlProcessed() {
	boolean returnValue = controlProcessed;
	setControlProcessed(false);
	return returnValue;
}
/**
 * Insert the method's description here.
 * Creation date: (12/6/2001 5:40:59 PM)
 * @return boolean
 */
public boolean isProcessed() {
	boolean returnValue = processed;
	processed = false;
	return returnValue;
}
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public boolean processControlMessage(ControlMessageEvent message) {

	globalControlCount++;
	countControlsProcessed++;
	setControlProcessed(true);
	setControlSequenceNumber(getGlobalControlCount());
	
	return isConsumeControls();
}
/**
 * Returns true if this is processed before the other, to test
 * sequencing.
 *
 * @return boolean
 * @param other com.amtrak.messagebean.beans.JunitTestListener
 */
public boolean processedBefore(JunitTestListener other) {

	// if we are processed, we can't be processed before
	if (getSequenceNumber()==-1) {
		return false;
	}

	if (other.getSequenceNumber()==-1) {
		return false;
	}


	// base it upon the sequence number
	return (getSequenceNumber()<other.getSequenceNumber());
}
/**
 * Returns true if this is processed before the other, to test
 * sequencing.
 *
 * @return boolean
 * @param other com.amtrak.messagebean.beans.JunitTestListener
 */
public boolean processedBefore(JunitTestPipe other) {

	// if we are processed, we can't be processed before
	if (getSequenceNumber()==-1) {
		return false;
	}

	if (other.getSequenceNumber()==-1) {
		return false;
	}


	// base it upon the sequence number
	return (getSequenceNumber()<other.getSequenceNumber());
}
/**
 * Returns true if this processed the control message prior to other,
 * to test sequencing.
 *
 * @return boolean
 * @param other com.amtrak.messagebean.beans.JunitTestListener
 */
public boolean processedControlBefore(JunitTestListener other) {

	// if we are processed, we can't be processed before
	if (getControlSequenceNumber()==-1) {
		return false;
	}

	if (other.getControlSequenceNumber()==-1) {
		return false;
	}


	// base it upon the sequence number
	return (getControlSequenceNumber()<other.getControlSequenceNumber());
}
/**
 * Returns true if this processed the control message prior to other,
 * to test sequencing.
 *
 * @return boolean
 * @param other com.amtrak.messagebean.beans.JunitTestListener
 */
public boolean processedControlBefore(JunitTestPipe other) {

	// if we are processed, we can't be processed before
	if (getControlSequenceNumber()==-1) {
		return false;
	}

	if (other.getControlSequenceNumber()==-1) {
		return false;
	}


	// base it upon the sequence number
	return (getControlSequenceNumber()<other.getControlSequenceNumber());
}
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public MessageEvent processMessage(MessageEvent message) {

	globalProcessedCount++;
	countProcessed++;
	setProcessed(true);
	setSequenceNumber(getGlobalProcessedCount());
	setLastMessage(message);
	
	return fireMessageEvent(message);
}
/**
 * Insert the method's description here.
 * Creation date: (1/17/2002 12:59:35 PM)
 * @param newConsumeControls boolean
 */
public void setConsumeControls(boolean newConsumeControls) {
	consumeControls = newConsumeControls;
}
/**
 * Insert the method's description here.
 * Creation date: (1/17/2002 10:52:19 AM)
 * @param newControlProcessed boolean
 */
private void setControlProcessed(boolean newControlProcessed) {
	controlProcessed = newControlProcessed;
}
/**
 * Insert the method's description here.
 * Creation date: (1/17/2002 10:56:57 AM)
 * @param newControlSequenceNumber int
 */
private void setControlSequenceNumber(int newControlSequenceNumber) {
	controlSequenceNumber = newControlSequenceNumber;
}
/**
 * Insert the method's description here.
 * Creation date: (1/17/2002 10:55:06 AM)
 * @param newCountControlsProcessed int
 */
private void setCountControlsProcessed(int newCountControlsProcessed) {
	countControlsProcessed = newCountControlsProcessed;
}
/**
 * Insert the method's description here.
 * Creation date: (1/17/2002 10:49:34 AM)
 * @param newCountProcessed int
 */
private void setCountProcessed(int newCountProcessed) {
	countProcessed = newCountProcessed;
}
/**
 * Insert the method's description here.
 * Creation date: (1/17/2002 10:50:54 AM)
 * @param newGlobalControlCount int
 */
protected static void setGlobalControlCount(int newGlobalControlCount) {
	globalControlCount = newGlobalControlCount;
}
/**
 * Insert the method's description here.
 * Creation date: (1/17/2002 10:47:06 AM)
 * @param newGlobalProcessedCount int
 */
protected static void setGlobalProcessedCount(int newGlobalProcessedCount) {
	globalProcessedCount = newGlobalProcessedCount;
}
/**
 * Insert the method's description here.
 * Creation date: (2/26/2002 4:00:07 PM)
 * @param newLastMessage com.amtrak.messageevent.MessageEvent
 */
public void setLastMessage(com.amtrak.messageevent.MessageEvent newLastMessage) {
	lastMessage = newLastMessage;
}
/**
 * Insert the method's description here.
 * Creation date: (12/6/2001 5:40:59 PM)
 * @param newProcessed boolean
 */
private void setProcessed(boolean newProcessed) {
	processed = newProcessed;
}
/**
 * Insert the method's description here.
 * Creation date: (1/17/2002 10:56:38 AM)
 * @param newSequenceNumber int
 */
private void setSequenceNumber(int newSequenceNumber) {
	sequenceNumber = newSequenceNumber;
}
}
