/**
 *
 * 04/24/2017 BB  SPR-U565 Minor changes for JAXB 2.0
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.cctip;

//import java.beans.PropertyChangeEvent;
//import java.beans.PropertyChangeListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.config.NJTConfiguration;
import com.amtrak.config.UrlPort;

import com.amtrak.messages.DeviceStatus;
import com.amtrak.messages.TrainInfo;
//import com.amtrak.messagebean.AbstractSimpleTCPConnection;
import com.amtrak.messagebean.MessageListener;
import com.amtrak.messagebean.beans.ClassFilter;
import com.amtrak.messagebean.beans.Fork;
import com.amtrak.messagebean.beans.Log4JPrinter;
import com.amtrak.messagebean.beans.MessageQueue;
//import com.amtrak.messagebean.beans.SimpleTCPServerConnection;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.njt.DeviceStatusCache;
import com.amtrak.njt.DeviceStatusInterlockingFilter;
import com.amtrak.njt.DeviceStatusTranslater;
import com.amtrak.njt.NJTConnectionManager;
import com.amtrak.njt.TrainInfoIntlgFilter;
import com.amtrak.njt.TrainStatusCache;
import com.amtrak.njt.TrainInfoTranslater;



/**
 * Main router for the PSCC / CETC West interface:
 *   - receives and sends messages to CCTIP
 *   - receives and sends messages to ATSRouter (running on a different 
 *     box)
 *   - updates the RDT database
 *   - receives messages from the RDT.
 * 
 * @author:  John Hoffmann 
 */
public class NJTransit implements MessageListener {


	
	private boolean started = false;

	// interface to CCTIP 
	
	private Fork fork = null;
	
	
	// status messages:  multicaster -> filter -> interlockingFilter -> 
	//                                duplicateFilter (cache) -> translater -> header -> 
	//										outputQueue
	private ClassFilter deviceStatusFilter = null;
	private DeviceStatusInterlockingFilter deviceStatusInterlockingFilter = null;
	private DeviceStatusCache deviceStatusDuplicateFilter = null;
	private DeviceStatusTranslater deviceStatusTranslator = null; 
	
	// train messages:  multicaster -> class filter -> train filter -> translater -> 
	//								cache -> header -> outputQueue
	private ClassFilter trainInfoFilter = null;
	private TrainInfoIntlgFilter trainFilter = null;
	private TrainInfoTranslater trainInfoTranslator = null;
	private TrainStatusCache trainStatusCache = null;
	
	// outgoing messages - outputQueue -> printer -> njt
	private MessageQueue outputQueue = null;
	private Log4JPrinter njtPrinter = null;
	private NJTConnectionManager njtInterface = null;

	
	// configurations
	private UrlPort njtConnection = null;
	private NJTConfiguration njtConfiguration = null;

	/**
	 * 
	 */
	public NJTransit() {
		super();
	}
	/**
	 * Creates the beans
	 */
	private void createBeans() {

		Logger l = getLogger();
		l.debug("Creating and configuring beans");

		fork = new Fork();
		
		// Phase I - processing train info messages:  class filter, train filter, translater,
		//   cache, header
		trainInfoFilter = new ClassFilter(TrainInfo.class);
		
		trainFilter = new TrainInfoIntlgFilter();
		if (njtConfiguration.getInterlocking().size() > 0) {
		    trainFilter.setAllowedInterlockings(njtConfiguration.getInterlocking());
		}
		
		trainInfoTranslator = new TrainInfoTranslater();
		trainStatusCache = TrainStatusCache.getInstance();
		

		// Phase II - processing device status messages - class, interlocking filter,
		//   cache, translater, header
		deviceStatusFilter = new ClassFilter(DeviceStatus.class);
		deviceStatusDuplicateFilter = DeviceStatusCache.getInstance();
		deviceStatusInterlockingFilter = new DeviceStatusInterlockingFilter();
		if (njtConfiguration.getInterlocking().size()>0) {
		    deviceStatusInterlockingFilter.setAllowedInterlockings(njtConfiguration.getInterlocking());
		}
		deviceStatusTranslator = new DeviceStatusTranslater();
		
		// Phase III - NJT interface:  queue, printer, interface:
		outputQueue = new MessageQueue();
		outputQueue.setQueueName("NJTMessageQueue");
		outputQueue.setState(MessageQueue.PROCESS);
		
		njtPrinter = new Log4JPrinter();
		njtPrinter.setName(Log4JPrinter.class.getName() + ".NJTMessagePrinter");
		
		njtInterface = new NJTConnectionManager("Amtrak");
		njtInterface.setPort(njtConnection.getPort());
		


		l.debug("Completed creating beans");

	}

	
	/**
	 * Handle a shutdown of the process
	 */
	public void shutdown() {

	}

	
	/**
	 * Configures the thread for the NJT interface
	 * @param config - the configuration (allowed interlockings)
	 * @param connection - the connection information.
	 */
	public void configure(NJTConfiguration config, UrlPort connection) {
	    njtConfiguration = config;
	    njtConnection = connection;
	    
	    createBeans();
	    
	    wireConnections();
	    
	    
	}
	/**
	 * Wires the connections t
	 */
	private void wireConnections() {

		getLogger().debug("Wiring connections");

		// 1) trainInfo path:
		//   trainInfoFilter ->
		//     trainFilter -> 
		//       trainInfoTranslator ->
		//         njtInterface.
		//          
		fork.setMessageListener(trainInfoFilter);
		trainInfoFilter.setMessageListener(trainFilter);
		trainFilter.setMessageListener(trainInfoTranslator);
		trainInfoTranslator.setMessageListener(trainStatusCache);
		trainStatusCache.setMessageListener(outputQueue);

		
		// 2) deviceStatus path:
		//   deviceStatusFilter ->
		//     interlockingFilter -> 
		//       duplicateDeviceStatusFilter ->
		//          deviceStatusFormatter ->
		//             njtInterface.
		fork.setMessageListener2(deviceStatusFilter);
		deviceStatusFilter.setMessageListener(deviceStatusInterlockingFilter);
		deviceStatusInterlockingFilter.setMessageListener(deviceStatusDuplicateFilter);
		deviceStatusDuplicateFilter.setMessageListener(deviceStatusTranslator);
		deviceStatusTranslator.setMessageListener(outputQueue);

		
		
		// 4) Output path:  OutputQueue ->
		//      printer ->
		//         njt interface
		outputQueue.setMessageListener(njtPrinter);
		njtPrinter.setMessageListener(njtInterface);

		getLogger().debug("Wiring completed");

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
     * Handles a CCTIP link reset.
     */
    public synchronized void cctipLinkReset() {
        deviceStatusDuplicateFilter.reset();
        trainStatusCache.reset();
        
        // publish the interface
        if (!started) {
            njtInterface.publish();
            started = true;
        }
        
    }
    
    public synchronized void cctipLinkDown() {
        if (started) {
            started = false;
            njtInterface.terminate();
            
        }
    }
    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public MessageEvent processMessage(MessageEvent message) {
        // delegate to the head of the chain (fork)
        return fork.processMessage(message);
        
    }
    
    public void start() {
    	njtInterface.publish();
    }

}
