/*
 * Created on Dec 18, 2003
 *
 * 
 */
package com.amtrak.messagebean.beans;

import java.util.Calendar;

import com.amtrak.messagebean.AbstractMessagePipe;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.util.TimeoutHandler;
import com.amtrak.util.Timer;

/**
 * @author jhoffmann
 *
 * Message bean that schedules a message to be fired in the future.
 * 
 */
public abstract class AbstractDelayBean extends AbstractMessagePipe {

	/**
	 * @author jhoffmann
	 *
	 * Timeout handler for AbstractDelayBean.
	 */
	public class ScheduledFireEvent implements TimeoutHandler {
		
		MessageEvent event;

		public ScheduledFireEvent(MessageEvent theEvent) {
			super();
			event = theEvent;
		}
		
		public void processTimeout() {
			fireMessageEvent(event);	
		}
	};
	
	/**
	 * Constructor.
	 */
	public AbstractDelayBean() {
		super();
	}

	/* (non-Javadoc)
	 * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
	 */
	public MessageEvent processMessage(MessageEvent message) {
		Calendar c = scheduleMessage(message);
		if (c != null) {
			if (c.after(Calendar.getInstance())) {
				TimeoutHandler toh = new ScheduledFireEvent(message);
				Timer t = new Timer(toh, c);
				t.schedule();
			} else {
				fireMessageEvent(message);
			}
		}
		return message;
	}
	
	abstract public Calendar scheduleMessage(MessageEvent message);

	/* (non-Javadoc)
	 * Makes the fireEvent synchronized.
	 * @see com.amtrak.messagebean.AbstractMessagePipe#fireMessageEvent(com.amtrak.messageevent.MessageEvent)
	 */
	protected synchronized MessageEvent fireMessageEvent(MessageEvent event) {
		return super.fireMessageEvent(event);
	}

}
