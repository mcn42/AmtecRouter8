package com.amtrak.esb;

/**
 * Wrapper for AbastractRetryBean. Controls Retry's when Unable to connnect to
 * Arrow
 *
 * 07/27/2017 BB/Ron P SPR-U586 Modified Default retry and internal timer. Enhanced
 *                     Error message formats.
 */

import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRS;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Arrival;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Departure;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.messageevent.ReplyMessageEvent;
import com.amtrak.util.NoMarshallableAvailable;

/**
 * A bean to retry retry-able errors from Arrow.  
 * @author: Ron Ploeg / John Hoffmann
 */
public class OSRetryBean extends com.amtrak.messagebean.beans.AbstractRetryBean {
	public final static transient int DEFAULT_RETRIES = 3;
	public final static transient int DEFAULT_INTERVAL = 10; // 30; SPR-U587 Reduce retry time delay
	                                                         // Used in AbastractRetryBean
	private String[] retryableErrors = null;

	/**
 * ArrowOSRetryBean constructor comment.
 */
public OSRetryBean() {
	super();

	// set the default retry info
	setMaxRetries(DEFAULT_RETRIES);			
	setRetryInterval(DEFAULT_INTERVAL);		
}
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
public boolean retryRequest(com.amtrak.messageevent.ReplyMessageEvent messageEvent) {

	try {
		
		RetryTimerHandler handler;
		String retryMessage = "No data was returned From arrow after 1st request ";
		handler = (RetryTimerHandler) getRetryTimers().get(messageEvent.getRequestMessage().getMessageId());
		if (handler != null) {
			retryMessage = "No data was returned from Arrow after retry number " + handler.getRetryCount();
		}
		try {
			Object obj = messageEvent.getRequestMessage().getContents();
			if ( obj instanceof UpdateTrainStatusRQ ) {
				UpdateTrainStatusRQ uts = (UpdateTrainStatusRQ) obj;
				retryMessage = retryMessage + 
					" : OS update for Train : " + uts.getTrainStatusInfo().getTrainNumber() +
					" Location : " + uts.getTrainStatusInfo().getStation().getLocationCode() +"\n";
			}
		}
		catch (NoMarshallableAvailable e) {
			retryMessage = retryMessage +  " : Not able to show sent message info";
		}

		// nothing returned, retry it.
		if (messageEvent.getXmlSource()==null) {
			getLogger().error(retryMessage);
			return true;

		}
		
		Object reply = messageEvent.getXmlSource().getXmlBean();
		if (reply==null) {
			getLogger().error(retryMessage);
			return true;
		}

		if (reply instanceof UpdateTrainStatusRS) {
			UpdateTrainStatusRS osResponse  = (UpdateTrainStatusRS) reply;
			if (osResponse.getSuccess() == null) {
				return false;
			}
		}
	
	} catch (Exception e) {
		getLogger().error("Unexpected exception thrown while trying to parse message from Arrow", e);
	}
	return false;
}
	/**
	 * Gets the list of errors (returned from Arrow in an ErrorMessageRS) that can
	 * be retried.
	 * 
	 * @return - the list of errors that can be retried.
	 */
	public String[] getRetryableErrors() {
		return retryableErrors;
	}

	/**
	 * Sets the list of errors that can be retried.
	 * @param is - the list of error codes (returned by Arrow) that can be retried.
	 */
	public void setRetryableErrors(String[] is) {
		retryableErrors = is;
	}

	/**
	 * Formats OS request data for Display.
	 * @param uts
	 * @return
	 */
	private String formatOSContext(UpdateTrainStatusRQ uts) {
		StringBuffer b = new StringBuffer(" Train: ");
	   	b.append(uts.getTrainStatusInfo().getTrainNumber());
		b.append(" Loc: ");
		b.append(uts.getTrainStatusInfo().getStation().getLocationCode());
		b.append(" Run Date: ");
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
		return b.toString();
	}
	
	/* (non-Javadoc)
	 * @see com.amtrak.messagebean.beans.AbstractRetryBean#formatRetryExceededEvent(com.amtrak.messageevent.MessageEvent)
	 */
	protected MessageEvent formatRetryExceededEvent(ReplyMessageEvent event) {
		// we'll check the type of message returned.  Event contains either an ErrorMessageRS or
		//   OperationalStatusRS, we'll return it.  Otherwise, we'll format a new ErrorMessageRS
		//   response and include it.
		String timeoutMessage = "OS Update retry count (max=" + getMaxRetries() +  ") exceeded, sending error message for";
		try {
			Object obj = event.getRequestMessage().getContents();
			if ( obj instanceof UpdateTrainStatusRQ ) {
				UpdateTrainStatusRQ uts = (UpdateTrainStatusRQ) obj;
				timeoutMessage = timeoutMessage + formatOSContext(uts) + "\n";
			}
		}
		catch (NoMarshallableAvailable e) {
			timeoutMessage = timeoutMessage +  ": Not able to show sent message info\n";
		}
		getLogger().info(timeoutMessage);
		
		if (event.getXmlSource()!=null) {
			try {
				Object o = event.getXmlSource().getXmlBean();
				if ((o != null) &&
				    (o instanceof UpdateTrainStatusRS)) {
					return event;
				}
			} catch (Exception e) {
				getLogger().error("Unexpected " + 
								  e.getClass().getName() + 
								  " exception caught " +
								  " while trying to convert error response from Arrow", 
								  e);
			}
		}
		
		return event;
	}

}
