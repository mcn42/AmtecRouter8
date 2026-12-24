/*
 * Created on Dec 18, 2003
 *
 */
package com.amtrak.esb;

import java.util.Calendar;

import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ;
import com.amtrak.messagebean.beans.AbstractDelayBean;
import com.amtrak.messageevent.MessageEvent;

/**
 * @author jhoffmann
 *
 * Schedules an OS request to processed at a specific time.
 */
public class OSRequestScheduler extends AbstractDelayBean {

	/**
	 * 
	 */
	public OSRequestScheduler() {
		super();
	}

	/* (non-Javadoc)
	 * @see com.amtrak.messagebean.beans.AbstractDelayBean#scheduleMessage(com.amtrak.messageevent.MessageEvent)
	 */
	public Calendar scheduleMessage(MessageEvent message) {
		
		Calendar c = Calendar.getInstance();
		
		try {
			UpdateTrainStatusRQ os = (UpdateTrainStatusRQ) message.getContents();
			if (os.getTrainStatusInfo().getStatus().getArrival() != null) {
				c.set(Calendar.HOUR_OF_DAY, os.getTrainStatusInfo().getStatus().getArrival().getValue().getHour());
				c.set(Calendar.MINUTE, os.getTrainStatusInfo().getStatus().getArrival().getValue().getMinute());
			} else if (os.getTrainStatusInfo().getStatus().getDeparture() != null) {
				c.set(Calendar.HOUR_OF_DAY, os.getTrainStatusInfo().getStatus().getDeparture().getValue().getHour());
				c.set(Calendar.MINUTE, os.getTrainStatusInfo().getStatus().getDeparture().getValue().getMinute());
			}
			c.set(Calendar.SECOND, 30);
			c.set(Calendar.MILLISECOND, 0);
			return c;
		} catch (Exception e) {
			getLogger().error("Invalid message type", e);
		}

		return null;
	}

}
