/*
 * Created on Sep 14, 2004
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 *
 * 04/24/2017 BB SPR-U565 Changes for JAXB 2.0
 */
package com.amtrak.rdt;

import com.amtrak.messagebean.AbstractMessagePipe;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.messages.TrainInfo;

/**
 * @author John
 *
 * To change the template for this generated type comment go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
public class TrainInfoCircuitFilter extends AbstractMessagePipe {

    /**
     * 
     */
    public TrainInfoCircuitFilter() {
        super();
    }

    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public MessageEvent processMessage(MessageEvent message) {
        
        try {
	        Object content = message.getContents();
	        if (content instanceof TrainInfo) {
	            ((TrainInfo)content).setCircuit(null);
	        }
        } catch (Exception e) {
            getLogger().error("Unexpected exception thrown during processing", e);
        }
        return fireMessageEvent(message);
    }

}
