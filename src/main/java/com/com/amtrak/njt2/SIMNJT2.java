/**
 * 
 *  08/22/2017 BB/RP SPR-U598 New file for unit testing receiving data from NJT
 *  12/20/2017 BB SPR-U592 Add another sleep for Timeout testing.
 *  01/11/2022 BB  UN-2495 update to log4j2
 *
 *  
 *  Uses test data in file with given names.  The directory is an input parameter.  
 *  Messages will be sent only if these files are present, in a loop that re-executes every 30 seconds
 *     DeviceStatus file name NJT2TestDeviceStatus.xml
 *     Train Status file name NJT2TestTrainStatus.xml
 *     
 */
package com.amtrak.njt2;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.BufferedInputStream;
//import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.StringWriter;
import java.util.Calendar;
import java.util.Scanner;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.ConfigurationSource;
import org.apache.logging.log4j.core.config.Configurator;

import com.amtrak.cctip.CCTIPConnectionMonitor;
import com.amtrak.config.UrlPort;
import com.amtrak.njt2msgs.DeviceStatus;
import com.amtrak.njt2msgs.TrainStatus;
import com.amtrak.njt2msgs.TestDataFile;
//import com.amtrak.njt2msgs.impl.TestDataFileImpl;
//import com.amtrak.njtmsgs.impl.TrainStatusImpl;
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
public class SIMNJT2 {

	public final static transient java.lang.String USAGE =
		"Usage:  SIMNJT2	 <config dir>  <test data file directory>";
	public static final transient int WAIT = 60 * 1000;
	private java.io.File configDirectory = null;
	private java.io.File testDataDirectory = null;
	private UrlPort loggingURL;
	private NJT2Config njt2Config = null;
	//private TestDataFile testData;
	private DeviceStatus deviceStatus;
	private TrainStatus trainStatus;
	private String xmlToSend = new String();
	private enum type {
		DEVICE,
		TRAIN,
		DEVICE2
	}
	private String deviceFileName = "NJT2TestDeviceStatus.xml";
	private String deviceFileName2 = "NJT2TestDeviceStatus2.xml";
	private String trainFileName = "NJT2TestTrainStatus.xml";
	
	
	private NJT2OutStreamFormatter njtOutStreamFormatter = null;
	
	private SimNJT2Server njt2Server = new SimNJT2Server();
	

	private SimPrinter njt2Printer = null;	//TODO change
	private static SIMNJT2 me = null;
    public class NJT2LinkListener implements PropertyChangeListener {

		public NJT2LinkListener() {
		    super();
		}

/* (non-Javadoc)
 * @see java.beans.PropertyChangeListener#propertyChange(java.beans.PropertyChangeEvent)
 */
		public void propertyChange(PropertyChangeEvent evt) {
		    
			String msg = "SIMNJT2: NJT2Router Link Listener " + evt.getPropertyName() + " " + evt.getNewValue();
			System.out.println(msg);
			getLogger().info(msg);
		    if ((evt.getPropertyName()==CCTIPConnectionMonitor.CONNECTED_PROPERTY)) {
		        
		    } else if ((evt.getPropertyName()==CCTIPConnectionMonitor.LINK_DOWN_PROPERTY)) {
//		        if (njt != null) {
//		            njt.cctipLinkDown();
//		        }
		    }
		}
     }
    private SIMNJT2() {
    	super();
    }

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		// first, create me.

		SIMNJT2.me = new SIMNJT2();
		
		// args[0] is the config directory.

		try {

			// get the directory with configuration files.
			File configDir = new File(args[0]);
			if (!configDir.exists() || !configDir.isDirectory()) {
				abend(args[0] + " is not a directory");
			}
			me.setConfigDirectory(configDir);

			// get the directory with configuration files.
			File testDataDir = new File(args[1]);
			if (!testDataDir.exists() || !testDataDir.isDirectory()) {
				abend(args[1] + " is not a directory");
			}
			me.setTestDataDirectory(testDataDir);

			// get the output data directory
//			File dataFile = new File(args[1]);
//			me.setDataFile(dataFile);
			
			// configure log4j
			// Replace DOMConfigurator class for Log4j 2
            String log4jFilePath = configDir + File.separator + "njt2sim_log4j.xml";
            ConfigurationSource source = new ConfigurationSource( new FileInputStream(log4jFilePath));
            Configurator.initialize(null,source);

			// configure JAXB
			com.amtrak.util.XMLUtility.setJAXBProviderSun();

			// Log what's happening
			Logger l = LogManager.getLogger(SIMNJT2.class.getName());
			l.info("NJT2 Server Simulator started");

			// read the configuration files
			me.readConfigs();
			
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
			LogManager.getLogger(SIMNJT2.class.getName()).fatal("Unexpected Exception: " + e.getMessage(), e);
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

		new NJT2CCTIPStreamFormatter();
		njtOutStreamFormatter = new NJT2OutStreamFormatter();
		njtOutStreamFormatter.setName("SIMNJT2");
				
		njt2Printer = new SimPrinter();
		njt2Printer.setName(SimPrinter.class.getName() + ".SIMNJT2_RCV");
		njt2Server.setName("SIMNJT2");
		njt2Server.allowAllClients();
		njt2Server.setIOStreamFormatter(njtOutStreamFormatter);
		// uses the first port for messages inbound from NJT
		njt2Server.setPort(njt2Config.getNJTCOMMConfig(0).getNJTConnection().getPort());
		njt2Server.setMessageListener(njt2Printer);
		//njt2Printer.setMessageListener();
		njt2Server.addPropertyChangeListener(new NJT2LinkListener());
		
//		NJT2COMMConfig njt2COMMConfig = njt2Config.getNJTCOMMConfig(0);
/*
		getCOMMInterface().setName("COMM Outbound (" + getNJT2COMMConfig().getName() + ")"); 
		getCOMMInterface().setPort(getNJT2COMMConfig().getCOMMConnection().getPort());
		getCOMMInterface().setQueueWhileDown(false);
		getCOMMInterface().allowAllClients();
		getCOMMInterface().setIOStreamFormatter(njt2OutStreamFormatter);  // Do I need to worry about the includeLength value?
		getCOMMInterface().addPropertyChangeListener(new COMMLinkListener());
		commConnectionMonitor = new ConnectionMonitor(getCOMMInterface());
*/
	
	}
	
	private void loadTestData(type loadType) {
		File directory = getTestDataDirectory();
		
		getLogger().debug("Reading test data file in " + directory.getPath());
		
				
		com.amtrak.njt2msgs.impl.ObjectFactory factory = new com.amtrak.njt2msgs.impl.ObjectFactory();
		com.amtrak.njt2msgs.impl.InitConnectionImpl initMsg = factory.createInitConnection();
		initMsg.setOrigin("Amtrak");
		initMsg.setSeqNo(1);
		initMsg.setTime(Calendar.getInstance());
		BufferedInputStream is = null;
		File f = null;
		String fname = "";

		try {
			JAXBContext context = JAXBContext.newInstance("com.amtrak.njt2msgs.impl");
			Unmarshaller jaxbUnmarshaller = context.createUnmarshaller();
			switch (loadType) {
				case DEVICE: 
					deviceStatus = null;
					f = new File(directory, deviceFileName);
					fname = deviceFileName;
					if (f.exists()) {
						is = new BufferedInputStream(new FileInputStream(f));
						deviceStatus = (DeviceStatus) jaxbUnmarshaller.unmarshal(is);
						if (deviceStatus != null) getLogger().info("Successfully unmarshalled test data file " + f.getAbsolutePath());
					} else {
						getLogger().info("Missing DeviceStatus xml test data file " + f.getAbsolutePath());
					}
					break;
				case DEVICE2: 
					deviceStatus = null;
					f = new File(directory, deviceFileName2);
					fname = deviceFileName;
					if (f.exists()) {
						is = new BufferedInputStream(new FileInputStream(f));
						deviceStatus = (DeviceStatus) jaxbUnmarshaller.unmarshal(is);
						if (deviceStatus != null) getLogger().info("Successfully unmarshalled test data file " + f.getAbsolutePath());
					} else {
						getLogger().info("Missing DeviceStatus xml test data file " + f.getAbsolutePath());
					}
					break;
				case TRAIN:
					trainStatus = null;
					f = new File(directory, trainFileName);
					fname = trainFileName;
					if (f.exists()) {
						is = new BufferedInputStream(new FileInputStream(f));
						trainStatus = (TrainStatus) jaxbUnmarshaller.unmarshal(is);
						if (trainStatus != null) getLogger().info("Successfully unmarshalled test data file " + f.getAbsolutePath());
					} else {
						getLogger().info("Missing TrainStatus xml test data file " + f.getAbsolutePath());
					}
					break;
				default: 
					getLogger().fatal("Unknown type to load");
					break;
				}
			try {
				if (is != null) is.close();
			} catch (IOException ioe) {
				getLogger().error("Unable to close " + fname, ioe);
			}
			return;

		} catch (FileNotFoundException e) {
			getLogger().error("Unable to open " + f.getName() + ": " + e.getMessage(), e);
		} catch (javax.xml.bind.JAXBException e) {
			getLogger().error("Unable to parse " + f.getName() + ": " + e.getMessage(), e);
		} catch (Exception e) {
			getLogger().error("Exception occurred while parsing " + f.getName() + ": "  + e.getMessage(), e);
		}
	}

	private void processTestData(Object o) {
		if (njt2Server.getConnected()) {
			JAXBContext context;
			if (o != null) {
				try {
					context = JAXBContext.newInstance("com.amtrak.njt2msgs.impl");
					Marshaller jaxbMarshaller = context.createMarshaller();
					StringWriter sw = new StringWriter();
					jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
					if (o instanceof TrainStatus) {
						jaxbMarshaller.marshal((TrainStatus) o, sw);
						xmlToSend = sw.toString();
					} else if (o instanceof DeviceStatus) {
						jaxbMarshaller.marshal((DeviceStatus) o, sw);
						xmlToSend = sw.toString();
					}
					njt2Server.sendMessage(xmlToSend);
					getLogger().info("Sent xml /n" + xmlToSend);
				} catch (JAXBException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		}
		return;
	}
	
	private void startSims(){
		njt2Server.publish();
		// writeSocket = njt2Server.getConnectionSocket();
		try {
			while (true) {
				loadTestData(type.DEVICE);
				Thread.sleep(5000);
				if (deviceStatus != null) processTestData(deviceStatus);
				Thread.sleep(5000);
				loadTestData(type.TRAIN);
				if (trainStatus != null) processTestData(trainStatus);
				Thread.sleep(3000);
				loadTestData(type.DEVICE2);
				Thread.sleep(5000);
				if (deviceStatus != null) processTestData(deviceStatus);
				Thread.sleep(50000);
			}
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	private void testResets() {
		@SuppressWarnings("resource")
		Scanner sc = new Scanner(System.in);
		while (true) {
			System.out.println("Press enter to execute terminate/publish sequence (CTL-C to exit)");
			@SuppressWarnings("unused")
			String s = sc.nextLine();
			terminatePublish();
		}
	}
		
/*
	private void testResetsOld() {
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
*/		
	private void terminatePublish() {
		try {
			njt2Server.terminate();
			getLogger().info("NJT2 Server connection terminated");
			Thread.sleep(5000);
			njt2Server.publish();
			getLogger().info("NJT2 Server published");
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
	public java.io.File getTestDataDirectory() {
		return testDataDirectory;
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

	public void setTestDataDirectory(java.io.File newTestDataDirectory) {
		testDataDirectory = newTestDataDirectory;
	}
}
