 /* 
  * 08/22/2017 BB/RP SPR-U598 Modifications for unit testing receiving data from NJT
  * 12/20/2017 BB/RP SPR-U592 Mods to support the Idle Timer for reconnect to NJT
  * 02/21/2018 BB    SPR-U671 Add a second optional timer to better handle issues with NJT.
  * 01/11/2022 BB  UN-2495 update to log4j2
 */

 package com.amtrak.njt2.beans;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.net.UnknownHostException;
import java.util.Calendar;
import java.util.Iterator;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.cctip.Audit;
import com.amtrak.cctip.CCTIPConnectionMonitor;
import com.amtrak.messagebean.MessageListener;
import com.amtrak.messagebean.beans.ClassFilter;
import com.amtrak.messagebean.beans.Fork;
import com.amtrak.messagebean.beans.Log4JPrinter;
import com.amtrak.messagebean.beans.SimpleTCPServerConnection;
import com.amtrak.messageevent.DataMessageEvent;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.njt2.DeviceStatusCache;
import com.amtrak.njt2.NJT2OutStreamFormatter;
import com.amtrak.njt2.NJT2InStreamFormatter;
import com.amtrak.config.NJT2COMMConfig;
import com.amtrak.config.NJT2COMMConfig.Interlocking;
import com.amtrak.config.NJT2Config;
import com.amtrak.config.impl.NJT2COMMConfigImpl.InterlockingImpl;
import com.amtrak.njt2msgs.DeviceStatus;
import com.amtrak.njt2msgs.TrainStatus;
import com.amtrak.njt2msgs.InitConnection.Intlg;
import com.amtrak.util.ConnectionMonitor;
import com.amtrak.util.TimeoutHandler;
import com.amtrak.util.Timer;

/**
 * 
 * Bean to establish and maintain connections between NJT and COMM
 * Receive Train Status and Device Status messages from NJT.
 * Train Status messages are cached available to any listeners. 
 * Device Status messages are passed to COMM.
 * 
 * There can be multiple of these beans for each NJT2 Router.
 * 
 * @author:  Ron Ploeg
 */

public class NJT2COMM {

    public class COMMLinkListener implements PropertyChangeListener {

		public COMMLinkListener() {
		    super();
		}

/* (non-Javadoc)
 * @see java.beans.PropertyChangeListener#propertyChange(java.beans.PropertyChangeEvent)
 */
		public void propertyChange(PropertyChangeEvent evt) {
		    
		    if ((evt.getPropertyName()==CCTIPConnectionMonitor.CONNECTED_PROPERTY)) {
		         Boolean value = (Boolean) evt.getNewValue();
	    	     String s = new String("NJT2 Router " + myHostName + " " + getCOMMInterface().getName() + " Published port " + getCOMMInterface().getPort() + " Connected = " + evt.getNewValue());
	    	     getLogger().info(s);
		         if (value.booleanValue()) {
			         commConnected = true;
			         Audit.audit(Audit.AUD_GATE_RTR_COMM_CONNECT, Audit.AUD_GATE_RTR_COMM_CONNECT, s);
		    	     connectToNJT();
			     } 
                 else {
			         commConnected = false;
			         Audit.audit(Audit.AUD_GATE_RTR_COMM_DISCONNECT,Audit.AUD_GATE_RTR_COMM_DISCONNECT,s);
		      	     // disconnect from NJT
			         getLogger().info("Calling terminate from propertyChange");
		    	     getNJT2Interface().terminate();
		    	     // allow COMM to reconnect
		    	     resetCOMMLink();
			     }
		    }
		}
     }

    public class NJTLinkListener implements PropertyChangeListener {

		public NJTLinkListener() {
		    super();
		}

/* (non-Javadoc)
 * @see java.beans.PropertyChangeListener#propertyChange(java.beans.PropertyChangeEvent)
 */
		public void propertyChange(PropertyChangeEvent evt) {
		    
		    if ((evt.getPropertyName()==CCTIPConnectionMonitor.CONNECTED_PROPERTY)) {
		    	Boolean value = (Boolean) evt.getNewValue();
	    	    String s = new String("NJT2 Router " + myHostName + " " + getNJT2Interface().getName() + " " 
		    	                      + getNJT2Interface().getUrl() + "::" + getNJT2Interface().getPort() + 
	    	    		              " Connected = " + evt.getNewValue() + " commConnected = " + commConnected);
	    	    getLogger().info(s);
		        if (value.booleanValue()) {
	    		    Audit.audit(Audit.AUD_GATE_RTR_NJT_CONNECT, Audit.AUD_GATE_RTR_NJT_CONNECT, s);
			        deviceStatusDuplicateFilter.reset();
			        if (commConnected) {
			            sendInitializationMessage();
			        } 
                    else {
			             // this should never happen, but if it does log a message and reset the njt connection
			             // getLogger().info ("COMM not connected, initialization message not sent");
	    	             String r = new String("NJT2 Router " + myHostName + " " + getNJT2Interface().getName() + " " + getNJT2Interface().getUrl() + "::" + getNJT2Interface().getPort() + " COMM notConnected ,init message not sent = " + evt.getNewValue());
	    		         Audit.audit(Audit.AUD_GATE_RTR_COMM_DISCONNECT, Audit.AUD_GATE_RTR_COMM_DISCONNECT, r);
			             commLinkReset();
			        }
		    	}
		    	else {
	    		    Audit.audit(Audit.AUD_GATE_RTR_NJT_DISCONNECT,Audit.AUD_GATE_RTR_NJT_DISCONNECT, s);
		    	    // terminate the COMM connection when NJT connection goes down
			        commLinkReset();
		    	}
		    } 
            else if ((evt.getPropertyName()==CCTIPConnectionMonitor.LINK_DOWN_PROPERTY)) {
	    	      String t = new String("NJT2 Router " + myHostName + " " + getNJT2Interface().getName() + " " + getNJT2Interface().getUrl() + "::" + getNJT2Interface().getPort() + " Detected LINK DOWN for NJT Connection ,init message not sent = " + evt.getNewValue());
	    		  Audit.audit(Audit.AUD_GATE_RTR_NJT_DISCONNECT, Audit.AUD_GATE_RTR_NJT_DISCONNECT,t);
		    }
		}
     }
    
    private Timer connTimer = null;
   
	public class InitMessageTimer implements TimeoutHandler {
		public InitMessageTimer() {
		};
		
		public void processTimeout() {
			doProcessTimeout();
		};
	};
	
	InitMessageTimer initTimeoutHandler = new InitMessageTimer();
	
    public static final String[][] StatusMessageTypes = {
    	{"DeviceStatusOnly", "D"},
    	{"TrainStatusOnly", "T"},
    	{"Both", "B"},
     };
	
    private boolean started = false;
	private String origin = null;
	private StringBuffer intlgNames = null;
	
	private Fork fork = null;
	// I need a COMM Connection manager

	// status messages:  fork -> filter -> duplicateFilter (cache)-> COMM
	private ClassFilter deviceStatusFilter = null;
	private DeviceStatusCache deviceStatusDuplicateFilter = null;
	// train messages:  fork -> class filter -> train status listener (Router) 
	private ClassFilter trainStatusFilter = null;
	
	// outgoing messages - outputQueue -> printer -> COMM
	private NJT2Interface njt2Interface = null;
	private Log4JPrinter gipPrinter = null;  
	private Log4JPrinter commPrinter = null;  
	private Log4JPrinter forkPrinter = null;
	private SimpleTCPServerConnection commInterface = null;  // TCP server to send device status messages to COMM

	// TEMPORARY - until NJT implements one init message filters
//		    public static final String[][] interlockingFilters = {
//		    	{"CAPE", "CA"},
//		    	{"GRAW", "GRI"},
//		    	{"WOOD", "WO"},
//		    	{"KEARNEY", "KEI"},
//		     };
	
    private com.amtrak.njt2msgs.ObjectFactory njtFactory = new com.amtrak.njt2msgs.ObjectFactory();
    private String beanName = null;
    private Logger l = null;
    protected String myHostName = null;
    private boolean commConnected = false;
    private ConnectionMonitor commConnectionMonitor = null;
    private ConnectionMonitor njtConnectionMonitor = null;
    // TODO get the resetMinutes value from the config file
    private long resetMinutes = 2L; // time to wait to reset NJT connection

	private NJT2InStreamFormatter njt2InStreamFormatter = null;
	private NJT2OutStreamFormatter njt2OutStreamFormatter = null;
	private NJTLinkListener njt2LinkListener = new NJTLinkListener();
	
	private Thread ct = null;
	private Thread nt = null;
	
	public void setNJT2COMMConfig(NJT2COMMConfig njt2COMMConfig) {
		this.njt2COMMConfig = njt2COMMConfig;
	}

	
	// configurations
	private NJT2COMMConfig njt2COMMConfig = null;
	private NJT2Config njt2Config = null;

	public NJT2COMMConfig getNJT2COMMConfig() {
		return njt2COMMConfig;
	}

	public void setNJT2Config(NJT2Config inNjt2Config) {
		this.njt2Config = inNjt2Config;
	}
	public NJT2Config getNJT2Config() {
		return njt2Config;
	}

	
	public String getOrigin() {
		if (origin == null) {
			setOrigin("Amtrak");
		}
		return origin;
	}
	public void setOrigin(String newOrigin) {
		origin = newOrigin;
	}

	/**
	 * Creates the beans
	 */
	private void createBeans() {

		try {
			myHostName = java.net.InetAddress.getLocalHost().getHostName();
		} catch (UnknownHostException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			System.exit(-1);
		}

		setBeanName(njt2COMMConfig.getName());
		l = LogManager.getLogger(getBeanName());
		getLogger().debug("Creating and configuring beans");
		
		njt2OutStreamFormatter = new NJT2OutStreamFormatter();
		njt2InStreamFormatter = new NJT2InStreamFormatter(njt2LinkListener, njt2Config);
	
		fork = new Fork();
		forkPrinter = new Log4JPrinter();
		forkPrinter.setName("NJT2COMM Input from NJT (" + njt2COMMConfig.getName() + ")");
		
		// for processing train info messages:  class filter, train filter, 
		// translator, cache, header
		trainStatusFilter = new ClassFilter(TrainStatus.class);
		

		// for processing device status messages - class, interlocking filter,
		//   cache, translator, header
		deviceStatusFilter = new ClassFilter(DeviceStatus.class);
		deviceStatusDuplicateFilter = new DeviceStatusCache();
		// deviceStatusConverter = new NJT2DeviceStatusConverter();
		// deviceStatusTranslator = new DeviceStatusTranslater();
		
		// Phase III - COMM interface:  queue, printer, interface:
		commPrinter = new Log4JPrinter();
		commPrinter.setName("NJT2COMM Output to COMM (" + njt2COMMConfig.getName() + ")");
		
		gipPrinter = new Log4JPrinter();
		gipPrinter.setName("NJT2COMM Output to NJT2Router (" + njt2COMMConfig.getName() + ")");


		njt2OutStreamFormatter.setName(njt2COMMConfig.getName());
		getCOMMInterface().setName("COMM Outbound (" + getNJT2COMMConfig().getName() + ")"); 
		getCOMMInterface().setPort(getNJT2COMMConfig().getCOMMConnection().getPort());
		getCOMMInterface().setQueueWhileDown(false);
		getCOMMInterface().allowAllClients();
		getCOMMInterface().setIOStreamFormatter(njt2OutStreamFormatter);  // Do I need to worry about the includeLength value?
		getCOMMInterface().addPropertyChangeListener(new COMMLinkListener());
		commConnectionMonitor = new ConnectionMonitor(getCOMMInterface());
    	// 2010-12-29 RDJP commented out, depends on new version of ConnectionMonitor 
    	// for possible use to reset connections after period of inactivity
   		//commConnectionMonitor.setRestartMins(getResetMinutes());
		
		getNJT2Interface().setName("NJT Inbound (" + getNJT2COMMConfig().getName()+ ")");
		getNJT2Interface().setQueueWhileDown(false);
		getNJT2Interface().setUrl(getNJT2COMMConfig().getNJTConnection().getUrl());
		getNJT2Interface().setPort(getNJT2COMMConfig().getNJTConnection().getPort());
		getNJT2Interface().setIOStreamFormatter(njt2InStreamFormatter);
		getNJT2Interface().addPropertyChangeListener(njt2LinkListener);
		getNJT2Interface().setMessageListener(forkPrinter);
		njtConnectionMonitor = new ConnectionMonitor(njt2Interface);
		

		
		// would need interlocking prefix to implement the filter
//			interlockingFilter = new NJT2InterlockingFilter();
//			interlockingFilter.setAllowedInterlockings(getNJT2COMMConfig().getInterlocking());
		
		l.debug("Completed creating beans");

	}
	
	
	public SimpleTCPServerConnection getCOMMInterface() {
		if (commInterface == null) {
			commInterface = new SimpleTCPServerConnection();
		}
		return commInterface;
	}

	public NJT2Interface getNJT2Interface() {
		if (njt2Interface == null) {
			njt2Interface = new NJT2Interface();
		}
		return njt2Interface;
	}


	/**
	 * Handle a shutdown of the process
	 */
	public synchronized void shutdown() {
		if (started) {
		getLogger().info("Shutting down NJT2 connection for " + getNJT2Interface().getName());
		}
		getNJT2Interface().terminate();
        getCOMMInterface().terminate();
        deviceStatusDuplicateFilter.reset();
        started = false;
	}

	
	/**
	 * Configures the thread for the NJT interface
	 */
	public void configure(NJT2COMMConfig inNJTCOMMConfig,
			              NJT2Config inNJTConfig,
			              MessageListener trainStatusListener) {
		
		setNJT2COMMConfig(inNJTCOMMConfig);
		setNJT2Config(inNJTConfig);
		
	    createBeans();
	    
	    wireConnections(trainStatusListener);
   
	}
	/**
	 * Wires the connections
	 */
	private void wireConnections(MessageListener trainStatusListener) {

		getLogger().debug("Wiring connections");
		
		// getNJT2Interface().setMessageListener(forkPrinter);
		forkPrinter.setMessageListener(fork);

		// 1) trainInfo path:
		//   trainStatusFilter ->
		//     gipPrinter ->
		//		external listener (trainStatusListener 
		//          - in this case the router receiving trainStatus messages 
		//            from all instances of this bean in a single queue)
		fork.setMessageListener(trainStatusFilter);
		trainStatusFilter.setMessageListener(gipPrinter);
		gipPrinter.setMessageListener(trainStatusListener);
		
		// 2) deviceStatus path:
		//   deviceStatusFilter ->
		//       deviceStatusDuplicateFilter ->
		//             commPrinter ->
		//				   commInterface.
		
		fork.setMessageListener2(deviceStatusFilter);
		deviceStatusFilter.setMessageListener(deviceStatusDuplicateFilter);
		deviceStatusDuplicateFilter.setMessageListener(commPrinter);
		commPrinter.setMessageListener(getCOMMInterface());

		l.debug("Wiring completed");

	}

	/**
	 * Insert the method's description here.
	 * Creation date: (3/31/2003 4:01:31 PM)
	 * @return org.apache.log4j.Logger
	 */
	private Logger getLogger() {
		return l;
	}

    /**
     * Reset the COMM link.
     */
    public synchronized void resetCOMMLink() {
    	if (getCOMMInterface().getConnected() == true) {
   	       getCOMMInterface().terminate();
     	}
    	
         deviceStatusDuplicateFilter.reset();
 
    	// force garbage collection
    	System.gc();
        
        // publish the interface
     	publishForCOMM();
   }
    
	
    /**
     * Handles a COMM link reset.
     */
    public synchronized void commLinkReset() {
    	if (getCOMMInterface().getConnected() == false) {
    		return;
     	}
    	
        getCOMMInterface().terminate();
        deviceStatusDuplicateFilter.reset();
 
    	// force garbage collection
    	// System.gc();
        
        // publish the interface
     	publishForCOMM();
   }
    
    public synchronized void commLinkDown() {
        if (started) {
            started = false;
            commInterface.terminate();
            
        }
    }
    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public MessageEvent processMessage(MessageEvent message) {
    	// tell COMM connection monitor when we receive a message (used for resets)
    	// 2010-12-29 RDJP commented out, depends on new version of ConnectionMonitor 
    	// for possible use to reset connections after period of inactivity
    	// commConnectionMonitor.setLastMessageTS(Calendar.getInstance());
        // delegate to the head of the chain (fork)
        return fork.processMessage(message);
        
    }
    
    public synchronized void start() {
       	monitorConnections();
       	publishForCOMM();
       	started = true;
    }
    
    private synchronized void publishForCOMM() {
    	if (getCOMMInterface().getConnected()) {
    		return;
    	}
     	try {
    		getLogger().info(getBeanName() + " Publishing to COMM on " + getCOMMInterface().getPort());
      		getCOMMInterface().publish();
		} catch (Exception ioe) {
			getLogger().error("IO error while publishing to COMM: " + ioe.getMessage(), ioe);
			System.exit(1);
		}
    }
    
    private void monitorConnections() {
    	if (ct == null) 
           {
  	   ct = new Thread(commConnectionMonitor,"COMM Connection Monitor (" + getNJT2COMMConfig().getName() + ")");
	   ct.start();
    	   }
    	if (nt == null) 
           {
	   nt = new Thread(njtConnectionMonitor, "NJT Connection Monitor (" + getNJT2COMMConfig().getName() + ")");
	   nt.start();
    	   }
    }
                                    
    private void connectToNJT () {
    	if (!commConnected) {
    		return;
    	}
        try {
    		 getNJT2Interface().connect();
		} catch (Exception ioe) {
			getLogger().error("IO error while connecting to NJT: " + ioe.getMessage(), ioe);
			System.exit(1);
		}
    }
		
	@SuppressWarnings("unused")
	private void sendRegistrationMessage () {	
		intlgNames = new StringBuffer();
		int i = 0;
		// send initialization message
		try {
			com.amtrak.njt2msgs.Registration data = njtFactory.createRegistration();
			data.setOrigin(getOrigin());
			data.setSeqNo(0);
			data.setTime(Calendar.getInstance().toString());
			// set the required status message type in the initialization message
			for (int j=0; j<StatusMessageTypes.length; j++) {
				if (njt2COMMConfig.getStatusRequestType().compareTo(StatusMessageTypes[j][0])== 0) {
					data.setStatusMessageType(StatusMessageTypes[j][1]);
					break;
				}
			}
			if (data.getStatusMessageType() == null) {
				getLogger().error("Status message type parameter invalid or missing for " + njt2COMMConfig.getName());
				}
			Iterator<Interlocking> iter = njt2COMMConfig.getInterlocking().iterator();
			while (iter.hasNext()) {
				Intlg intlg = njtFactory.createInitConnectionIntlg();
				com.amtrak.njt2msgs.Registration.Intlg intlg1 = njtFactory.createRegistrationIntlg();
				com.amtrak.config.impl.NJT2COMMConfigImpl.InterlockingImpl o = (InterlockingImpl) iter.next();
				intlg1.setName(((InterlockingImpl) o).getName());
				data.getIntlg().add(intlg1);
				if (i>0) {
					intlgNames.append (",");
				}
				i++;
				intlgNames.append(intlg.getName());
			}
			DataMessageEvent registrationMessage = new DataMessageEvent("Amtrak", getOrigin(), data);
			if (getNJT2Interface().getConnected() == true) {
						System.out.println(registrationMessage.toString());
				getNJT2Interface().processMessage(registrationMessage);
	    		String s = new String("NJT2 Router " + getNJT2COMMConfig().getName() + " Initialization message sent to NJT for interlockings (" + intlgNames + ")");
	    		getLogger().info(s);
				Audit.audit(Audit.AUD_GATE_RTR_NJT_INIT_SENT, Audit.AUD_GATE_RTR_NJT_INIT_SENT, s);
				getLogger().info(registrationMessage.toString());
			} else {
				getLogger().info("NJT not connected, init message not sent");
			}
		} catch (Exception e) {
			getLogger().error("Error creating InitConnection message for NJT2", e);
			System.exit(1);
		}
    }
	
	private void sendInitializationMessage () {
		sendInitConnectionMessage();
	}
	
	//	SPR U165: Added StatusMessageType to InitConnection message 
	private void sendInitConnectionMessage () {	
		intlgNames = new StringBuffer();
		int i = 0;


		// send initialization message
		try {
			com.amtrak.njt2msgs.InitConnection data = njtFactory.createInitConnection();
			data.setOrigin(getOrigin());
			data.setSeqNo(0);
			data.setTime(Calendar.getInstance());
			// set the status message type in the initialization message
			for (int j=0; j<StatusMessageTypes.length; j++) {
				if (njt2COMMConfig.getStatusRequestType().compareTo(StatusMessageTypes[j][0])== 0) {
					data.setStatusMessageType(StatusMessageTypes[j][1]);
					break;
				}
			}
			if (data.getStatusMessageType() == null) {
				getLogger().error("Status message type parameter invalid or missing for " + njt2COMMConfig.getName());
			}

			Iterator<Interlocking> iter = njt2COMMConfig.getInterlocking().iterator();
			while (iter.hasNext()) {
				Intlg intlg = njtFactory.createInitConnectionIntlg();
				com.amtrak.config.NJT2COMMConfig.Interlocking o = (Interlocking) iter.next();
				intlg.setName(((InterlockingImpl) o).getName());
				data.getIntlg().add(intlg);
				if (i>0) {
					intlgNames.append (",");
				}
				i++;
				intlgNames.append(intlg.getName());
			}
			DataMessageEvent initMessage = new DataMessageEvent("Amtrak", getOrigin(), data);
			if (getNJT2Interface().getConnected() == true) {
				getNJT2Interface().processMessage(initMessage);
	    		String s = new String("NJT2 Router " + getNJT2COMMConfig().getName() + " Initialization message sent to NJT for interlockings (" + intlgNames + ")");
	    		getLogger().info(s);
				Audit.audit(Audit.AUD_GATE_RTR_NJT_INIT_SENT, Audit.AUD_GATE_RTR_NJT_INIT_SENT, s);
				
	    		// Cancel and reset a timer here. If the timer expires we need to reconnect
	    		// to NJT. If no time out is configured then skip it, it's optional SPR-U671.
				if (getNJT2Config() != null && getNJT2Config().getNJTConnTimeout() != null) {
					if( connTimer != null ){
						connTimer.cancel();
					}

					if( getNJT2Config() != null ) {
						connTimer = new Timer(initTimeoutHandler, 
								njt2InStreamFormatter.getConnTimeout() * 60);	// Timeout in Minutes.
						connTimer.schedule();
						njt2InStreamFormatter.setMessageReceived(false);
						//getLogger().info("sendInitConnectionMessage: timer set to " + njt2InStreamFormatter.getConnTimeout() + " minutes.");
					}
				}
			} else {
				getLogger().info("NJT not connected, init message not sent");
			}
		} catch (Exception e) {
			getLogger().error("Error creating InitConnection message for NJT2", e);
			System.exit(1);
		}
    }

	public void setBeanName(String configName) {
		this.beanName = this.getClass().getName() + "(" + configName + ")";
	}

	public String getBeanName() {
		return beanName;
	}

	public long getResetMinutes() {
		return resetMinutes;
	}

	public void setResetMinutes(long resetMinutes) {
		this.resetMinutes = resetMinutes;
	}
	
	// If the Idle timer expires reconnect to NJT.
	 void doProcessTimeout() {
		// Messages are coming in so no need to reconnect. 
		if( njt2InStreamFormatter.aMessageWasReceived()) {
			return;
	 	}
	    	
	   	PropertyChangeEvent evt; 

	   	getLogger().info("NJT Inbound Connection idle timer timed out after " + njt2InStreamFormatter.getConnTimeout() +" minutes; Reconnecting.");
	   	// Determine if both timers are in use. If so combine the timeouts.
	   	if(getNJT2Config().getNJTInitTimeout() != null) {
	   		njt2InStreamFormatter.setConnTimeout(getNJT2Config().getNJTConnTimeout() + getNJT2Config().getNJTInitTimeout());
	   	} else {
	   		njt2InStreamFormatter.setConnTimeout(getNJT2Config().getNJTConnTimeout());
	   	}
	   	/* After inactivity timeout trigger a property change and reconnect to NJT */
	   	evt = new PropertyChangeEvent(this, CCTIPConnectionMonitor.CONNECTED_PROPERTY, true, false);
	   	njt2LinkListener.propertyChange(evt);
	}

}
