/**
 * 
 * 04/24/2017 BB  SPR-U565 Minor changes for JAXB 2.0
 * 06/21/2017 BB  SPR-U565 Changes to support new Arrow EBS router
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.cctip;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.amtrak.messages.OSUpdate;
import com.amtrak.messages.TrainInfoRequest;
import com.amtrak.messagebean.MessageListener;
import com.amtrak.messagebean.MessageSource;
import com.amtrak.messagebean.beans.ClassFilter;
import com.amtrak.messagebean.beans.Fork;
import com.amtrak.messagebean.beans.SimpleTCPClientConnection;
import com.amtrak.messageevent.MessageEvent;
/**
 * Relays (with a little processing) messages between CCTIP and the Amtrak Technology 
 * Services windows based gateway.
 * 
 * @author:  John Hoffmann 
 */
public class ATSRelay implements MessageListener, MessageSource {

    private OSUpdateDuplicateRequest osUpdateDuplicateRequest;

    private ClassFilter osUpdateFilter = null;
    private ClassFilter trainInfoRqFilter = null;
    private SimpleTCPClientConnection atsRouterInterface = null;
    private CCTIPStreamFormatter atsStreamFormatter = null;
    private Fork fork = null;
    /**
     * ReadCCTipOutput constructor comment.
     */
    public ATSRelay() {
        super();
    }
    /**
     * Handle a shutdown of the process
     */
    public void doShutdown() {

    }
    /**
     * Start the interface
     */
    public void start() {

        getLogger().debug("Starting message processing");
        atsRouterInterface.connect();
    }
    
    /**
     * Insert the method's description here.
     * Creation date: (3/31/2003 4:01:31 PM)
     * @return org.apache.log4j.Logger
     */
    private Logger getLogger() {
        return LogManager.getLogger(this.getClass().getName());
    }
    

    /**
     * Processes a reset message from CCTIP.
     * 
     * @see com.amtrak.cctip.CCTIPResetMessage.ResetListener#processReset()
     */
    public void cctipLinkReset() {
        
    }

    public void configure(String url, 
            int port, 
            boolean arrowOsEnabled, 
            boolean arrowConsistEnabled, 
            boolean lmsEnabled) {
        
        Logger l = getLogger();
        l.debug("Creating and configuring beans");

        // create the interface and fork beans
        atsStreamFormatter = new CCTIPStreamFormatter();
        atsStreamFormatter.setIncludeLength(false);

        atsRouterInterface = new SimpleTCPClientConnection();
        atsRouterInterface.setName("ESBRouter Interface");
        atsRouterInterface.setQueueWhileDown(false);
        atsRouterInterface.setIOStreamFormatter(atsStreamFormatter);
        atsRouterInterface.setPort(port);
        atsRouterInterface.setUrl(url);
        
        
        fork = new Fork();


        // OS update messages:
        //   fork (1) -->
        //     filter ->
        //       duplicate request ->
        //          interface
        if (arrowOsEnabled) {
            osUpdateFilter = new ClassFilter(OSUpdate.class);
            osUpdateDuplicateRequest = new OSUpdateDuplicateRequest();

            fork.setMessageListener(osUpdateFilter);
            osUpdateFilter.setMessageListener(osUpdateDuplicateRequest);
            osUpdateDuplicateRequest.setMessageListener(atsRouterInterface);
        } else {
            fork.setMessageListener(null);
        }
        
        // Train info messages (LMS & Arrow:
        //  fork (2) ->
        //     -> filter
        //        -> interface
        if (lmsEnabled || arrowConsistEnabled) {
            trainInfoRqFilter = new ClassFilter(TrainInfoRequest.class);
            fork.setMessageListener2(trainInfoRqFilter);
            trainInfoRqFilter.setMessageListener(atsRouterInterface);
        } else {
            fork.setMessageListener2(null);
        }

    
        l.debug("Completed creating beans");
    }
    
    
    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public MessageEvent processMessage(MessageEvent message) {
        // delegate to the fork
        return fork.processMessage(message);
    }
    
    
    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageSource#getMessageListener()
     */
    public MessageListener getMessageListener() {
        // delegate to the interface
        return atsRouterInterface.getMessageListener();

    }
    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageSource#setMessageListener(com.amtrak.messagebean.MessageListener)
     */
    public void setMessageListener(MessageListener listener) {
        // delegate to the interface
        atsRouterInterface.setMessageListener(listener);
      
        
    }
}
