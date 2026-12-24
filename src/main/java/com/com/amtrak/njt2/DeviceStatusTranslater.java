/**
 * 04/24/2017 BB  SPR-U565 Cloned from njt version, mods for JAXB 2.0
 */

package com.amtrak.njt2;

import java.util.Calendar;
import java.util.Iterator;
import javax.xml.bind.JAXBElement;
import java.util.ArrayList;
import java.util.List;

import com.amtrak.messagebean.AbstractMessagePipe;
import com.amtrak.messageevent.DataMessageEvent;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.njt2msgs.*;

/**
 * @author John Hoffmann
 *
 * Translates device status messages between the NJT and internal formats.  Handles
 * two way translations.
 */
public class DeviceStatusTranslater extends AbstractMessagePipe {
    
    private String origin = "??";

    /**
     * Can I create a method to return a bridge?
     */
//    public List<JAXBElement<Status>> getBridge() {
//            return com.amtrak.njt2msgs.impl.DeviceStatusImpl.getSignalsA    ndSwitchesAndCircuits();
//    }

    /**
     * Standard constructor.
     */
    public DeviceStatusTranslater() {
        super();

    }

    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public MessageEvent processMessage(MessageEvent message) {
    	try {
    	    Object result = null;
    		Object contents = message.getContents();
    		if (contents instanceof com.amtrak.messages.DeviceStatus) {
    		    result = translate((com.amtrak.messages.DeviceStatus)contents);
    		} else if (contents instanceof com.amtrak.njt2msgs.DeviceStatus) {
    		    result = translate((com.amtrak.njt2msgs.DeviceStatus)contents);
    		} else {
    		    this.getLogger().error("Unexpected class type passed" + contents.getClass().getName());
    		}
    		
    		if (result != null) {
    		    MessageEvent newMessage = new DataMessageEvent(message);
    		    newMessage.setContents(result);
    		    fireMessageEvent(newMessage);
    		    return newMessage;
    		}
    	} 
    	catch (Exception e) {
    		getLogger().error("Unexpected exception thrown processing the message", e);
    	}
        return null;
    }

    /**
     * Convert from a NJT status to an internal device status message.
     * @param type - the NJT message
     * @return - the reformated message.
     */
    private Object translate(com.amtrak.njt2msgs.DeviceStatus type) {
        // TODO Auto-generated method stub
        return null;
    }

    /**
     * Convert from an Amtrak device status message to a NJT device status message
     * @param type - the amtrak message
     * @return - the NJT message.
     */
    private Object translate(com.amtrak.messages.DeviceStatus type) {

        // nothing to do if no status.
        if (type.getStatus().size()==0) {
            return null;
        }
        
        try {
            com.amtrak.njt2msgs.ObjectFactory factory = new  com.amtrak.njt2msgs.ObjectFactory();
//            com.amtrak.njt2msgs.DeviceStatus newStatus = factory.createDeviceStatus();
//            newStatus.setOrigin(getOrigin());
//            newStatus.setTime(Calendar.getInstance());
//            newStatus.setSeqNo(1);		// this will get re-assigned later.
           
            
            Iterator i = type.getStatus().iterator();
            while (i.hasNext()) {
                com.amtrak.messages.DeviceStatus.Status in = (com.amtrak.messages.DeviceStatus.Status) i.next();
//                com.amtrak.njtmsgs.Status out = factory.createStatus();
//                out.setId(in.getId());
//                out.setFlags(in.getFlags());
// FIXME! need to find out how to reference the List in DeviceStatusImpl.java
//                if (in.getType().equalsIgnoreCase("Bridge")) {
//                    newStatus.getBridge().add(out);
//                } else if (in.getType().equalsIgnoreCase("Circuit")) {
//                    newStatus.getCircuit().add(out);
//                } else if (in.getType().equalsIgnoreCase("ExitBlock")) {
//                    newStatus.getExitBlock().add(out);
//                } else if (in.getType().equalsIgnoreCase("Signal")) {
//                    newStatus.getSignal().add(out);
//                } else if (in.getType().equalsIgnoreCase("Switch")) {
//                    newStatus.getSwitch().add(out);
//                } else if (in.getType().equalsIgnoreCase("TrackBlock")) {
//                    newStatus.getTrackBlock().add(out);
//                } else if (in.getType().equalsIgnoreCase("InterlockingTrackBlock")) {
//                    newStatus.getInterlockingTrackBlock().add(out);
//                } else if (in.getType().equalsIgnoreCase("Traffic")) {
//                    newStatus.getTraffic().add(out);
//                } else {
//                    getLogger().error("Unknown type " + in.getType() + " sent from CCTIP");
//                }
            }
        
//        	return newStatus;
        	
    	} catch (Exception e) {
    	    getLogger().error("Unexpected exception caught while translating device statuses", e);
    	}
            
        
        return null;
    }

    /**
     * Gets the originator associated with this message
     * @return Returns the origin.
     */
    public String getOrigin() {
        return origin;
    }
    
    /**
     * Sets the originator associated with this message.
     * @param origin The origin to set.
     */
    public void setOrigin(String origin) {
        this.origin = origin;
    }
}
