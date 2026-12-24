/*
 * Created on Aug 29, 2003
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 *
 *  04/24/2017 BB  SPR-U565 Minor changes for JAXB 2.0
 *  01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.cctip;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.messages.StateMessage;
import com.amtrak.messagebean.MessageListener;
import com.amtrak.messagebean.beans.MessageQueue;
import com.amtrak.messagebean.beans.SimpleTCPClientConnection;
import com.amtrak.messageevent.MessageEvent;

/**
 * @author jhoffmann
 *
 * Handles a link down status message from CCTIP by suspending the queue (passed as
 * a property, causing it to consume messages.  Link up messages cause the queue to
 * to be resumed.
 * 
 * In addition to processing messages, also monitors the connection state and suspends
 * or activates processing accordingly.
 */
public class CCTIPLinkStateChange implements MessageListener, PropertyChangeListener {
	
	MessageQueue messageQueue = null;
	SimpleTCPClientConnection connection = null;

	/**
	 * Constructor
	 */
	public CCTIPLinkStateChange() {
		super();
	}

	/* (non-Javadoc)
	 * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
	 */
	public MessageEvent processMessage(MessageEvent message) {
		try {
			StateMessage stateMessage = (StateMessage) message.getXmlSource().getXmlBean();
			if (stateMessage.getType().equalsIgnoreCase("Link")) {
				if (stateMessage.getStatus().equalsIgnoreCase("LinkUp")) {
					doConnectionUp();
				} else {
					doConnectionDown();
				}
			}
		}
		catch (Exception e) {
			// not a stateMessage (null or cast) exception
			LogManager.getLogger(this.getClass().getName()).error("Invalid data in message " +
							e.getMessage(), e);		}
		return message;
	}

	/*(
	 * Handles changes to the connected property of the connection.
	 * @see java.beans.PropertyChangeListener#propertyChange(java.beans.PropertyChangeEvent)
	 */
	public void propertyChange(PropertyChangeEvent evt) {
		if ( (evt.getSource()==getConnection()) &&
		     (evt.getPropertyName().equalsIgnoreCase("connected")) ) {
		    Boolean value = (Boolean) evt.getNewValue();
		    if (value.booleanValue()) {
		    	doConnectionUp();
		    } else {
		    	doConnectionDown();
		    }
		} 
	}

	/**
	 * @return
	 */
	public SimpleTCPClientConnection getConnection() {
		return connection;
	}

	/**
	 * @return
	 */
	public MessageQueue getMessageQueue() {
		return messageQueue;
	}

	/**
	 * @param connection
	 */
	public void setConnection(SimpleTCPClientConnection connection) {
		if (connection != null) {
			connection.removePropertyChangeListener(this);
		}
		this.connection = connection;
		connection.addPropertyChangeListener(this);
	}

	/**
	 * @param queue
	 */
	public void setMessageQueue(MessageQueue queue) {
		messageQueue = queue;
	}
	
	/**
	 * Handles the connection going down.
	 */
	private void doConnectionDown() {
		LogManager.getLogger(this.getClass().getName()).info("Connection to " +
						getConnection().getName() + " is down");
		if (getMessageQueue() != null) {
			getMessageQueue().setState(MessageQueue.CONSUME);
		}
	}
	
	/**
	 * Handles the connection going up
	 */
	private void doConnectionUp() {
		LogManager.getLogger(this.getClass().getName()).info("Connection to " +
						getConnection().getName() + " is up");
		if (getMessageQueue() != null) {
			getMessageQueue().setState(MessageQueue.PROCESS);
		}
	}
	 
}
