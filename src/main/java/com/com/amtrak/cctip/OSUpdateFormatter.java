/**
 * 
 * 04/24/2017 BB  SPR-U565 Minor changes for JAXB 2.0
 * 06/21/2019 BB  UN-1286 Change to support MARC trains in SED.
 */
package com.amtrak.cctip;

import java.util.Calendar;

import javax.xml.bind.*;
import com.amtrak.messages.*;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.messageevent.RequestMessageEvent;
/**
 * Insert the type's description here.
 * Creation date: (1/9/2003 11:22:40 AM)
 * @author: 
 */
public class OSUpdateFormatter extends com.amtrak.messagebean.AbstractMessageFormatter {
/**
 * OSUpdateFormatter constructor comment.
 */
public OSUpdateFormatter() {
	super();
}
/**
 * Convert an OSUpdate into a CetcOsTimesRequest.
 * Creation date: (1/10/2003 2:48:25 PM)
 * @param response com.amtrak.messageevent.MessageEvent
 */
private Object formatMessage(OSUpdate in) {

//  try {
        ObjectFactory factory = new ObjectFactory();
        CetcOsTimesRequest out = factory.createCetcOsTimesRequest();

        OSTime ost = in.getOSTime();
        out.setLocation(ost.getLocation());
        out.setTrack(ost.getTrack());
        Calendar c = ost.getTime();
      
        out.setTime(ost.getTime());
        out.setOSType("OS");
        // In SED territory, MARC OS times are reported to Arrow via the ESB. 
		// To distinguish MARC trains from Amtrak the number 9 is prepended to the train number.
		// UN-1286 BB 06/21/2019
        if( in.getRRCompany().equals("MARC"))
        	out.setTrainId("9"+in.getTrainName());
        else
        	out.setTrainId(in.getTrainName());
 
        return out;
//	} catch (JAXBException jbe) {
//      getLogger().error("JAXB exception thrown creating bean", jbe);
//      return null;
//  }
}
/**
 * Perform type specific processing of the message data.
 * Creation date: (1/16/2003 2:55:34 PM)
 * @param messageIn javax.xml.bind.MarshallableRootElement
 */
protected Object formatMessage(com.amtrak.messageevent.MessageEvent message) {

	try {
		OSUpdate contents = (OSUpdate) message.getContents();
		return formatMessage(contents);
	} 
	catch (Exception e) {
		getLogger().error("Unexpected message type", e);
	}
	
	return null;
}
/**
 * Check that the message event is an expected type.
 * Creation date: (1/10/2003 2:48:25 PM)
 * @return boolean
 * @param response com.amtrak.messageevent.MessageEvent
 */
protected boolean isValidMessageType(com.amtrak.messageevent.MessageEvent message) {

	try {
		OSUpdate request = (OSUpdate) message.getContents();
		return true;
	} 
	catch (Exception e) {
		getLogger().error("Unexpected message type", e);
	}
	return false;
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
	MessageEvent outMessage = null;
	if (message instanceof RequestMessageEvent) {
		outMessage = (MessageEvent) message.clone();
	} else {
		outMessage =  new RequestMessageEvent(message);
	}
	outMessage.setContents(output);
	fireMessageEvent(outMessage);

	return message;
}
}
