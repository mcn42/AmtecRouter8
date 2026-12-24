/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.cctip;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.messagebean.MessageListener;
import com.amtrak.messagebean.MessageSource;
import com.amtrak.messagebean.beans.Fork;
import com.amtrak.messagebean.beans.Log4JPrinter;
import com.amtrak.messagebean.beans.MessageQueue;
import com.amtrak.messagebean.beans.TCPServerManager;
import com.amtrak.rdt.TrainReportRequestProcessor;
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
public class RDTTrainReports implements MessageSource {

	private TCPServerManager rdtServer = null;
	private MessageQueue rdtMessageQueue = null;
	private CCTIPStreamFormatter rdtStreamFormatter = null;
	private Log4JPrinter rdtRequestPrinter = null;
	private Fork rdtFork = null;
	private TrainReportRequestProcessor reportRequestProcessor = null;
	private int rdtPort = 0;
	
	/**
	 * ReadCCTipOutput constructor comment.
	 */
	public RDTTrainReports()  {
		super();
	}
	/**
	 * Creates the beans
	 */
	private void createBeans() {

		Logger l = getLogger();
		l.debug("Creating and configuring beans");

		// RDT publish (receives messages from the RDT)
		rdtStreamFormatter = new CCTIPStreamFormatter();
		rdtStreamFormatter.setIncludeLength(false);

		rdtServer = new TCPServerManager();
		rdtServer.setPort(rdtPort);
		rdtServer.setName("RDT");
		rdtServer.setIOStreamFormatterFactory(rdtStreamFormatter);
		
		rdtRequestPrinter = new Log4JPrinter();
		rdtRequestPrinter.setName( Log4JPrinter.class.getName() +
		                    ".RDTRequestPrinter");

		reportRequestProcessor = new TrainReportRequestProcessor();

		rdtMessageQueue = new MessageQueue();
		rdtMessageQueue.setQueueName("RDTQueue");
		rdtMessageQueue.setState(MessageQueue.PROCESS);
		
		rdtFork = new Fork();

		l.debug("Completed creating beans");

	}
	/**
	 * Handle a shutdown of the process
	 */
	public void shutdown() {

	}
	/**
	 * Start the interface
	 */
	public void start() {

		getLogger().debug("Starting message processing");
		rdtServer.publish();
	}
	/**
	 * Wires the connections together for online testing with Arrow & LMS.
	 */
	private void wireConnections() {

		getLogger().debug("Wiring connections");


		// RDTServer
		//  server ->
		//    fork 
		//      --> message queue -> printer -> processor
		//      --. printer queue.
		rdtServer.setMessageListener(rdtFork);
		rdtFork.setMessageListener2(rdtMessageQueue);
		rdtMessageQueue.setMessageListener(rdtRequestPrinter);
		rdtRequestPrinter.setMessageListener(reportRequestProcessor);


		getLogger().debug("Wiring completed");

	}
	/**
	 * Gets the logger
	 * @return org.apache.log4j.Logger
	 */
	private Logger getLogger() {
		return LogManager.getLogger(this.getClass().getName());
	}
	/**
	 * Processes a reset message from CCTIP by:
	 */
	public void cctipLinkReset() {
		
	}
	
    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageSource#getMessageListener()
     */
    public MessageListener getMessageListener() {
       return rdtFork.getMessageListener();
    }
    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageSource#setMessageListener(com.amtrak.messagebean.MessageListener)
     */
    public void setMessageListener(MessageListener listener) {
       // delegate to the fork
        rdtFork.setMessageListener(listener);
        
    }
    
    public void configure(int port) {
        rdtPort = port;
        createBeans();
        wireConnections();
    }

}
