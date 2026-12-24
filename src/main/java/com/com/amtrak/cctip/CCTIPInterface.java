/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.cctip;

import java.beans.PropertyChangeListener;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.amtrak.messagebean.MessageListener;
import com.amtrak.messagebean.MessageSource;
import com.amtrak.messagebean.beans.Log4JPrinter;
import com.amtrak.messagebean.beans.MessageQueue;
import com.amtrak.messagebean.beans.SimpleTCPClientConnection;
import com.amtrak.messageevent.MessageEvent;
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
public class CCTIPInterface implements MessageSource, MessageListener {

	private CCTIPStreamFormatter cctipInputStreamFormatter = null;
	private SimpleTCPClientConnection gipClientConnection = null;
	private Log4JPrinter cctipRequestPrinter = null;				   
	private Log4JPrinter cctipReplyPrinter = null;
	private MessageQueue printerMessageQueue = null;		// all incoming messages start here.
	private CCTIPConnectionMonitor cctipConnectionMonitor = null;	// all outgoing messages leave here
	private MessageSource delegateSource = null;
	private MessageListener delegateListener = null;
	private String url = null;
	private int port = 0;

	/**
	 * ReadCCTipOutput constructor comment.
	 */
	public CCTIPInterface() {
		super();
	}
	/**
	 * Creates the beans
	 */
	private void createBeans(String url, int port) {

		// Note: The log below doesn't work.
		// The CCTIPReplyPrinter is not yet configured.
		//Logger l = getLogger();
		//l.debug("Creating and configuring beans");

		setUrl(url);
		setPort(port);
		
		// create the listener
		cctipInputStreamFormatter = new CCTIPStreamFormatter();
		cctipInputStreamFormatter.setIncludeLength(true);

		// create the printer beans
		cctipRequestPrinter = new Log4JPrinter();
		cctipRequestPrinter.setName(Log4JPrinter.class.getName() + 
                                    ".CCTipRequestPrinter");
		cctipReplyPrinter = new Log4JPrinter();
		cctipReplyPrinter.setName( Log4JPrinter.class.getName() + 
							".CCTipReplyPrinter");

		// RP replaced
//		printerMessageQueue = new MessageQueue();
//		printerMessageQueue.setQueueName("ToCCTIPPrinterQueue");
//		printerMessageQueue.setState(MessageQueue.PROCESS);
		
		// RP
		getInboundMessageQueue().setQueueName("ToCCTIPPrinterQueue");
		getInboundMessageQueue().setState(MessageQueue.PROCESS);

		// if the file to read from is null, we're getting the info from TCP/IP.
		gipClientConnection = new SimpleTCPClientConnection();
		gipClientConnection.setName("GIPInterface");
		gipClientConnection.setQueueWhileDown(false);
		gipClientConnection.setIOStreamFormatter(cctipInputStreamFormatter);
		gipClientConnection.setPort(port);
		gipClientConnection.setUrl(url);
		
		cctipConnectionMonitor = new CCTIPConnectionMonitor();
		gipClientConnection.addPropertyChangeListener(cctipConnectionMonitor);

		// get the logger now that CCTipReplyPrinter has
		// been configured
		Logger l = getLogger();
		l.debug("Completed creating beans");

	}
	
	/**
	 * Configures the composite bean
	 * @param url - the GIP url
	 * @param port - the GIP port
	 */
	public void configure(String url, int port) {
	    createBeans(url,port);
	    wireConnections();
	}
	/**
	 * Handle a shutdown of the process
	 */
	public void shutdown() {

	}
	/**
	 * Start the interface
	 */
	public void startInterface() {

		getLogger().debug("Starting message processing");
		gipClientConnection.connect();
	}
	/**
	 * Wires the connections together for online testing with Arrow & LMS.
	 */
	private void wireConnections() {

		getLogger().debug("Wiring connections");

		// Messages from CCTIP:
		// source (gipClientInterface) ->
		//  cctipRequestPrinter ->
		//   cctipConnectionMonitor
		gipClientConnection.setMessageListener(cctipRequestPrinter);
		cctipRequestPrinter.setMessageListener(cctipConnectionMonitor);
		delegateSource = cctipConnectionMonitor;

			
	
		//  Common connection point back to CCTIP: printer message queue
//		printerMessageQueue.setMessageListener(cctipReplyPrinter);
		getInboundMessageQueue().setMessageListener(cctipReplyPrinter);
		cctipReplyPrinter.setMessageListener(gipClientConnection);
		delegateListener = cctipReplyPrinter;

		getLogger().debug("Wiring completed");

	}
	/**
	 * Insert the method's description here.
	 * Creation date: (3/31/2003 4:01:31 PM)
	 * @return org.apache.log4j.Logger
	 */
	private Logger getLogger() {
		return LogManager.getLogger(cctipReplyPrinter);
	}
	/**
	 * Processes a reset message from CCTIP by:
	 * CCTIp will resend all trains, re-synching the database.
	 * 
	 * @see com.amtrak.cctip.CCTIPResetMessage.ResetListener#processReset()
	 */
	public void linkReset() {

		
	}
	
    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageSource#getMessageListener()
     */
    public MessageListener getMessageListener() {
        return delegateSource.getMessageListener();
    }
    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageSource#setMessageListener(com.amtrak.messagebean.MessageListener)
     */
    public void setMessageListener(MessageListener listener) {
        delegateSource.setMessageListener(listener);
        
    }
    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public MessageEvent processMessage(MessageEvent message) {
        
        return delegateListener.processMessage(message);
    }

    /**
     * Adds a property change listener for changes in state to the CCTIP link.
     * @param listener
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        cctipConnectionMonitor.addPropertyChangeListener(listener);
    }
    /**
     * Adds a property change listener for changes in state to the CCTIP link.
     * @param propertyName - the property name (Use CCTIPConnectionMonitor.XXXXX_PROPERTY static strings.
     * @param listener
     */
    public void addPropertyChangeListener(String propertyName,
            PropertyChangeListener listener) {
        cctipConnectionMonitor
                .addPropertyChangeListener(propertyName, listener);
    }
    /**
     * Removes a property change listener.
     * @param listener
     */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        cctipConnectionMonitor.removePropertyChangeListener(listener);
    }
    /**
     * Removes a property change listener for a specific property.
     * @param propertyName
     * @param listener
     */
    public void removePropertyChangeListener(String propertyName,
            PropertyChangeListener listener) {
        cctipConnectionMonitor.removePropertyChangeListener(propertyName,
                listener);
    }
    
    //RP 
    public MessageQueue getInboundMessageQueue(){
    	if (printerMessageQueue == null){
    		printerMessageQueue = new MessageQueue();
    	}
		return printerMessageQueue;
    	
    }
	public String getUrl() {
		return url;
	}
	public void setUrl(String url) {
		this.url = url;
	}
	public int getPort() {
		return port;
	}
	public void setPort(int port) {
		this.port = port;
	}
    
}
