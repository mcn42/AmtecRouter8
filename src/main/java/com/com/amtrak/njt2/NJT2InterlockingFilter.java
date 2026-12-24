/*
 * Created on Sep 2, 2004
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 *
 * 04/24/2017 BB SPR-U565 Changes for JAXB 2.0
 *  08/22/2017 BB/RP SPR-U598 Modifications for unit testing receiving data from NJT
 */
package com.amtrak.njt2;

import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

import javax.xml.bind.JAXBElement;

import com.amtrak.messagebean.AbstractMessagePipe;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.njt2msgs.DeviceStatus;
import com.amtrak.njt2msgs.Status;
import com.amtrak.njt2msgs.DeviceStatus.Bridge;
import com.amtrak.njt2msgs.DeviceStatus.Circuit;
import com.amtrak.njt2msgs.DeviceStatus.ExitBlock;
import com.amtrak.njt2msgs.DeviceStatus.InterlockingTrackBlock;
import com.amtrak.njt2msgs.DeviceStatus.Signal;
import com.amtrak.njt2msgs.DeviceStatus.Switch;
import com.amtrak.njt2msgs.DeviceStatus.TrackBlock;
import com.amtrak.njt2msgs.DeviceStatus.Traffic;
import com.amtrak.njt2msgs.impl.DeviceStatusImpl;
import com.amtrak.util.JAXBXMLSource;

/**
 * @author Ron Ploeg
 *
 * Removes all interlockings not associated with the njt2 interface.
 * Handles njt2 device status and train status messages.
 * INTENDED FOR TEMPORARY USE ONLY - INCOMING MESSAGES DO NOT HAVE INTERLOCKING IDS
 * AND THIS IS A HOKEY WAY TO FILTER FOR AN INTERLOCKING - WON'T BE NEEDED WHEN
 * WHEN FILTERING IS IMPLEMENTED ON THE SENDING SIDE
 */
public class NJT2InterlockingFilter extends AbstractMessagePipe {
    
    protected String interlockingPrefix = null;

    /**
     * Constructor.
     */
    public NJT2InterlockingFilter() {
        super();

    }

    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public MessageEvent processMessage(MessageEvent message) {
    	StringBuffer devices = new StringBuffer();
    	StringBuffer removedDevices = new StringBuffer();
        JAXBXMLSource source = (JAXBXMLSource) message.getXmlSource();
        try {
            if (source.getXmlBean() instanceof DeviceStatus) {
                DeviceStatus ds = (DeviceStatus) source.getXmlBean();
                List<Object> l = ds.getSignalOrSwitchOrCircuit();
                ListIterator<Object> i = l.listIterator(l.size());
                
 //               Iterator i=ds.getSignalsAndSwitchesAndCircuits().iterator();
                int inCount = 0, outCount = 0, remCount = 0;
                while (i.hasNext()) {
                    while (i.hasNext()) {
                    	inCount++;
                    	Object je = i.next();
    					com.amtrak.njt2msgs.impl.StatusImpl status = new com.amtrak.njt2msgs.impl.StatusImpl();
    					
    					if(je instanceof Signal) {
    						Signal dev = (Signal) je;
    						status.setId(dev.getId());
    						status.setFlags(dev.getFlags());
    					}
    					else if (je instanceof Switch) {
    						Switch dev = (Switch) je;
    		                status.setId(dev.getId());
    		                status.setFlags(dev.getFlags());
    					}
    					else if (je instanceof Circuit) {
    						Circuit dev = (Circuit) je;
    		                status.setId(dev.getId());
    		                status.setFlags(dev.getFlags());
    					}
    					else if (je instanceof Traffic) {
    						Traffic dev = (Traffic) je;
    		                status.setId(dev.getId());
    		                status.setFlags(dev.getFlags());
    					}
    					else if (je instanceof TrackBlock) {
    						TrackBlock dev = (TrackBlock) je;
    		                status.setId(dev.getId());
    		                status.setFlags(dev.getFlags());
    					}
    					else if (je instanceof ExitBlock) {
    						ExitBlock dev = (ExitBlock) je;
    		                status.setId(dev.getId());
    		                status.setFlags(dev.getFlags());
    					}
    					else if (je instanceof InterlockingTrackBlock) {
    						InterlockingTrackBlock dev = (InterlockingTrackBlock) je;
    		                status.setId(dev.getId());
    		                status.setFlags(dev.getFlags());
    					}
    					else if (je instanceof Bridge) {
    						Bridge dev = (Bridge) je;
    		                status.setId(dev.getId());
    		                status.setFlags(dev.getFlags());
    					}


    					if (!status.getId().startsWith(interlockingPrefix)) {
    						if (remCount > 0) {
    							removedDevices.append(",");
    						}
    						removedDevices.append(status.getId());
    						remCount++;
     						i.remove();
    					} else {
    						if (outCount > 0) {
    							devices.append(",");
    						}
    						devices.append(status.getId());
    						outCount++;
    					}

                    }                   
                }
                
                getLogger().debug(interlockingPrefix + ",in=" + inCount + ",out=" + outCount + "-" + devices);
                getLogger().debug(interlockingPrefix + ",removed=" + remCount + "-" + removedDevices);
                if (!ds.getSignalOrSwitchOrCircuit().isEmpty()) {
                    fireMessageEvent(message);
                } 
            }
        } catch (Exception e) {
            getLogger().error("Unable to process message due to exception", e);
            
        }
        return message;
    }
    
    public void setInterlockingPrefix(String prefix) {
    	interlockingPrefix = prefix;
    }

}
