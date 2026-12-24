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
public class DeviceStatusInterlockingFilter extends AbstractDeviceStatusInterlockingFilter {
    
    /**
     * Constructor.
     */
    public DeviceStatusInterlockingFilter() {
        super();

    }
    public void setAllowedInterlockings(List l) {
        allowedInterlockings = new HashSet();
        Iterator i = l.iterator();
        while (i.hasNext()) {
            allowedInterlockings.add( ( (NJTConfiguration.Interlocking)i.next()).getName() );
        }
    }

}
