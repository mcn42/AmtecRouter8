/*
 * Created on Sep 2, 2004
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 *
 *  04/24/2017 BB SPR-U565 Changes for JAXB 2.0
 *  08/22/2017 BB/RP SPR-U598 Modifications for unit testing receiving data from NJT
 *  09/15/2017 BB SPR-U598 Reset ListIterator start, fix StatusImpl qualifier to 
 *                use njt2msgs
 */
package com.amtrak.njt2;

import java.util.HashMap;
import java.util.ListIterator;
import java.util.List;
import java.util.Map;

import javax.xml.bind.JAXBElement;

import com.amtrak.messagebean.AbstractMessagePipe;
import com.amtrak.messageevent.DataMessageEvent;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.njt2msgs.DeviceStatus;
import com.amtrak.njt2msgs.ObjectFactory;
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
 * @author John
 *
 * To change the template for this generated type comment go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
public class DeviceStatusCache extends AbstractMessagePipe {
    
    private static DeviceStatusCache instance = new DeviceStatusCache();
    
    private Map oldStatusFlags = new HashMap(10000);
    private boolean doNotFilter = true;  // toggle GRAW filter until message size problem is fixed
    

    public DeviceStatusCache() {
        super();
    }

    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public synchronized MessageEvent processMessage(MessageEvent message) {
        JAXBXMLSource source = (JAXBXMLSource) message.getXmlSource();

        try {
            if (source.getXmlBean() instanceof DeviceStatus) {
                DeviceStatus ds = (DeviceStatus) source.getXmlBean();
                List<Object> l = ds.getSignalOrSwitchOrCircuit();
                ListIterator<Object> i = l.listIterator(l.size());
                
                // This loop should not be necessary, but it is. The ListIterator
                // constructor is leaving the hasNext() method pointing to the last 
                // element of the list. BB 9/15/2017 - SPR-U598
                while (i.hasPrevious()) {
                	i.previous();
                }

                while (i.hasNext()) {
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

					com.amtrak.njt2msgs.impl.StatusImpl lastStatus = ((com.amtrak.njt2msgs.impl.StatusImpl) oldStatusFlags.get(status.getId()));
					if (lastStatus != null) {
						if (lastStatus.getFlags().equals(status.getFlags())) {
							i.remove();
							getLogger().info ("Filtering duplicate device status " + status.getId() + " " + status.getFlags());
						} else {
							oldStatusFlags.put(status.getId(), status);
						}
	                  
					} else {
						// first time this was encountered.
						oldStatusFlags.put(status.getId(), status);
					}

					// TODO temporary filter until NJT implements one interlocking per port
//					if (doNotFilter || status.getId().startsWith("GRI")) {
//						com.amtrak.njtmsgs.impl.StatusImpl lastStatus = ((com.amtrak.njtmsgs.impl.StatusImpl) oldStatusFlags.get(status.getId()));
//						if (lastStatus != null) {
//							if (lastStatus.getFlags().equals(status.getFlags())) {
//								i.remove();
//								getLogger().info ("Filtering duplicate device status " + status.getId() + " " + status.getFlags());
//							} else {
//								oldStatusFlags.put(status.getId(), status);
//							}
//		                  
//						} else {
//							// first time this was encountered.
//							oldStatusFlags.put(status.getId(), status);
//						}
//					} else {
//						i.remove();
//					}
//                  DeviceStatusType.StatusType status = (DeviceStatusType.StatusType) i.next();
//
//                  DeviceStatusType.StatusType lastStatus = ((DeviceStatusType.StatusType) oldStatusFlags.get(status.getId()));
//                    if (lastStatus != null) {
//                        if (lastStatus.getFlags().equals(status.getFlags())) {
//                            i.remove();
//                        } else {
//                            oldStatusFlags.put(status.getId(), status);
//                        }
//                        
//                    } else {
//                        // first time this was encountered.
//                        oldStatusFlags.put(status.getId(), status);
//                    }

                }
                if (!ds.getSignalOrSwitchOrCircuit().isEmpty()) {
                    fireMessageEvent(message);
                } else {
                	getLogger().info("Device Status duplicate filter - nothing to send");
                }
             
            }
        } catch (Exception e) {
            getLogger().error("Unable to process message due to exception", e);
            
        }
        return message;
    }
    
    public synchronized  MessageEvent getLastStatus() {
        
        try {
            ObjectFactory factory = new ObjectFactory();
            DeviceStatus ds = factory.createDeviceStatus();
            // TODO check this out
//            ds.getStatus().addAll(oldStatusFlags.values());
            MessageEvent me = new DataMessageEvent(this, "Router", ds);
            return me;
        } catch (Exception e) {
            getLogger().error("Unexpected exception thrown sending cached values");
        }
        return null;
         
    }
    
    public synchronized void reset() {
        oldStatusFlags.clear();
    }
    
    public static DeviceStatusCache getInstance() {
        return instance;
    }

}
