package com.amtrak.messagebean.beans;

/*
 *  07/28/2017 BB/Ron P SPR-U588 Fix timeout issue. Retry all OS time messages.
 *  01/11/2022 BB  UN-2495 update to log4j2
 */
import java.text.DateFormat;

import org.apache.logging.log4j.*;

import com.amtrak.TrainInfov2.TrainInfoRQ;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ;
import com.amtrak.messagebean.*;
import com.amtrak.messageevent.*;
import com.amtrak.util.*;
/**
 * Insert the type's description here.
 * Creation date: (3/18/2002 3:46:51 PM)
 * @author: 
 */
public class TimedRequest extends com.amtrak.messagebean.AbstractMessagePipe  {
	private com.amtrak.messagebean.AbstractServerInterface fieldServerInterface = null;
	private int fieldTimeoutMilles = 0;
	private com.amtrak.messageevent.RequestMessageEvent request = null;

	private class RequestTimer implements TimeoutHandler {
		private RequestMessageEvent requestInProgress;
		public RequestTimer(RequestMessageEvent theRequest) {
			requestInProgress = theRequest;
		};
		public void processTimeout() {
			doProcessTimeout(requestInProgress);
		};
	};
	private java.lang.String interfaceName = null;
/**
 * TimedRequest constructor comment.
 */
public TimedRequest() {
	super();
	interfaceName = getClass().getName();
}
/**
 * Called when a timer expires.
 *
 */
private void doProcessTimeout(RequestMessageEvent myRequest) {
	RequestMessageEvent request;

	// SPR-U588 - The commented code below short circuits the timeout by skipping 
	// the timeout processing code if the request timed out is not the most recent request. 
	// Thus if multiple requests are queued, The timed out message is not resent. Maybe 
	// there was a reason for this, so keep the code here.
	/* 
	// first, flag that a timeout occurred.
	synchronized (this) {
		request = getRequest();
		getLogger().info("Request = (" + request.getMessageId().getTime() + ") MyRequest = (" + myRequest.getMessageId().getTime() + ")" );
		if (request==myRequest) {
			setRequest(null);
		} else {
			// already processed, onto the next
			return;
		}
	}
	*/

	if (getLogger().isDebugEnabled()) getLogger().debug ("TimedRequest.doProcessTimeout()");

	// now, process the timeout
	if (getServerInterface()!=null) {
		String timeoutMessage = getServerInterface().getClass().getName() + ": request timed out";
			
		try {
			Object obj = myRequest.getContents();
			if ( obj instanceof UpdateTrainStatusRQ ) {
				UpdateTrainStatusRQ uts = (UpdateTrainStatusRQ) obj;
				timeoutMessage = timeoutMessage + 
					": OS times update for: Train : " + uts.getTrainStatusInfo().getTrainNumber() +
					" Location : " + uts.getTrainStatusInfo().getStation().getLocationCode();
			}
			else if (obj instanceof TrainInfoRQ) {
			TrainInfoRQ ti = (TrainInfoRQ) obj;
				timeoutMessage = timeoutMessage + 
					"Train consist request for: Train : " + ti.getTrainInfo().getTrain().get(0).getTrainNumber();
			}
		}
		catch (NoMarshallableAvailable e) {
			timeoutMessage = timeoutMessage +  "Not able to show sent message info";
		}
			
		getLogger().error(timeoutMessage);

		ReplyMessageEvent reply = new ReplyMessageEvent(this, getInterfaceName());
		reply.setRequestMessage(myRequest);
		reply.setSatisfied(false);
		reply.setErrorMessage(timeoutMessage);
		reply.setXmlSource(null);
		reply.setContentName(ReplyMessageEvent.REQUEST_FAILED);

		fireMessageEvent(reply);

		getServerInterface().processTimeout();
	}
	
				
}
/**
 * Insert the method's description here.
 * Creation date: (3/18/2002 4:57:13 PM)
 * @return java.lang.String
 */
public java.lang.String getInterfaceName() {
	return interfaceName;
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
 * Insert the method's description here.
 * Creation date: (3/18/2002 4:37:53 PM)
 * @return com.amtrak.messageevent.RequestMessageEvent
 */
private com.amtrak.messageevent.RequestMessageEvent getRequest() {
	return request;
}
/**
 * Gets the serverInterface property (com.amtrak.messagebean.RequestorServerInterface) value.
 * @return The serverInterface property value.
 * @see #setServerInterface
 */
public com.amtrak.messagebean.AbstractServerInterface getServerInterface() {
	return fieldServerInterface;
}
/**
 * Gets the timeoutMilles property (int) value.
 * @return The timeoutMilles property value.
 * @see #setTimeoutMilles
 */
public int getTimeoutMilles() {
	return fieldTimeoutMilles;
}
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public MessageEvent processMessage(MessageEvent message) {

	// is this a request - if not, through it away
	if (!(message instanceof RequestMessageEvent)) {
		return message;
	}

	RequestMessageEvent saveRequest = (RequestMessageEvent) message;
	
	// delegate the message handling 
	if (getServerInterface()!=null) {

		// save the request for the timeout handler to match
		synchronized(this) {
			setRequest(saveRequest);
		}
		
		// set a timer
		Timer t = null;
		if (getTimeoutMilles()>0) {
			t = new Timer(new RequestTimer(request), 
								getTimeoutMilles(), 
								java.util.Calendar.MILLISECOND);
			final ThreadLocal<DateFormat> THREADLOCAL_FORMAT = 
					new ThreadLocal<DateFormat>() {
						@Override protected DateFormat initialValue() {
								return DateFormat.getDateTimeInstance();
						}
			};
			String id = THREADLOCAL_FORMAT.get().format(getRequest().getMessageId().getTime());
			t.setNameTag(id);
			t.schedule();
		}

		// issue the request
		boolean success = true;
		String errorMessage = null;
		try {
			getServerInterface().sendRequest(request.getXmlSource());
		}
		catch (ServerInterfaceException e) {
			success = false;
			errorMessage = e.getMessage();
			getLogger().error(errorMessage, e);
		}

		// we're back, cancel the timer.
		synchronized (this) {
			if (getRequest()==null) {
				// timer already fired.  Just return
				return message;
			} else {
				// request was satisfied before time went off (normal path)
				if (t!=null) {
					t.cancel();
				}
				setRequest(null);
			}
		}

		// create and fire a reply
		ReplyMessageEvent reply = new ReplyMessageEvent(this, getInterfaceName());
		reply.setRequestMessage(saveRequest);
		reply.setSatisfied(success); 
		if (success) {
			if (getLogger().isDebugEnabled()) getLogger().debug(getServerInterface().getClass().getName() + ": request succeeded");
			reply.setErrorMessage(null);
			reply.setXmlSource(getServerInterface().getData());
			if (getServerInterface().getData() != null) {
				reply.setContentName(getServerInterface().getData().getClass().getName());
			}
		} else {
			if (getLogger().isDebugEnabled()) getLogger().debug(getServerInterface().getClass().getName() + ": request failed: " + errorMessage);
			reply.setErrorMessage(errorMessage);
			reply.setXmlSource(null);
			reply.setContentName(ReplyMessageEvent.REQUEST_FAILED);
		}
		fireMessageEvent(reply);
		
	}
	return message;
}
/**
 * Insert the method's description here.
 * Creation date: (3/18/2002 4:57:13 PM)
 * @param newInterfaceName java.lang.String
 */
public void setInterfaceName(java.lang.String newInterfaceName) {
	interfaceName = newInterfaceName;
}
/**
 * Insert the method's description here.
 * Creation date: (3/18/2002 4:37:53 PM)
 * @param newRequest com.amtrak.messageevent.RequestMessageEvent
 */
private void setRequest(com.amtrak.messageevent.RequestMessageEvent newRequest) {
	request = newRequest;
}
/**
 * Sets the serverInterface property (com.amtrak.messagebean.RequestorServerInterface) value.
 * @param serverInterface The new value for the property.
 * @see #getServerInterface
 */
public void setServerInterface(com.amtrak.messagebean.AbstractServerInterface serverInterface) {
	fieldServerInterface = serverInterface;
}
/**
 * Sets the timeoutMilles property (int) value.
 * @param timeoutMilles The new value for the property.
 * @see #getTimeoutMilles
 */
public void setTimeoutMilles(int timeoutMilles) {
	fieldTimeoutMilles = timeoutMilles;
}
}
