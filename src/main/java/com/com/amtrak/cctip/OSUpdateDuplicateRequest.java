/*
 * Created on Oct 1, 2003
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 *
 * 04/24/2017 BB  SPR-U565 Minor changes for JAXB 2.0
 */
package com.amtrak.cctip;

import com.amtrak.messagebean.AbstractDuplicateMessageFilter;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.messages.OSUpdate;

/**
 * @author jhoffmann
 *
 * To change the template for this generated type comment go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
public class OSUpdateDuplicateRequest extends AbstractDuplicateMessageFilter {

	/**
	 * Constructor.
	 */
	public OSUpdateDuplicateRequest() {
		super();
	}

	/* (non-Javadoc)
	 * @see com.amtrak.messagebean.AbstractDuplicateMessageFilter#keyString(com.amtrak.messageevent.MessageEvent)
	 */
	protected String keyString(MessageEvent e) {
		try {
			OSUpdate rq = (OSUpdate) e.getXmlSource().getXmlBean();
			return rq.getRRCompany() + "." + rq.getTrainName();
		} catch (Exception ex) {
			getLogger().error("Message does not contain an OSUpdate request message");
		}
		return null;
	}

	/* (non-Javadoc)
	 * @see com.amtrak.messagebean.AbstractDuplicateMessageFilter#matchString(com.amtrak.messageevent.MessageEvent)
	 */
	protected String matchString(MessageEvent e) {
		try {
			OSUpdate rq = (OSUpdate) e.getContents();
			StringBuffer b = new StringBuffer();
			b.append(rq.getOSTime().getLocation());
			b.append(".");
			b.append(rq.getOSTime().getTrack());
			b.append(".");
			b.append(rq.getOSTime().getTime().getTime().toString());
			
			return b.toString();
		} catch (Exception ex) {
			getLogger().error("Message does not contain a valid OSUpdate request message");
		}
		return null;
	}

	/* (non-Javadoc)
	 * @see com.amtrak.messagebean.AbstractDuplicateMessageFilter#handleNotDuplicateMessage(com.amtrak.messageevent.MessageEvent)
	 */
	protected void handleDuplicateMessage(MessageEvent message) {
		super.handleDuplicateMessage(message);
		try {
			OSUpdate rq = (OSUpdate) message.getXmlSource().getXmlBean();
			getLogger().info("Duplicate OSUpdate request for " + rq.getRRCompany() +
							" " + rq.getTrainName() + " at " +
							rq.getOSTime().getLocation() + ", ignoring");
		} catch (Exception ex) {
			getLogger().error("Message does not contain an OSUpdate request message");
		}
		
	}

}
