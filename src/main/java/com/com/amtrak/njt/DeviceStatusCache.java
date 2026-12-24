/*
 * Created on Sep 2, 2004
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 *
 * 04/24/2017 BB SPR-U565 Minor changes for JAXB 2.0
 */
package com.amtrak.njt;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import com.amtrak.messagebean.AbstractMessagePipe;
import com.amtrak.messageevent.DataMessageEvent;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.messages.DeviceStatus;
import com.amtrak.messages.DeviceStatus;
import com.amtrak.messages.ObjectFactory;
import com.amtrak.util.JAXBXMLSource;
;

/**
 * @author John
 *
 * To change the template for this generated type comment go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
public class DeviceStatusCache extends AbstractMessagePipe {
    
    private static DeviceStatusCache instance = new DeviceStatusCache();
    
    private Map oldStatusFlags = new HashMap(10000);
    

    private DeviceStatusCache() {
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
                Iterator i=ds.getStatus().iterator();
                while (i.hasNext()) {
                    DeviceStatus.Status status = (DeviceStatus.Status) i.next();

                    DeviceStatus.Status lastStatus = ((DeviceStatus.Status) oldStatusFlags.get(status.getId()));
                    if (lastStatus != null) {
                        if (lastStatus.getFlags().equals(status.getFlags())) {
                            i.remove();
                        } else {
                            oldStatusFlags.put(status.getId(), status);
                        }
                        
                    } else {
                        // first time this was encountered.
                        oldStatusFlags.put(status.getId(), status);
                    }

                }
                if (ds.getStatus().size()>0) {
                    fireMessageEvent(message);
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
            ds.getStatus().addAll(oldStatusFlags.values());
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
