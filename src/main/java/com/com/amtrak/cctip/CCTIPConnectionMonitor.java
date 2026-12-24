/*
 * Created on Sep 28, 2004
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 *
 * 04/24/2017 BB  SPR-U565 Minor changes for JAXB 2.0
 * 09/05/2017 BB/RP SPR-U598 Modifications for unit testing receiving data from NJT
 * 1/11/2022 BB  UN-2495 update to log4j
 */
package com.amtrak.cctip;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.messagebean.AbstractMessagePipe;
import com.amtrak.messagebean.AbstractSimpleTCPConnection;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.messages.StateMessage;

/**
 * @author John Hoffmann
 *
 * Monitors the connection through gip to cctip.  Changes are propagated via
 * the property change mechanism.
 */
public class CCTIPConnectionMonitor extends AbstractMessagePipe implements
        PropertyChangeListener {
    
    public static final String CONNECTED_PROPERTY = "Connected";
    public static final String LINK_UP_PROPERTY = "LinkUp";
    public static final String LINK_DOWN_PROPERTY = "LinkDown";
    public static final String LINK_RESET_PROPERTY = "LinkReset";

    private enum state {
		UNINITIALIZED, 
		LINKUP,
		LINKDOWN
	}

    private static state currentState = state.UNINITIALIZED; 
    
    private PropertyChangeSupport pcs = new PropertyChangeSupport(this);

    /**
     * 
     */
    public CCTIPConnectionMonitor() {
        super();
    }

    /* (non-Javadoc)
     * @see java.beans.PropertyChangeListener#propertyChange(java.beans.PropertyChangeEvent)
     */
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getPropertyName().equals(AbstractSimpleTCPConnection.CONNECTED_PROPERTY)) {
            pcs.firePropertyChange(CONNECTED_PROPERTY, evt.getOldValue(), evt.getNewValue());
        }

    }

    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public MessageEvent processMessage(MessageEvent message) {
		try {
			Object o = message.getXmlSource().getXmlBean();
			if (o instanceof StateMessage) {
				StateMessage stateMessage = (StateMessage) o;
				if (stateMessage.getType().equalsIgnoreCase("Link")) {
					if (stateMessage.getStatus().equalsIgnoreCase("LinkUp")) {
					    pcs.firePropertyChange(LINK_UP_PROPERTY, false, true);
					    currentState = state.LINKUP;
					    LogManager.getLogger(this.getClass().getName()).info("Link to CCTIP is up");
					} else {
						if (currentState != state.LINKDOWN) {
							pcs.firePropertyChange(LINK_DOWN_PROPERTY, false, true);
						    LogManager.getLogger(this.getClass().getName()).info("Link to CCTIP is down");
						    currentState = state.LINKDOWN;
						}
					}
				} else if (stateMessage.getName().equalsIgnoreCase("CCTIP") &&
					    stateMessage.getStatus().equalsIgnoreCase("Reset") ) {
				    pcs.firePropertyChange(LINK_RESET_PROPERTY, false, true);
				    LogManager.getLogger(this.getClass().getName()).info("Link to CCTIP is reset");
				}
			}
		}
		catch (Exception e) {
			// not a stateMessage (null or cast) exception
			LogManager.getLogger(this.getClass().getName()).error("Invalid data in message " +
							e.getMessage(), e);		
		}
		return fireMessageEvent(message);

    }

    /**
     * Adds a property change listener
     * @param listener - the listener
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }
    
    /**
     * Adds a property change listener for a specific property
     * @param propertyName
     * @param listener
     */
    public void addPropertyChangeListener(String propertyName,
            PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(propertyName, listener);
    }
    /**
     * Removes a property change listener.
     * @param listener
     */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }
    /**
     * Removes a property change listener on a specific property.
     * @param propertyName
     * @param listener
     */
    public void removePropertyChangeListener(String propertyName,
            PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(propertyName, listener);
    }
}
