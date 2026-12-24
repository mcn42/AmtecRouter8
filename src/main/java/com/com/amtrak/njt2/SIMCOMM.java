/**
 * 
 *  08/22/2017 BB/RP SPR-U598 Modifications for unit testing receiving data from NJT
 *  01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.njt2;

import java.io.File;
import java.io.FileInputStream;
import java.util.Scanner;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.ConfigurationSource;
import org.apache.logging.log4j.core.config.Configurator;

import com.amtrak.config.UrlPort;
import com.amtrak.config.NJT2COMMConfig;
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
public class SIMCOMM {

	public final static transient java.lang.String USAGE =
		"Usage:  NJT2Simulator <config dir>";
	public static final transient int WAIT = 60 * 1000;
	private java.io.File configDirectory = null;
	private UrlPort loggingURL;
	private File dataFile = null;
	private NJT2Config njt2Config = null;
	
	private SimCOMMClient commClient = new SimCOMMClient();

	private SimPrinter commPrinter = null; 
	
	private static SIMCOMM me = null;

    private SIMCOMM() {
    	super();
    }

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		// first, create me.

		SIMCOMM.me = new SIMCOMM();
		
		// args[0] is the config directory.

		try {

			// get the directory with configuration files.
			File configDir = new File(args[0]);
			if (!configDir.exists() || !configDir.isDirectory()) {
				abend(args[0] + " is not a directory");
			}
			me.setConfigDirectory(configDir);

			// configure log4j
            // Replace DOMConfigurator class for Log4j 2
            String log4jFilePath = configDir + File.separator + "njt2sim_log4j.xml";
            ConfigurationSource source = new ConfigurationSource( new FileInputStream(log4jFilePath));
            Configurator.initialize(null,source);

			// configure JAXB
			com.amtrak.util.XMLUtility.setJAXBProviderSun();

			// Log what's happening
			Logger l = LogManager.getLogger(SIMCOMM.class.getName());
			l.info("COMM Client started");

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
			
			 // read NJT2 test data
			 // me.loadNJT2DataFile();
			 
			 //create the beans to wire
			me.configure();
			
			 // start simulation - publish and connect
			me.startSims();
		
		} catch (Exception e) {
			LogManager.getLogger(SIMCOMM.class.getName()).fatal("Unexpected Exception: " + e.getMessage(), e);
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

		NJT2COMMConfig njt2COMMConfig = njt2Config.getNJTCOMMConfig(0);

		// COMM sim client
		commPrinter = new SimPrinter();
		commPrinter.setName(SimPrinter.class.getName() + ".SIM_COMM_RCV");
		commClient.setName("COMM Client Simulator");
		commClient.setUrl(njt2COMMConfig.getCOMMConnection().getUrl());
		commClient.setPort(njt2COMMConfig.getCOMMConnection().getPort());
		commClient.setIOStreamFormatter(new NJT2InStreamFormatter());
		commClient.setMessageListener(commPrinter);
	}
	
	private void startSims(){
		
		commClient.connect();
		@SuppressWarnings("resource")
		Scanner sc = new Scanner(System.in);
		while (true) {
			System.out.println("Press enter to terminate COMM connection (CTL-C to exit)");
			@SuppressWarnings("unused")
			String s = sc.nextLine();
			terminate();
			System.out.println("Press enter to reconnect COMM (CTL-C to exit)");
			s = sc.nextLine();
			reconnect();
		}
	}
	/*
	private void startSimsOld(){
		
		commClient.connect();
		DataInputStream stdIn = new DataInputStream(System.in);
		while (true) {
			System.out.println("Press enter to terminate COMM connection (CTL-C to exit)");
			try {
				String s = stdIn.readLine();
				terminate();
				System.out.println("Press enter to reconnect COMM (CTL-C to exit)");
				s = stdIn.readLine();
				reconnect();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	*/
	
	private void terminate() {
		commClient.terminate();
		getLogger().info("COMM Client connection terminated");
	}
	
	private void reconnect() {
		commClient.connect();
		getLogger().info("COMM Client reconnect attempted");
	}
	
	private static void abend(String s) {

		System.out.println(s);
		System.out.println(USAGE);
		System.exit(1);
	}

	public File getDataFile() {
		return dataFile;
	}

	public void setDataFile(File dataFile) {
		this.dataFile = dataFile;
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
