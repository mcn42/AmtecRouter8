/*
 * Created on Aug 29, 2003
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 *
 * 04/24/2017 BB  SPR-U565 Minor changes for JAXB 2.0
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.cctip;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.messages.StateMessage;
import com.amtrak.messagebean.MessageListener;
import com.amtrak.messageevent.MessageEvent;

/**
 * @author jhoffmann
 *
 * Processes a reset message from CCTIP by making all active trains exited and removing
 * all report information.  CCTIP will follow the reset message providing information
 * on all active trains, bringing the databases back into synch.
 */
public class CCTIPResetMessage extends Object implements MessageListener {
	
	/**
	 * Listener that is notified when a reset occurs.
	 * @author jhoffmann
	 */
	public interface ResetListener {
		/**
		 * called when a reset occurs.
		 */
		public void processReset();
	};
	
	ResetListener resetListener = null;

	/**
	 * 
	 */
	public CCTIPResetMessage() {
		super();
	}

	/**
	 * Processes a reset message from CCTIP by calling the ResetListener specified.
	 * 
	 * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
	 */
	public MessageEvent processMessage(MessageEvent message) {
		// make sure it is a reset message from CCTIP.
		StateMessage stateMessage = null;
		try {
			stateMessage = (StateMessage) message.getXmlSource().getXmlBean();

			if (stateMessage.getName().equalsIgnoreCase("CCTIP") &&
			    stateMessage.getStatus().equalsIgnoreCase("Reset") ) {
			    	
			    if (getResetListener()!=null) {
			    	getResetListener().processReset();
			    }
			    	

			} else {
				LogManager.getLogger(this.getClass().getName()).info("Reset message received from " +
									stateMessage.getName() + ": " + 
									stateMessage.getStatus());
			}
		} catch (Exception e) {
			// not a stateMessage (null or cast) exception
			LogManager.getLogger(this.getClass().getName()).error("Invalid data in message " +
							e.getMessage(), e);
		}

		return message;
	}

	/**
	 * @return
	 */
	public ResetListener getResetListener() {
		return resetListener;
	}

	/**
	 * @param listener
	 */
	public void setResetListener(ResetListener listener) {
		resetListener = listener;
	}

}
