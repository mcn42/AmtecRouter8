/**
 * 
 * 04/24/2017 BB SPR-U565 Minor changes for JAXB 2.0
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.njt2;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Iterator;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.config.Connections;
import com.amtrak.config.NJT2Config;
import com.amtrak.config.NJT2COMMConfig.Interlocking;
import com.amtrak.config.NJT2Config.NJTCOMMConfig;
import com.amtrak.util.JAXBXMLSource;


/**
 * @author Ron Ploeg
 *
 */
public class NJT2ConfigurationManager {
	public static final transient int WAIT = 60 * 1000;
	
	Logger logger = LogManager.getLogger(this.getClass().getName());
	File configFile = null;
	String configName = null;
	Connections configs = null;
	NJT2Config njt2Config = null;

	/**
	 * Constructor - requires the File class for the configuration 
	 * file.
	 */
	public NJT2ConfigurationManager(File theConfigFile) {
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
				configs = (Connections) xmls.getXmlBean();
				try {
					i.close();
				} catch (IOException ioe) {
					logger.error("Unable to close " + configFile.getName(), ioe);
				}
				return;

			} catch (FileNotFoundException e) {
				logger.error("Unable to open " + configFile.getName() + ": " + e.getMessage(), e);

			} catch (ClassNotFoundException e) {
					logger.error("Unable to create NJT2Configurations object: " + e.getMessage(), e);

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
		String hostName = "Unknown host";
		try {
			hostName = InetAddress.getLocalHost().getHostName();
			logger.debug("Getting connection information for host " + hostName);
		} catch (UnknownHostException e) {
			logger.error("Unable to determine host name", e);
		}
		
		for (;;) {
			
			// load the config informations
			loadFile();
			
			configName = null;
			for (int i=0; i<configs.getNJT2Configurations().getHost().length; i++) {
				if (hostName.equalsIgnoreCase(configs.getNJT2Configurations().getHost()[i].getHostName())) {
					configName = configs.getNJT2Configurations().getHost()[i].getNJT2ConfigName();
					break;
				}
				
			}
			
			if (configName != null) {
				for (int i=0; i<configs.getNJT2Configurations().getNJT2Config().length; i++) {
					if (configName.equalsIgnoreCase(configs.getNJT2Configurations().getNJT2Config()[i].getConfigName())) {
						logger.debug("Connection info found for " + hostName);
						njt2Config = configs.getNJT2Configurations().getNJT2Config()[i];
						return;
					}
				}
				
				if (!logged) {
					logger.info("Configuration " + configName + " required by host " + hostName +
								" not specified in " + configFile.getPath() +
								", waiting");
				}
			} else {
				// config name is null, so host was not found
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
	public void loadByConfigName(String configName) {
		boolean logged = false;
		
		for (;;) {
			
			// load the connection informations
			loadFile();
			
			if (configName != null) {
				for (int i=0; i<configs.getNJT2Configurations().getNJT2Config().length; i++) {
					if (configName.equalsIgnoreCase(configs.getNJT2Configurations().getNJT2Config()[i].getConfigName())) {
						njt2Config = configs.getNJT2Configurations().getNJT2Config()[i];
						return;
					}
				}
				
				if (!logged) {
					logger.info("Group " + configName  +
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
		
                // This main is not used. Removing the log4j configurator
                // Revisit this if this class is ever used as an entry point.
		// configure log4J
		//BasicConfigurator.configure();
		
		// get the config file
		if (args.length < 1) {
			System.out.println("No configuration file specified, stopping");
		}
		
		try {
			File f = new File(args[0]);
			
			NJT2ConfigurationManager me = new NJT2ConfigurationManager(f);
			
			if (args.length > 1) {
				System.out.println("Loading configuration " + args[1]);
				me.loadByConfigName(args[1]);				
				System.out.println("Load successful");
			} else {
				System.out.println("Loading by my host name");
				me.loadByHost();
				System.out.println("Load successful");
			}
			System.out.println("Loaded Configuration " + me.getNJT2Config().getConfigName());
			System.out.println(" GIP connection " + me.getNJT2Config().getGIPConnection().getUrl() + ":" + me.getNJT2Config().getGIPConnection().getPort());
			for (int j=0; j<me.getNJT2Config().getNJTCOMMConfigLength(); j++) {
				NJTCOMMConfig config = me.getNJT2Config().getNJTCOMMConfig()[j];
				System.out.println("  NJT-COMM Configuration " + config.getName());
				System.out.println("    NJT  connection " + config.getNJTConnection().getUrl() + ":" + config.getNJTConnection().getPort());
				System.out.println("    COMM connection" + config.getCOMMConnection().getUrl() + ":" + config.getCOMMConnection().getPort());
                Iterator k = config.getInterlocking().iterator();
                while (k.hasNext()) {
                	Interlocking intlg = (Interlocking)k.next();
    				//System.out.println(k.next().getClass().getName());
					System.out.println("    Interlocking " + intlg.getName());
                }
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
	public NJT2Config getNJT2Config() {
		return njt2Config;
	}

}
