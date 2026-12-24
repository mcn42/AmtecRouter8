/**
 *  01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.njt2;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.ConfigurationSource;
import org.apache.logging.log4j.core.config.Configurator;

import com.amtrak.cctip.CCTIPConnectionMonitor;
import com.amtrak.config.UrlPort;
import com.amtrak.config.NJT2Config;

/**
 * @author Ron Ploeg
 * 
 * For testing traffic from NJT for NJT2Router
 * 
 * Publish as server on NJTConnection port. Read an xml file
 * and send transactions to the router on the open connection.
 *
 */
public class SIMGIP {

	public final static transient java.lang.String USAGE =
		"Usage:  SIMGIP <config dir>";
	public static final transient int WAIT = 60 * 1000;
	private java.io.File configDirectory = null;
	private UrlPort loggingURL;
	private NJT2Config njt2Config = null;
	
	private NJT2CCTIPStreamFormatter cctipStreamFormatter = null;
	
	private SimGIPServer gipServer = new SimGIPServer();

	private SimPrinter gipPrinter = null;	//TODO change
	
	private boolean gipConnected = false;

	private static SIMGIP me = null;

    public class GIPLinkListener implements PropertyChangeListener {

		public GIPLinkListener() {
		    super();
		}

/* (non-Javadoc)
 * @see java.beans.PropertyChangeListener#propertyChange(java.beans.PropertyChangeEvent)
 */
		public void propertyChange(PropertyChangeEvent evt) {
		    
			String msg = "SIMGIP: GIP Link Listener " + evt.getPropertyName() + " " + evt.getSource() + " " + evt.getNewValue();
			System.out.println(msg);
			getLogger().info(msg);
		    if ((evt.getPropertyName()==CCTIPConnectionMonitor.CONNECTED_PROPERTY)) {
		    	gipConnected = true;
		        
		    } else if ((evt.getPropertyName()==CCTIPConnectionMonitor.LINK_DOWN_PROPERTY)) {
//		        if (njt != null) {
//		            njt.cctipLinkDown();
//		        }
		    }
		}
     }
    private SIMGIP() {
    	super();
    }

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		// first, create me.

		SIMGIP.me = new SIMGIP();
		
		// args[0] is the config directory.

		try {

			// get the directory with configuration files.
			File configDir = new File(args[0]);
			if (!configDir.exists() || !configDir.isDirectory()) {
				abend(args[0] + " is not a directory");
			}
			me.setConfigDirectory(configDir);

			// get the output data directory
//			File dataFile = new File(args[1]);
//			me.setDataFile(dataFile);
			
			// configure log4j
                        String log4jFilePath = configDir + File.separator + "njt2sim_log4j.xml";
                        ConfigurationSource source = new ConfigurationSource( new FileInputStream(log4jFilePath));
                        Configurator.initialize(null,source);

			// configure JAXB
			com.amtrak.util.XMLUtility.setJAXBProviderSun();

			// Log what's happening
			Logger l = LogManager.getLogger(SIMGIP.class.getName());
			l.info("GIP Server Simulator started");

			// read the configuration files
			me.readConfigs();
			
                        // TelnetAppender is no longer supported by Log4j2.
                        // It has not been used since the port to Linux.
			// if necessary, reconfigure log4j
			/*if (me.loggingURL != null) {
			    TelnetAppender socket = new TelnetAppender();
				socket.setPort(me.loggingURL.getPort());
				socket.setName("TelnetLogger");
				socket.setThreshold(Priority.INFO);
				
				PatternLayout layout = new PatternLayout("%d{HH:mm:ss} %-5p %c{1} : %m%n");
				layout.activateOptions();
				
				socket.setLayout(layout);				
				socket.activateOptions();

				LogManager.getRootLogger().addAppender(socket);
	
			}*/
			
			 //create the beans to wire
			me.configure();
			
			 // start simulation - publish and connect
			me.startSims();
			
			me.testResets();
			 
		 
		} catch (Exception e) {
			LogManager.getLogger(SIMGIP.class.getName()).fatal("Unexpected Exception: " + e.getMessage(), e);
			System.exit(1);
		}
	}
	
	private void readConfigs() {
		File directory = getConfigDirectory();
		
		getLogger().debug("Reading configuration files in " + directory.getPath());
		
		// connection configuration
		File f = new File(directory, "Connections.xml");
		NJT2ConfigurationManager mgr = new NJT2ConfigurationManager(f);
		mgr.loadByHost();
		njt2Config = mgr.getNJT2Config();
	}

	
	private void configure() {
		
		getLogger().atLevel(Level.DEBUG);

		// GIP sim server
		cctipStreamFormatter = new NJT2CCTIPStreamFormatter();
				
		gipPrinter = new SimPrinter();
		gipPrinter.setName(SimPrinter.class.getName() + ".SIMGIP_RCV");
		gipServer.setName("SIMGIP");
		gipServer.allowAllClients();
		gipServer.setIOStreamFormatter(cctipStreamFormatter);
		gipServer.setPort(njt2Config.getGIPConnection().getPort());
		gipServer.setMessageListener(gipPrinter);
		gipServer.addPropertyChangeListener(new GIPLinkListener());
		
//		NJT2COMMConfig njt2COMMConfig = njt2Config.getNJTCOMMConfig(0);

	}
	
	private void startSims(){
		gipServer.publish(); 
	}
	
	private void testResets() {
		DataInputStream stdIn = new DataInputStream(System.in);
		while (true) {
			System.out.println("Press enter to execute terminate/publish sequence (CTL-C to exit)");
			try {
				String s = stdIn.readLine();
				terminatePublish();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
		
	private void terminatePublish() {
		try {
			gipServer.terminate();
			getLogger().info("GIP Server connection terminated");
			Thread.sleep(5000);
			gipServer.publish();
			getLogger().info("GIP Server published");
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	private static void abend(String s) {

		System.out.println(s);
		System.out.println(USAGE);
		System.exit(1);
	}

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

}
