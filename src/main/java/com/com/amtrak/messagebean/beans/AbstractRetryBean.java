package com.amtrak.messagebean.beans;

/*
 * 07/28/2017 Ron P/BB SPR-U587 Added id field to Timer, useful for debugging.
 */
import java.text.DateFormat;
import java.util.Calendar;

import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Arrival;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Departure;
import com.amtrak.messagebean.*;
import com.amtrak.messageevent.*;
import com.amtrak.util.*;
/**
 * Insert the type's description here.
 * Creation date: (4/12/2003 8:37:19 AM)
 * @author: 
 */
public abstract class AbstractRetryBean extends AbstractMessagePipe {

	// class to handle timeouts
	public class RetryTimerHandler implements TimeoutHandler {
		private int retryCount = 0;
		private MessageEvent event;
		
		/*
		 * Debugging method for OS update retries.
		 */
		public String formatOSContext(MessageEvent msg) {
			StringBuffer b = new StringBuffer("");
		   	try {
				if (msg.getContents() instanceof UpdateTrainStatusRQ) {
					UpdateTrainStatusRQ uts = (UpdateTrainStatusRQ) msg.getContents();
					b.append(uts.getTrainStatusInfo().getTrainNumber());
					b.append(" ");
					b.append(uts.getTrainStatusInfo().getStation().getLocationCode());
					b.append(" ");
					b.append(uts.getTrainStatusInfo().getPassingDate().toXMLFormat());
					b.append(" Arr: ");
					
					Arrival arrival = uts.getTrainStatusInfo().getStatus().getArrival();
					if (arrival==null) {
						b.append("none");
					} else {
						b.append(arrival.getValue().toXMLFormat());
					}
					
					b.append(" Dep: ");
					
					Departure depart = uts.getTrainStatusInfo().getStatus().getDeparture();
					if (depart==null) {
						b.append("none");
					} else {
						b.append(depart.getValue().toXMLFormat());
					}
				}
			} catch (NoMarshallableAvailable e) {
				b.append("Unmarshallable message "); 
				b.append(" " );
				b.append(msg.getContentName());
			}
			return b.toString();
		}

		public synchronized void processTimeout() {
			if ((getRetryListener()!=null) && (event != null)) {
				getRetryListener().processMessage(event);
				retryCount++;
				//getLogger().info("*** AstractRetryBean.processTimeout : Retry incremented to: " + retryCount + " for " + formatOSContext(event));
			}
		};

		public void setEvent(MessageEvent theEvent) { event = theEvent; };
		public int getRetryCount() { return retryCount; };
	};
	private com.amtrak.messagebean.MessageListener fieldRetryListener = null;
	private int fieldRetryInterval = 5;
	private int fieldMaxRetries = 5;
	private final java.util.Map<Calendar, RetryTimerHandler> retryTimers = new java.util.HashMap<Calendar, RetryTimerHandler>();
/**
 * AbstractRetryBean constructor comment.
 */
public AbstractRetryBean() {
	super();
}
/**
 * Figures out the next time the request should be retried, based upon
 * the number of retries that have already occurred.
 *
 * The base implementation of this method just returns the retry interval.
 * Derived classes can implement more sophisticated algorighms if necessary, such
 * as increase the wait (retry interval) with each try.
 *
 * @return int - the number of seconds to wait.
 * @param retryNumber int - the retry number.
 */
protected int calculateNextInterval(int retryNumber) {
	return getRetryInterval();
}
/**
 * Formats a message event for retrying based upon the replyMessage triggering
 * the retry.
 *
 * Derived classes can override this method if needed.  The base implemention just
 * returns the original request.
 *
 * @return com.amtrak.messageevent.MessageEvent
 * @param sourceEvent com.amtrak.messageevent.ReplyMessageEvent
 */
protected MessageEvent formatMessageEvent(ReplyMessageEvent sourceEvent) {
	return sourceEvent.getRequestMessage();
}
/**
 * Gets the maxRetries property (int) value.
 * @return The maxRetries property value.
 * @see #setMaxRetries
 */
public int getMaxRetries() {
	return fieldMaxRetries;
}
/**
 * Gets the retryInterval property (int) value.
 * @return The retryInterval property value.
 * @see #setRetryInterval
 */
public int getRetryInterval() {
	return fieldRetryInterval;
}
/**
 * Gets the retryListener property (com.amtrak.messagebean.MessageListener) value.
 * @return The retryListener property value.
 * @see #setRetryListener
 */
public com.amtrak.messagebean.MessageListener getRetryListener() {
	return fieldRetryListener;
}
/**
 * Insert the method's description here.
 * Creation date: (4/12/2003 10:30:06 AM)
 * @return java.util.Map
 */
public final java.util.Map<Calendar, RetryTimerHandler> getRetryTimers() {
	return retryTimers;
}
/**
 * Processes a message event.
 *
 * This implementation:
 *   1) Checks to see if this is a reply message event.  If it isn't, it is
 *      just fired on.
 *   2) If it is, calls retryRequest() to see if the event should be retried.
 *   3) If it should be retried, it creates and schedules a RetryTimerHandler,
 *
 * @param event com.amtrak.messageevent.MessageEvent
 */
public MessageEvent processMessage(MessageEvent event) {

	// if it's not a reply, just pass it along.
	if (!(event instanceof ReplyMessageEvent)) {
		return fireMessageEvent(event);
	}

	// see if this should be retried
	//   the retryRequest() method in the derived class determines whether or not
	//   it should be retried.
	ReplyMessageEvent reply = (ReplyMessageEvent) event;

	final ThreadLocal<DateFormat> THREADLOCAL_FORMAT = 
			new ThreadLocal<DateFormat>() {
				@Override protected DateFormat initialValue() {
						return DateFormat.getDateTimeInstance();
				}
	};
		
	if (retryRequest(reply)) {
		String id = THREADLOCAL_FORMAT.get().format(reply.getRequestMessage().getMessageId().getTime());
		// create or find a handler for this event.
		RetryTimerHandler handler;
		handler = getRetryTimers().get(reply.getRequestMessage().getMessageId());
		if (handler == null) {
			handler = new RetryTimerHandler();
		}
		// If we've exceeded the retry count, were done here.
		if((getMaxRetries()>0) && (handler.getRetryCount() >= getMaxRetries())){
			event = formatRetryExceededEvent(reply);
			return fireMessageEvent(event);
		}
		
		MessageEvent replyEvent = formatMessageEvent(reply);
		getRetryTimers().put(reply.getRequestMessage().getMessageId(), handler);
		handler.setEvent(replyEvent);

		Timer timer = new Timer(handler, calculateNextInterval(handler.getRetryCount()), id);
		timer.schedule();
		return event;
		
	}

	return fireMessageEvent(event);
	
	
}
/**
 * Abstract method to be completed by derived classes.
 * 
 * This method will be called if the number of maximum number of retries is exceeded
 * without success.  The returned event will be fired to listeners.
 * 
 * @param event - the last reply.
 * @return - the event to be fired.
 */
protected abstract MessageEvent formatRetryExceededEvent(ReplyMessageEvent event);


/**
 * Abstract method to be completed by derived classes.
 *
 * Should return true if the message should be retried, false if the message passes
 * and should not be retried.
 *
 * @return boolean - true, message should be retried.
 *                   false, request was successful.
 *
 * @param messageEvent com.amtrak.messageevent.ReplyMessageEvent
 */
public abstract boolean retryRequest(com.amtrak.messageevent.ReplyMessageEvent messageEvent);
/**
 * Sets the maxRetries property (int) value.
 * @param maxRetries The new value for the property.
 * @see #getMaxRetries
 */
public void setMaxRetries(int maxRetries) {
	fieldMaxRetries = maxRetries;
}
/**
 * Sets the retryInterval property (int) value.
 * @param retryInterval The new value for the property.
 * @see #getRetryInterval
 */
public void setRetryInterval(int retryInterval) {
	fieldRetryInterval = retryInterval;
}
/**
 * Sets the retryListener property (com.amtrak.messagebean.MessageListener) value.
 * @param retryListener The new value for the property.
 * @see #getRetryListener
 */
public void setRetryListener(com.amtrak.messagebean.MessageListener retryListener) {
	fieldRetryListener = retryListener;
}
}
