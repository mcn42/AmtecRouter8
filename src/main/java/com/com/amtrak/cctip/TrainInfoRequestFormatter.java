/**
 * 
 * 04/24/2017 BB  SPR-U565 Minor changes for JAXB 2.0
 * 06/21/2019 BB  UN-1286 Change to support MARC trains in SED.
 */
package com.amtrak.cctip;

import com.amtrak.config.*;
import java.util.*;
import com.amtrak.messages.*;
import com.amtrak.messageevent.MessageEvent;
/**
 * Convert a TrainInfoRequest into a CetcConsistRequest.
 * Creation date: (1/9/2003 11:23:14 AM)
 * @author: 
 */
public class TrainInfoRequestFormatter extends com.amtrak.messagebean.AbstractMessageFormatter {
	protected transient java.beans.PropertyChangeSupport propertyChange;
	private com.amtrak.config.PSCCConfiguration PSCCConfig;
/**
 * TrainInfoRequestFormatter constructor comment.
 */
public TrainInfoRequestFormatter() {
	super();
}
/**
 * Look up the train and adjust the date backwards if necessary.
 * Creation date: (1/15/2003 4:15:09 PM)
 * @return java.util.Calendar
 * @param trainId java.lang.String
 * @param runDate java.util.Calendar
 */
private Calendar adjustDate(Calendar date, int daysBack) {

	if (daysBack == 0) return date;
	
	Calendar adjustedDate = (Calendar) date.clone();
	adjustedDate.add(Calendar.DATE, -daysBack);

	return adjustedDate;
}
/**
 * Look up the train and return the adjustment object if found.
 * Creation date: (1/15/2003 4:15:09 PM)
 * @return java.util.Calendar
 * @param trainId java.lang.String
 * @param runDate java.util.Calendar
 */
private ATSTrainDateAdjust findTrainAdjust(String rrCompany, String trainId) {

	trainId = trainId.trim();
	rrCompany = rrCompany.trim();
	if (rrCompany.length() < 1) {
		getLogger().error("Missing rr company");
		return null;
	}

	ATSTrainDateAdjust[] a = getPSCCConfig().getATSTrainDateAdjust();
	for (int i=0; i<a.length; i++) {
		if (trainId.equals(a[i].getTrain().trim())) {
			if (rrCompany.equalsIgnoreCase(a[i].getRRCompany())) {
				return a[i];
			}
		}
	}
	return null;
}
/**
 * Convert a TrainInfoRequest into a CetcConsistRequest.
 * Creation date: (1/9/2003 4:00:21 PM)
 * @param response com.amtrak.messageevent.MessageEvent
 */
private Object formatMessage(TrainInfoRequest in) {

//	try {
		com.amtrak.messages.ObjectFactory factory = new com.amtrak.messages.ObjectFactory();
		CetcConsistRequest out = factory.createCetcConsistRequest();

		// In SED territory, MARC Crew and consist are received from LMS via the ESB. 
		// To distinguish MARC trains from Amtrak the number 9 is prepended to the train number.
		// UN-1286 BB 06/21/2019
		if (in.getRRCompany().equals("MARC") )
			out.setTrainId("9"+in.getTrainName());
		else
			out.setTrainId(in.getTrainName());
		out.setDirection(in.getDirection());
		ATSTrainDateAdjust a = findTrainAdjust(in.getRRCompany(), in.getTrainName());
		if (a == null) {
			// no adjustment found, don't adjust the dates
			out.setConsistDate(in.getRunDate());
			out.setCrewDate(in.getRunDate());
		}
		else {
			// adjust the dates
			out.setConsistDate(adjustDate(in.getRunDate(), a.getArrowDaysBack()));
			out.setCrewDate(adjustDate(in.getRunDate(), a.getLMSDaysBack()));
		}
		
		return out;

// The try/catch is not needed per the compiler. 
//	} catch (javax.xml.bind.JAXBException jbe) {
//		getLogger().error("JAXBException occurred formatting CETCConsistRequest", jbe);
//	}
//	return null;
}
/**
 * Perform type specific processing of the message data.
 * Creation date: (1/16/2003 3:07:38 PM)
 * @param messageIn javax.xml.bind.MarshallableRootElement
 */
protected Object formatMessage(com.amtrak.messageevent.MessageEvent message) {

	try {
		TrainInfoRequest contents = (TrainInfoRequest) message.getContents();
		return formatMessage(contents);
	} 
	catch (Exception e) {
		getLogger().error("Unexpected message type", e);
	}
	return null;
}
/**
 * Insert the method's description here.
 * Creation date: (1/15/2003 3:31:27 PM)
 * @return com.amtrak.config.PSCCConfiguration
 */
public com.amtrak.config.PSCCConfiguration getPSCCConfig() {
	return PSCCConfig;
}
/**
 * Check that the message event is an expected type.
 * Creation date: (1/9/2003 4:00:21 PM)
 * @return boolean
 * @param response com.amtrak.messageevent.MessageEvent
 */
protected boolean isValidMessageType(com.amtrak.messageevent.MessageEvent message) {

	try {
		TrainInfoRequest request = (TrainInfoRequest) message.getContents();
		return true;
	} 
	catch (Exception e) {
		getLogger().error("Unexpected message type", e);
	}
	return false;
}
/**
 * Insert the method's description here.
 * Creation date: (1/15/2003 3:31:27 PM)
 * @param newPSCCConfig com.amtrak.config.PSCCConfiguration
 */
public void setPSCCConfig(com.amtrak.config.PSCCConfiguration newPSCCConfig) {
	PSCCConfig = newPSCCConfig;
}
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public com.amtrak.messageevent.MessageEvent processMessage(com.amtrak.messageevent.MessageEvent message) {

	if (!(isValidMessageType(message))) {
		getLogger().error("Programming error: received unexpected message event: " +
			      message.getClass().getName());
		return message;
	}

	Object output = formatMessage(message);
	MessageEvent outMessage = (MessageEvent) message.clone();
	outMessage.setContents(output);
	
	fireMessageEvent(outMessage);

	return message;
}
}
