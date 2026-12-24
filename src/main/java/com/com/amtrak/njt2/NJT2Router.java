/**
 * 
 * 09/05/2017 BB/RP SPR-U598 Modifications for unit testing receiving data from NJT
 * 12/20/2015 BB/RP SPR-U592 Mods to support the Idle timer for NJT inbound messages
 */
package com.amtrak.njt2;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.net.UnknownHostException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LoggerContext;

import com.amtrak.cctip.Audit;
import com.amtrak.cctip.CCTIPConnectionMonitor;
import com.amtrak.cctip.CCTIPInterface;
import com.amtrak.config.UrlPort;
import com.amtrak.messagebean.beans.Log4JPrinter;
import com.amtrak.messagebean.beans.MessageQueue;
import com.amtrak.njt2.TrainStatusCache;
import com.amtrak.njt2.beans.NJT2COMM;
import com.amtrak.config.NJT2Config;
import com.amtrak.util.MemoryMonitor;
import com.amtrak.util.MemoryMonitorResponder;

/**
 * Router to receive device status and train status messages
 * from NJT on multiple connections.  Train status messages
 * are routed to GIP (CTCWS).  Device status messages are
 * routed to COMM on multiple connections (based on interlockings).
 * 
 * @author Ron Ploeg
 *
 */
public class NJT2Router {
	
	public final static transient java.lang.String USAGE =
		"Usage:  NJT2Router <config dir>";
	private static NJT2Router instance = null;
	public static int numInstances = 0;
	
	private java.io.File configDirectory = null;
	private UrlPort loggingURL;
	private NJT2Config njt2Config = null;

	public NJT2Config getNjt2Config() {
		return njt2Config;
	}

	public void setNjt2Config(NJT2Config njt2Config) {
		this.njt2Config = njt2Config;
	}

	private NJT2COMM[] njt2COMM = null;		//in-bound message sources (NJT)
	private CCTIPInterface cctipInterface = null; 	//out-bound messages to GIP/CTCWS
	private CCTIPLinkListener cctipLinkListener = null;
	private Log4JPrinter gipPrinter = null;
	private Log4JPrinter cctipPrinter = null;
	private TrainStatusTranslator trainStatusTranslator = null;
	private TrainStatusCache trainStatusCache = null;
	private String myHostName = null;
	private long lowMemoryThreshold = 25000L;
	private MemoryMonitor memoryMonitor = null;
	private boolean isShutdown = true;
	
	private NJT2Router() {
		super();
	}
	
	// configs
	
	public class LowMemoryResponder implements MemoryMonitorResponder 
           {
	   public void doLowMemory(long availMem, long thresholdMem) 
               {
	       String s = "NJT2 Router shutting down, available memory " + availMem + " bytes below threshhold " + thresholdMem;
	       getLogger().error(s);
	       Audit.audit(Audit.AUD_GATE_RTR_MESSAGE, Audit.AUD_GATE_RTR_MESSAGE, s);
    	       doGracefulShutdown();
	       }
	   }

    public class CCTIPLinkListener implements PropertyChangeListener {

		public CCTIPLinkListener() {
		    super();
		}
		
		/* (non-Javadoc)
		 * @see java.beans.PropertyChangeListener#propertyChange(java.beans.PropertyChangeEvent)
		 */
		public synchronized void propertyChange(PropertyChangeEvent evt) {
		    
		    if ((evt.getPropertyName()==CCTIPConnectionMonitor.CONNECTED_PROPERTY)) {
	    	       String s = new String("NJT2 Router " + myHostName + " GIP " + cctipInterface.getUrl() + "::" + cctipInterface.getPort() + " Connected = " + evt.getNewValue());
		       getLogger().info(s);
		       // Audit message won't be delivered if link to GIP is down
		       // (GIP is recipient of Audit messages)
		       Audit.audit(Audit.AUD_GATE_RTR_GIP_CONNECT, Audit.AUD_GATE_RTR_GIP_CONNECT, s);
		    } else if ((evt.getPropertyName()==CCTIPConnectionMonitor.LINK_RESET_PROPERTY)) {
		       // handle reset
	    	       String s = new String("Router " + myHostName + " GIP " + cctipInterface.getUrl() + "::" + cctipInterface.getPort() + " CTCWS (Link Reset received) = " + evt.getNewValue());
		       getLogger().info(s);
		       Audit.audit(Audit.AUD_GATE_RTR_MESSAGE, Audit.AUD_GATE_RTR_MESSAGE, s);
		    } else if ((evt.getPropertyName()==CCTIPConnectionMonitor.LINK_DOWN_PROPERTY)) {
		       // handle link down
	    	       String s = new String("NJT2 Router " + myHostName + " GIP " + cctipInterface.getUrl() + "::" + cctipInterface.getPort() + " CTCWS Disconnected (Link down) = " + evt.getNewValue());
		       getLogger().info(s);
		       Audit.audit(Audit.AUD_GATE_RTR_MESSAGE, Audit.AUD_GATE_RTR_MESSAGE, s);
		       doCTCWSLinkDown();
		    } else if ((evt.getPropertyName()==CCTIPConnectionMonitor.LINK_UP_PROPERTY)) {
		       // handle link up
	    	       String s = new String("NJT2 Router " + myHostName + " GIP " + cctipInterface.getUrl() + "::" + cctipInterface.getPort() + " CTCWS Connected (Link up) = " + evt.getNewValue());
		       getLogger().info(s);
		       Audit.audit(Audit.AUD_GATE_RTR_MESSAGE, Audit.AUD_GATE_RTR_MESSAGE, s);
		       doCTCWSLinkUp();
		    }
		}
    }
	    
    public static synchronized NJT2Router getInstance() {
    	if (instance == null) {
    		instance = new NJT2Router();
     		return instance;
    	} else {
    		return null;
    	}
    }
    
    public static synchronized int getNumInstances () {
    	return numInstances;
    }

    public Object clone() throws CloneNotSupportedException {
    	throw new CloneNotSupportedException();
    }
    
	/**
	 * Prints the error message, usage, and abends.
	 * @param s java.lang.String
	 */
	private static void abend(String s) {

		System.out.println(s);
		System.out.println(USAGE);
		System.exit(1);
	}

	/**
	 * @param args
	 */
	public static void main(String[] args) {

		// first, create me.
		if (NJT2Router.getNumInstances() > 0) {
			NJT2Router.abend("NJT2Router only one instance allowed");
		}
		
		NJT2Router me = NJT2Router.getInstance();
		
		// args[0] is the config directory.
		if (args.length != 1) {
			abend ("Incorrect number of arguments");
		}
		
		me.runInstance(args[0]);

	}
	
	public void runInstance(String configDirName) {

		if (NJT2Router.getNumInstances() > 1) {
			NJT2Router.abend("NJT2Router only one instance allowed");
		}
		try  
                  {
		  // get the directory with configuration files.
		  File configDir = new File(configDirName);
		  if (!configDir.exists() || !configDir.isDirectory()) {
				abend(configDirName + " is not a directory");
		     }
		  setConfigDirectory(configDir);

		  // configure log4j
		  File log4jFile = new File(configDir, "njt2_log4j.xml");
		  //DOMConfigurator.configure(log4jFile.getAbsolutePath());
		  LoggerContext context = (org.apache.logging.log4j.core.LoggerContext) LogManager.getContext(false);
		  context.setConfigLocation(log4jFile.toURI());

		  // configure JAXB
		  com.amtrak.util.XMLUtility.setJAXBProviderSun();

		  // Log what's happening
		  Logger l = LogManager.getLogger(NJT2Router.class.getName());
		  l.info("NJT2Router started");

		  // read the configuration files
		  doReadConfigs();

		  // TelnetAppender is no longer supported by Log4j2.
		  // It has not been used since the port to Linux.
		  // if necessary, reconfigure log4j
		  /*if (loggingURL != null)
                     {
		     TelnetAppender socket = new TelnetAppender();
		     socket.setPort(loggingURL.getPort());
		     socket.setName("TelnetLogger");
		     socket.setThreshold(Priority.INFO);
				
		     PatternLayout layout = new PatternLayout("%d{HH:mm:ss} %-5p %c{1} : %m%n");
		     layout.activateOptions();
		     socket.setLayout(layout);				
	     	     socket.activateOptions();
	             LogManager.getRootLogger().addAppender(socket);
		     }*/
			
		  // create the beans to wire
		  configure();
			
		  // start message processing
		  doStart();

		  } 
              catch (Exception e) 
                 {
		 LogManager.getLogger(NJT2Router.class.getName()).fatal("Unexpected Exception: " + e.getMessage(), e);
		 System.exit(1);
		 }
	}
	
	/**
	 * Creates the beans
	 */
	public void configure() {

		try {
			myHostName = java.net.InetAddress.getLocalHost().getHostName();
		} catch (UnknownHostException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			abend("Unable to get host name");
		}
		
		Logger l = getLogger();
		l.debug("Creating and configuring beans");

		// configure the interface to CCTIP (GIP)
		cctipInterface = new CCTIPInterface();
		cctipInterface.configure(njt2Config.getGIPConnection().getUrl(),
				njt2Config.getGIPConnection().getPort());
		cctipLinkListener = new CCTIPLinkListener();
		cctipInterface.addPropertyChangeListener(cctipLinkListener);
		
		trainStatusTranslator = new TrainStatusTranslator();
		trainStatusCache = TrainStatusCache.getInstance();
		
		// gip printer is the cctipInterface inbound queue 
		// used by NJT2COMM beans to send to cctipInterface
		gipPrinter = new Log4JPrinter();  
		gipPrinter.setName("NJT2Router Output to GIP");
		gipPrinter.setMessageListener(trainStatusCache);
		trainStatusCache.setMessageListener(trainStatusTranslator);
		trainStatusTranslator.setMessageListener(cctipInterface);
		cctipPrinter = new SimPrinter();
		cctipInterface.setMessageListener(cctipPrinter);
		
		// set up GIP to receive audit messages
		// consider adding cache
		Audit.getInstance().setMessageListener(cctipInterface);
		
		// create and configure beans to receive messages from NJT2 
		// one for each interlocking
		// and forward device status to COMM, cache Train Status for GIP/CTCWS/CCTIP
		njt2COMM = new NJT2COMM[njt2Config.getNJTCOMMConfigLength()];
		for (int i=0; i<njt2Config.getNJTCOMMConfigLength(); i++) {
			njt2COMM[i] = new NJT2COMM();
			// configure and connect each NJT2-COMM bean 
			// to the CCTIP interface in-bound message queue
			njt2COMM[i].configure(njt2Config.getNJTCOMMConfig()[i], njt2Config, gipPrinter);
		}
		
		memoryMonitor = new MemoryMonitor (lowMemoryThreshold, new LowMemoryResponder());

		l.debug("Completed creating beans");

	}
	/**
	 * Reads the configuration files.
	 * @param directory java.io.File - the directory containing the configurations.
	 */
	public void doReadConfigs() {

		File directory = getConfigDirectory();
		
		getLogger().debug("Reading configuration files in " + directory.getPath());
		
		// connection configuration
		File f = new File(directory, "Connections.xml");
		NJT2ConfigurationManager mgr = new NJT2ConfigurationManager(f);
		mgr.loadByHost();
		njt2Config = mgr.getNJT2Config();
		if (njt2Config.getLowMemoryKB() != null) {
			if (njt2Config.getLowMemoryKB() != 0) {
				lowMemoryThreshold = njt2Config.getLowMemoryKB() * 1000L;
			}
		}
	}		

	/**
	 * Insert the method's description here.
	 * Creation date: (5/7/2003 12:46:37 PM)
	 * @return java.io.File
	 */
	public java.io.File getConfigDirectory() {
		return configDirectory;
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
	 * Sets the directory containing the configuration files.
	 * @param newConfigDirectory java.io.File
	 */
	public void setConfigDirectory(java.io.File newConfigDirectory) {
		configDirectory = newConfigDirectory;
	}

		

	public void doStart() {
    
		getLogger().debug("Starting message processing");
		
		monitorMemory();

		// start cctipInterface
		cctipInterface.getInboundMessageQueue().setState(MessageQueue.PROCESS);
		cctipInterface.startInterface();
	}
	
	private void monitorMemory () {

		Thread t = new Thread(memoryMonitor, "MemoryMonitor");
		t.start();

	}

	private void doGracefulShutdown() {
		// shutdown cctipInterface and the NJT-COMM connections
		cctipInterface.shutdown();
		doShutdownNJT2COMMConnections();
		System.exit(0);
	}
	
	private synchronized void doCTCWSLinkDown() {
		if (!isShutdown) 
                   {
		   String s = "NJT2 Router shutting down COMM and NJT connections, CTCWS link down message received";
		   getLogger().info(s);
		   Audit.audit(Audit.AUD_GATE_RTR_COMM_DISCONNECT,Audit.AUD_GATE_RTR_COMM_DISCONNECT,s);
		   doShutdownNJT2COMMConnections();
		   }
	}
	
	private synchronized void doCTCWSLinkUp() {
		if (isShutdown) 
                   {
		   String s = "NJT2 Router starting COMM and NJT connections, CTCWS link up message received";
		   getLogger().info(s);
		   Audit.audit(Audit.AUD_GATE_RTR_COMM_CONNECT, Audit.AUD_GATE_RTR_COMM_CONNECT, s);
		   doStartNJT2COMMConnections();
		   }
	}
	
	private synchronized void doStartNJT2COMMConnections() {
		// start each NJT2-COMM bean
		for (int i=0; i<njt2COMM.length; i++) {
			njt2COMM[i].start();
		}
		isShutdown = false;
	}

	private synchronized void doShutdownNJT2COMMConnections() {
		// shutdown each NJT2-COMM bean
		for (int i=0; i<njt2COMM.length; i++) {
			njt2COMM[i].shutdown();
		}
		isShutdown = true;
	}
}
