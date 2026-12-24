/*
 * Created on Oct 29, 2003
 * Manually modified Apr 13, 2015 P Argenio
 * -- Get the territory
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 *
 * 04/24/2017 BB  SPR-U565 Minor changes for Java 1.8
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.cctip;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;


import org.apache.logging.log4j.core.config.Configurator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.config.Connections;
import com.amtrak.config.Group;
import com.amtrak.util.JAXBXMLSource;

/**
 * @author jhoffmann
 *
 * Manages the connection information in the Connection 
 * configuration file.
 */
public class ConnectionConfigurationManager {
	
	public static final transient int WAIT = 60 * 1000;
	
	Logger logger = LogManager.getLogger(this.getClass().getName());
	File configFile = null;
	String groupName = null;
	Connections connection = null;
	Group group = null;
	String territory = null;

	/**
	 * Constructor - requires the File class for the configuration 
	 * file.
	 */
	public ConnectionConfigurationManager(File theConfigFile) {
		super();
		configFile = theConfigFile;
	}
	
	
	private void doWait() {
		try {
			Thread.sleep(WAIT);
		} catch (InterruptedException ie) {}
	}
	
	
	/**
	 * Loads the file into the Configuration class.  Only returns
	 * when the file is successfully read.
	 *
	 */
	private void loadFile() {
		
		for (;;) {
			
			if (!configFile.exists()) {
				logger.info(configFile.getPath() + " does not exist.  Waiting until it does.");
				while (!configFile.exists()) {
					doWait();
				}
			}
			
			
			try {
				BufferedInputStream i = new BufferedInputStream(new FileInputStream(configFile));
				JAXBXMLSource xmls = new JAXBXMLSource(Connections.class, i);
				connection = (Connections) xmls.getXmlBean();
				try {
					i.close();
				} catch (IOException ioe) {
					logger.error("Unable to close PSCC.xml", ioe);
				}
				return;

			} catch (FileNotFoundException e) {
				logger.error("Unable to open " + configFile.getName() + ": " + e.getMessage(), e);

			} catch (ClassNotFoundException e) {
					logger.error("Unable to create PSCCConfiguration object: " + e.getMessage(), e);

			} catch (javax.xml.bind.JAXBException e) {
				logger.error("Unable to parse " + configFile.getName() + ": " + e.getMessage(), e);

			} catch (Exception e) {
				logger.error("Exception occurred while parsing " + 
								   configFile.getName() + ": "  + e.getMessage(), e);
			}
				
			doWait();
			
		}


	}
	
	/**
	 * Loads the connection information based upon the current host's name.
	 * Will not return until the connection information is found - if it is
	 * not found, will continue retrying every minute until it is.
	 *
	 */
	public void loadByHost() {
		
		boolean logged = false;
		// get the host
		String hostName = "Unknow host";
		try {
			hostName = InetAddress.getLocalHost().getHostName();
			logger.info("Getting connection information for host " + hostName);
		} catch (UnknownHostException e) {
			logger.error("Unable to determine host name", e);
		}
		
		for (;;) {
			
			// load the connection informations
			loadFile();
			
			String groupName = null;
			for (int i=0; i<connection.getHost().length; i++) {
				if (hostName.equalsIgnoreCase(connection.getHost()[i].getHostName())) {
					groupName = connection.getHost()[i].getGroupName();
					break;
				}
				
			}
			
			if (groupName != null) {
				for (int i=0; i<connection.getGroup().length; i++) {
					if (groupName.equalsIgnoreCase(connection.getGroup()[i].getGroupName())) {
						logger.info("Connection info found for " + hostName);
						group = connection.getGroup()[i];
						territory = connection.getGroup()[i].getTerritory();
						return;
					}
				}
				
				if (!logged) {
					logger.info("Group " + groupName + " required by host " + hostName +
								" not specified in " + configFile.getPath() +
								", waiting");
				}
			} else {
				// group is null, so host was not found
				if (!logged) {
					logger.info("Host " + hostName + " not specified in " +
								configFile.getPath() + ", waiting");
				}
			}
			
			
			// not found, wait and try again
			doWait();
			logged = true;
		
		}
	}
	
	/**
	 * Loads the connection information based upon the group name (typically ("Production", 
	 * "QA", "Development", but any are allowed.  Will not return until the connection name
	 * is specified - if it isn't, will keep retrying every minute until it is successfully 
	 * loaded.
	 * @param groupName - the group name.
	 */
	public void loadByGroup(String groupName) {
		boolean logged = false;
		
		for (;;) {
			
			// load the connection informations
			loadFile();
			
			if (groupName != null) {
				for (int i=0; i<connection.getGroup().length; i++) {
					if (groupName.equalsIgnoreCase(connection.getGroup()[i].getGroupName())) {
						group = connection.getGroup()[i];
						return;
					}
				}
				
				if (!logged) {
					logger.info("Group " + groupName  +
								" not specified in " + configFile.getPath() +
								", waiting");
				}
			} else {
				throw new IllegalArgumentException("Parameter groupName must not be null");

			}
			
			
			// not found, wait and try again
			doWait();
			logged = true;
		
		}
	}
	

	public static void main(String[] args) {
		
                // Remove this configurator for Log4j2. This main function is 
                // not used currently. Revisit if the ConnectionConfigurationManager
                // class is used as an entry point.
		// configure log4J
		//BasicConfigurator.configure();
		
		// get the config file
		if (args.length < 1) {
			System.out.println("No configuration file specified, stopping");
		}
		
		try {
			File f = new File(args[0]);
			
			ConnectionConfigurationManager me = new ConnectionConfigurationManager(f);
			
			if (args.length > 1) {
				System.out.println("Loading group " + args[1]);
				me.loadByGroup(args[1]);				
				System.out.println("Load successful");
			} else {
				System.out.println("Loading by my host name");
				me.loadByHost();
				System.out.println("Load successful");
			}
			
		} catch (Exception e) {
			System.out.println("Unexpected exception thrown: " + e.getMessage());
			e.printStackTrace();
		}
	}
	
	
	/**
	 * Gets the group.
	 * @return - the group.
	 */
	public Group getGroup() {
		return group;
	}

        public String getTerritory() {
                return territory;
        }

}
