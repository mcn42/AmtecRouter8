/**
 *
 * 04/24/2017 BB SPR-U565 Changes for JAXB 2.0
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.rdt;

import java.util.Calendar;

import org.apache.logging.log4j.*;
import com.amtrak.messages.*;
import com.amtrak.messageevent.*;
/**
 * Insert the type's description here.
 * Creation date: (1/13/2003 2:34:03 PM)
 * @author: 
 */
public class TrainInfoDuplicateMessageFilter
	extends com.amtrak.messagebean.AbstractDuplicateMessageFilter {
	/**
	 * TrainInfoDuplicateMessageFilter constructor comment.
	 */
	public TrainInfoDuplicateMessageFilter() {
		super();
	}
	/**
	 * Gets the logger.
	 * @return org.apache.log4j.Logger
	 */
	public org.apache.logging.log4j.Logger getLogger() {
		return LogManager.getLogger(TrainInfoDuplicateMessageFilter.class.getName());
	}
	/**
	 * Creates the key string.
	 * @return java.lang.String
	 * @param e com.amtrak.messageevent.MessageEvent
	 */
	protected java.lang.String keyString(com.amtrak.messageevent.MessageEvent e) {

		try {
			TrainInfo t = (TrainInfo) e.getContents();
			StringBuffer sb = new StringBuffer(t.getRRCompany().trim());
			sb.append("-");
			sb.append(t.getTrainName().trim());
			Calendar c = t.getRunDate();
			if (t.getRunDate()==null) {
				c = Calendar.getInstance();
				c.set(Calendar.HOUR,0);
				c.set(Calendar.MINUTE, 0);
				c.set(Calendar.SECOND, 0);
				c.set(Calendar.MILLISECOND, 0);
			} 
			sb.append("-");
			sb.append(c.getTime().toString());
			return sb.toString();
		} catch (Exception ex) {
			getLogger().error("Unable to generate key for train", ex);
		}

		return null;
	}
	/**
	 * Creates the match string.
	 * @return java.lang.String
	 * @param e com.amtrak.messageevent.MessageEvent
	 */
	protected java.lang.String matchString(com.amtrak.messageevent.MessageEvent e) {

		return e.getXmlSource().toString();

	}
	/* (non-Javadoc)
	 * @see com.amtrak.messagebean.AbstractDuplicateMessageFilter#handleDuplicateMessage(com.amtrak.messageevent.MessageEvent)
	 */
	protected void handleDuplicateMessage(MessageEvent message) {
		
		super.handleDuplicateMessage(message);
		
		try {
			TrainInfo trainInfo = (TrainInfo) message.getXmlSource().getXmlBean();
			
			getLogger().info("Duplicate TrainInfo message received for " +
								trainInfo.getRRCompany() + " " + trainInfo.getTrainName() + 
								", ignoring"); 
		} catch (Exception e) {}
	}

}
