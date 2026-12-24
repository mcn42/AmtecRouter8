/*
 * Created on Dec 19, 2003
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package com.amtrak.esb;

import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Arrival;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Departure;
import com.amtrak.messagebean.AbstractDuplicateMessageFilter;
import com.amtrak.messageevent.MessageEvent;

/**
 * @author Ron Ploeg / John Hoffmann
 *
 * To change the template for this generated type comment go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
public class OSDuplicateFilter extends AbstractDuplicateMessageFilter {

	/**
	 * Constructor
	 */
	public OSDuplicateFilter() {
		super();
	}

	/* (non-Javadoc)
	 * @see com.amtrak.messagebean.AbstractDuplicateMessageFilter#keyString(com.amtrak.messageevent.MessageEvent)
	 */
	protected String keyString(MessageEvent e) {

		StringBuffer b = new StringBuffer();
		UpdateTrainStatusRQ os = null;
		try {
			os = (UpdateTrainStatusRQ) e.getContents();
			b.append(os.getTrainStatusInfo().getTrainNumber());
			b.append(" ");
			b.append(os.getTrainStatusInfo().getStation().getLocationCode());
			b.append(" ");
			b.append(os.getTrainStatusInfo().getPassingDate().toXMLFormat());
		} catch (Exception ex) {
			getLogger().error("Not an UpdateTrainStatusRQ message", ex);
			return null;
		}
		
		return b.toString();
	}

	/* (non-Javadoc)
	 * @see com.amtrak.messagebean.AbstractDuplicateMessageFilter#matchString(com.amtrak.messageevent.MessageEvent)
	 */
	protected String matchString(MessageEvent e) {
		StringBuffer b = new StringBuffer();
		UpdateTrainStatusRQ os = null;
		try {
			os = (UpdateTrainStatusRQ) e.getContents();
			b.append(os.getTrainStatusInfo().getTrainNumber());
			b.append(" ");
			b.append(os.getTrainStatusInfo().getStation().getLocationCode());
			b.append(" ");
			b.append(os.getTrainStatusInfo().getPassingDate().toXMLFormat());
			b.append(" Arr: ");
			
			Arrival arrival = os.getTrainStatusInfo().getStatus().getArrival();
			if (arrival==null) {
				b.append("none");
			} else {
				b.append(arrival.getValue().toXMLFormat());
			}
			
			b.append(" Dep: ");
			
			Departure depart = os.getTrainStatusInfo().getStatus().getDeparture();
			if (depart==null) {
				b.append("none");
			} else {
				b.append(depart.getValue().toXMLFormat());
			}
		} catch (Exception ex) {
			getLogger().error("Not an UpdateTrainStatusRQ message", ex);
			return null;
		}
		
		return b.toString();
	}

}
