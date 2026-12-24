/*
 * Created on Sep 2, 2004
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 *
 * 04/24/2017 BB SPR-U565 Minor changes for JAXB 2.0
 */
package com.amtrak.njt;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import com.amtrak.config.NJTConfiguration;
import com.amtrak.messagebean.AbstractMessagePipe;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.messages.DeviceStatus;
import com.amtrak.util.JAXBXMLSource;

/**
 * @author John Hoffmann
 *
 * Removes all interlockings not associated with the njt interface.
 */
public abstract class AbstractDeviceStatusInterlockingFilter extends AbstractMessagePipe {
    
    protected Set allowedInterlockings = null;

    /**
     * Constructor.
     */
    public AbstractDeviceStatusInterlockingFilter() {
        super();

    }

    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public MessageEvent processMessage(MessageEvent message) {
        JAXBXMLSource source = (JAXBXMLSource) message.getXmlSource();
        try {
            if (source.getXmlBean() instanceof DeviceStatus) {
                DeviceStatus ds = (DeviceStatus) source.getXmlBean();
                Iterator i=ds.getStatus().iterator();
                while (i.hasNext()) {
                    DeviceStatus.Status status = (DeviceStatus.Status) i.next();
                    if (allowedInterlockings != null) {
                        if (!allowedInterlockings.contains(status.getIntlg())) {
                            i.remove();
                        } else {
                            InterlockingMap.getInstance().addDevice(status.getId(), status.getIntlg());
                        }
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
    
    public abstract void setAllowedInterlockings(List l);

}
