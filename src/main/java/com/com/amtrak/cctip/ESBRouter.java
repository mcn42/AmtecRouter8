package com.amtrak.cctip;

/*
 * 07/28/2017 Ron P/BB SPR-U587 rename Queue "Arrow" to "ArrowServerMaintenance" for clarity
 * 08/01/2017 BB       SPR-U594 add ConnectionsFileListener class to monitor Connections.xml and
 *                              update connection info.
 * 10/10/2017 BB       SPR-U612 Load NYP trains only for PSCC territory.
 * 01/11/2022 BB       UN-2495 update to log4j2
 */

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Calendar;
import java.util.Iterator;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.beans.RRCompanyFilter;
import com.amtrak.beans.RRCompanyTrains;
import com.amtrak.config.ArrowConfiguration;
import com.amtrak.config.ArrowConfiguration.ScheduledOutage;
import com.amtrak.config.ArrowConnection;
import com.amtrak.config.PSCCConfiguration;
import com.amtrak.config.PSCCConnection;
import com.amtrak.esb.ConsistRequestController;
import com.amtrak.esb.LoadNYPTrains;
import com.amtrak.esb.NYPTrainsFilter;
import com.amtrak.esb.OSRequestFormatter;
import com.amtrak.esb.OSResponseConverter;
import com.amtrak.esb.OSUpdateController;
import com.amtrak.esb.TrainInfoRQFormatter;
import com.amtrak.esb.TrainInfoRSConverter;
import com.amtrak.esb.TrainManifestRQFormatter;
import com.amtrak.esb.TrainManifestRSConverter;
import com.amtrak.esb.XAAPIServerMaintenance;
import com.amtrak.messagebean.beans.ClassFilter;
import com.amtrak.messagebean.beans.Fork;
import com.amtrak.messagebean.beans.Log4JPrinter;
import com.amtrak.messagebean.beans.MessageQueue;
import com.amtrak.messagebean.beans.Multicaster;
import com.amtrak.messagebean.beans.SimpleTCPServerConnection;
import com.amtrak.messages.OSUpdate;
import com.amtrak.messages.TrainInfoRequest;
import com.amtrak.util.FileEvent;
import com.amtrak.util.FileEventListener;
import com.amtrak.util.FileWatchdog;
import com.amtrak.util.JAXBXMLSource;
import com.amtrak.util.RegExFileFilter;
import com.amtrak.util.ScheduledDirectoryCleanup;
import com.amtrak.util.ScheduledDirectoryZip;
import com.amtrak.util.Utils;
/**
 * June 16, 2017
 * This router replaces the ATSRouter to handle transactions with Arrow (aka ATS or ATA). 
 * TCP/IP socket connections have been replaced with state-less SOAP transactions across 
 * the ESB (Enterprise Services Bus)
 * @author: 
 */
public class ESBRouter {
    // PSCCConfigFileListener

    /**
     * @author jhoffmann
     *
     * Listener to handle changes to the Arrow configuration file.
     */
    public class ArrowConfigFileListener extends Object implements FileEventListener {

        /**
         * 
         */
        public ArrowConfigFileListener() {
            super();
        }

        /**
         * Handle a file change event.
         * @see com.amtrak.util.FileEventListener#fileChanged(com.amtrak.util.FileEvent)
         */
        public void fileChanged(FileEvent event) {
            if (event.getChangeType() == FileEvent.FILE_MODIFIED) {
                ArrowConfiguration newConfig = readArrowConfig(event.getFile());
                if (newConfig != null) {
                    arrowConfiguration = newConfig;
                    arrowOSRequestFormatter.setConfiguration(arrowConfiguration);
                    arrowOSResponseConverter.setConfiguration(arrowConfiguration);
                    // the biggy - the controller
                    if (isArrowOSEnabled()) {
                        arrowOSUpdateController.setConfiguration(arrowConfiguration);
                    }

                    arrowConsistRequestFormatter.setConfig(arrowConfiguration);
                    arrowConsistResponseFormatter.setConfiguration(arrowConfiguration,
                            territory);
                    arrowCrewRequestFormatter.setConfig(arrowConfiguration);
                    arrowCrewResponseFormatter.setConfiguration(arrowConfiguration,
                            territory);

                    if (isArrowConsistEnabled() || isArrowCrewEnabled()) {
                        consistRequestController.setArrowConsistConfig(
                            arrowConfiguration,
                            arrowConsistConnection,
                            territory);
                        consistRequestController.setArrowCrewConfig(
                                arrowConfiguration,
                                arrowCrewConnection,
                                territory);
                        //consistRequestController.setLmsConfig(lmsConfiguration);
                    }

                    getLogger().info("Updated Arrow configuration");
                }
            }
        } // filechanged

    } //ArrowConfigFileListener


    /**
     * @author jhoffmann
     *
     * Listener to handle changes to the PSCCConfig file.
     */
    public class PSCCConfigFileListener extends Object implements FileEventListener {

        /**
         * 
         */
        public PSCCConfigFileListener() {
            super();
        }

        /**
         * Handle a file change event.
         * @see com.amtrak.util.FileEventListener#fileChanged(com.amtrak.util.FileEvent)
         */
        public void fileChanged(FileEvent event) {
            if (event.getChangeType() == FileEvent.FILE_MODIFIED) {
                PSCCConfiguration newConfig = readPSCCConfig(event.getFile());
                if (newConfig != null) {
                    psccConfiguration = newConfig;
                    if (trainInfoRqFormatter != null) {
                        trainInfoRqFormatter.setPSCCConfig(psccConfiguration);
                    }
                    getLogger().info("Updated PSCC configuration");
                }
            }
        } // file changed.
    }

    /**
     * @author Bill Bock
     *
     * Listener to handle changes to the Connections.xml file.
     */
    public class ConnectionsFileListener extends Object implements FileEventListener {

        /**
         * 
         */
        public ConnectionsFileListener() {
            super();
        }

        /**
         * Handle a file change event.
         * @see com.amtrak.util.FileEventListener#fileChanged(com.amtrak.util.FileEvent)
         */
        public void fileChanged(FileEvent event) {
 
            if (event.getChangeType() == FileEvent.FILE_MODIFIED) {
 
                File directory = getConfigDirectory();
                File f = new File(directory, "Connections.xml");
                mgr = new ConnectionConfigurationManager(f);

                mgr.loadByGroup(connectionGroup);
                arrowOSConnection = mgr.getGroup().getArrowOSConnection();
                arrowConsistConnection = mgr.getGroup().getArrowConsistConnection();
                arrowCrewConnection = mgr.getGroup().getArrowCrewConnection();
                
                psccConnection = mgr.getGroup().getPSCCConnection();
                territory = mgr.getGroup().getTerritory();
                
                setArrowConsistEnabled(mgr.getGroup().isArrowConsist());
                setArrowOSEnabled(mgr.getGroup().isArrowOS());
                setArrowCrewEnabled(mgr.getGroup().isArrowCrew());
          
                if (isArrowOSEnabled()) {
                    
                    arrowOSUpdateController.setConfiguration(arrowConfiguration);
                    arrowOSUpdateController.setArrowConnection(arrowOSConnection);
                }
                //arrowOSUpdateController.resetConnections();
                
                if (isArrowConsistEnabled() || isArrowCrewEnabled()) {
                    consistRequestController.setArrowConsistConfig(
                        arrowConfiguration,
                        arrowConsistConnection,
                        territory);
                    consistRequestController.setArrowCrewConfig(
                            arrowConfiguration,
                            arrowCrewConnection,
                            territory);
                }
              	getLogger().info("Updated Connections information.");

            }
        } // file changed.
    }

    public static final transient String ARROW_CONFIG_FNAME = "arrow.xml";


//    public static final transient String LMS_CONFIG_FNAME = "lms.xml";
    public static final transient String PSCC_CONFIG_FNAME = "pscc.xml";

    public final static transient java.lang.String USAGE =
        //"Usage:  ATSSOAPRouter <config dir> <log dir> <connection group> [No]Arrow [No]LMS";
        "Usage:  ATSSOAPRouter <config dir> <connection group> [No]Arrow [No]LMS";

    private ArrowConfiguration arrowConfiguration = null;
    private ArrowConnection arrowOSConnection = null;
    private ArrowConnection arrowConsistConnection = null;
    private ArrowConnection arrowCrewConnection = null;
    
    private TrainInfoRQFormatter arrowConsistRequestFormatter = null;
    private TrainInfoRSConverter arrowConsistResponseFormatter = null;
    private TrainManifestRQFormatter arrowCrewRequestFormatter = null;
    private TrainManifestRSConverter arrowCrewResponseFormatter = null;
    
    private boolean arrowOSEnabled = false;
    private boolean arrowConsistEnabled = false;
    private boolean arrowCrewEnabled = false;
    
    private OSRequestFormatter arrowOSRequestFormatter = null;
    private OSResponseConverter arrowOSResponseConverter = null;
    private OSUpdateController arrowOSUpdateController = null;
    private FileWatchdog arrowWatchdog;
    
    private ATSConsistResponseFormatter atsConsistResponseFormatter = null;
    private CCTIPStreamFormatter cctipInputStreamFormatter = null;
    private Log4JPrinter cctipReplyPrinter = null;
    private Log4JPrinter cctipRequestPrinter = null;
    private SimpleTCPServerConnection cctipRouterConnection = null;
    private java.io.File configDirectory = null;
    private ConsistRequestController consistRequestController = null;
    
    private String connectionGroup = null;
    private String territory = "";
    
    private LoadNYPTrains nypTrainLoader = null;

    private Multicaster multicaster = null;
    private ClassFilter osUpdateFilter = null;
    private OSUpdateFormatter osUpdateFormatter = null;
    private MessageQueue printerMessageQueue = null;
    private PSCCConfiguration psccConfiguration = null;
    private PSCCConnection psccConnection = null;
    private FileWatchdog psccWatchdog;
    private XAAPIServerMaintenance arrowMessageQueue = null;
    private Fork arrowFork = null;

    private RRCompanyFilter osUpdateRRCoFilter = null;
    private RRCompanyFilter consistRRCoFilter = null;

    private ClassFilter trainInfoRqFilter = null;
    private TrainInfoRequestFormatter trainInfoRqFormatter = null;
    
    private FileWatchdog ConnectionsWatchdog;
    private ConnectionConfigurationManager mgr;
    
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
     * Starts the application.
     * @param args an array of command-line arguments
     */
    public static void main(java.lang.String[] args) {
        // Insert code to start the application here.

        // first, create me.
        try {

            ESBRouter me = new ESBRouter();

            // args[0] is the config directory.
            // args[1] is the console hostname (
            // args[2,,] are flags
            if (args.length < 2) {
                abend("Missing parameters in run command");
            }

            int connectionGroupIndex = 1;
            if (args.length == 3) {
                // old run command
                //   arg[1] - the data directory, is no longer used, connection group is arg[2]
                connectionGroupIndex = 2;
            }

            try {

                // get the directory with configuration files (args[0].
                File configDir = new File(args[0]);
                if (!configDir.exists() || !configDir.isDirectory()) {
                    abend(args[0] + " is not a directory");
                }
                me.setConfigDirectory(configDir);

                // get the connection group (args[1])
                me.setConnectionGroup(args[connectionGroupIndex]);

                // configure log4j
                // UN-4565 Set log4j config as startup property

                // configure JAXB
                com.amtrak.util.XMLUtility.setJAXBProviderSun();

                // Log what's happening
                Logger l = LogManager.getLogger(ESBRouter.class.getName());
                l.info("ESBRouter starting...");

                l.info("Java Version: " + System.getProperty("java.version","?"));
                l.info("Classpath   : " + System.getProperty("java.class.path", "?"));

                // read the configuration files
                me.doReadConfigs();
                

                if (me.isArrowOSEnabled()) {
                    l.info("Will send OS times to ESB/Arrow via updateTrainStatus service");
                }
                if (me.isArrowConsistEnabled()) {
                    l.info("Will read consist from ESB/Arrow trainInfoV2 service");
                }
                if (me.isArrowCrewEnabled()) {
                    l.info("Will read crew from ESB trainManifest service");
                }

                // create the beans to wire
                me.doCreateBeans();

                // wire the connections
                me.doWireConnections();

                // schedule tasks that should occur regularly
                //me.doScheduleTasks();

                // read the file
                me.doStartInterface();

            } catch (Exception e) {
                LogManager.getLogger(ESBRouter.class.getName()).fatal(
                    "Unexpected Exception: " + e.getMessage(),
                    e);
                System.exit(1);
            }

        } catch (Exception e) {
            System.out.println("Exception in main caught: " + e.getMessage());
            e.printStackTrace();
        }

    }
    /**
     * ReadCCTipOutput constructor comment.
     */
    public ESBRouter() {
        super();
    }
    /**
     * Creates the beans
     */
    public void doCreateBeans() {

        Logger l = getLogger();
        l.debug("Creating and configuring beans");

        // create the listener
        cctipInputStreamFormatter = new CCTIPStreamFormatter();
        cctipInputStreamFormatter.setIncludeLength(false);

        // create the file printer beans
        cctipRequestPrinter = new Log4JPrinter();
        cctipRequestPrinter.setMessageHeaderIncluded(true);
        cctipRequestPrinter.setName(Log4JPrinter.class.getName() + ".cctipRequestPrinter");

        cctipReplyPrinter = new Log4JPrinter();
        cctipReplyPrinter.setMessageHeaderIncluded(true);
        cctipReplyPrinter.setName(Log4JPrinter.class.getName() + ".cctipReplyPrinter");

        printerMessageQueue = new MessageQueue();
        printerMessageQueue.setQueueName("Printer");
        printerMessageQueue.setState(MessageQueue.PROCESS);

        // if the file to read from is null, we're getting the info from TCP/IP.
        cctipRouterConnection = new SimpleTCPServerConnection();
        cctipRouterConnection.setName("CCTIPInterface");
        cctipRouterConnection.setQueueWhileDown(false);
        cctipRouterConnection.setIOStreamFormatter(cctipInputStreamFormatter);
        cctipRouterConnection.setPort(psccConnection.getATSGatewayPort());

        // create a multicaster and add appropriate stuff to that
        multicaster = new Multicaster();
        
        arrowMessageQueue = new XAAPIServerMaintenance();
        arrowMessageQueue.setQueueName("ArrowServerMaintenance");
        doLoadOutages(arrowMessageQueue, arrowConfiguration);
        
        arrowFork = new Fork();

        arrowOSRequestFormatter = new OSRequestFormatter(territory);
        arrowOSRequestFormatter.setConfiguration(arrowConfiguration);

        arrowOSResponseConverter = new OSResponseConverter();
        arrowOSResponseConverter.setConfiguration(arrowConfiguration);

        osUpdateFormatter = new OSUpdateFormatter();

        osUpdateFilter = new ClassFilter(OSUpdate.class);

        // the biggy - the controller
        if (isArrowOSEnabled()) {
            
            if(territory.equals("PSCC")) {
                NYPTrainsFilter nypTrainFilter = new NYPTrainsFilter();
                nypTrainLoader = new LoadNYPTrains(getConfigDirectory(), nypTrainFilter, 0, 30);
                nypTrainLoader.schedule();
                arrowOSUpdateController = new OSUpdateController(nypTrainFilter, this.territory);
            } else {
                arrowOSUpdateController = new OSUpdateController(this.territory);
            }
            arrowOSUpdateController.setConfiguration(arrowConfiguration);
            arrowOSUpdateController.setArrowConnection(arrowOSConnection);
        }

        arrowConsistRequestFormatter = new TrainInfoRQFormatter();
        arrowConsistRequestFormatter.setConfig(arrowConfiguration);

        arrowConsistResponseFormatter = new TrainInfoRSConverter();
        arrowConsistResponseFormatter.setConfiguration(arrowConfiguration, territory);

        arrowCrewRequestFormatter = new TrainManifestRQFormatter();
        arrowCrewRequestFormatter.setConfig(arrowConfiguration);

        arrowCrewResponseFormatter = new TrainManifestRSConverter();
        arrowCrewResponseFormatter.setConfiguration(arrowConfiguration, territory);
        
        if (isArrowConsistEnabled() || isArrowCrewEnabled()) {
            consistRequestController = new ConsistRequestController();
            consistRequestController.setArrowConsistConfig(arrowConfiguration, 
                    arrowCrewConnection, territory);
            consistRequestController.setArrowCrewConfig(arrowConfiguration, 
                    arrowConsistConnection, territory);
        }

        trainInfoRqFormatter = new TrainInfoRequestFormatter();
        trainInfoRqFormatter.setPSCCConfig(psccConfiguration);

        trainInfoRqFilter = new ClassFilter(TrainInfoRequest.class);

        // consist 
        atsConsistResponseFormatter = new ATSConsistResponseFormatter();

        // railroad company filters
        osUpdateRRCoFilter = new RRCompanyFilter();
        consistRRCoFilter = new RRCompanyFilter();
        for (int i=0; i<arrowConfiguration.getArrowRRCompanyLength(); i++) {
            RRCompanyTrains rrCoTrains = new RRCompanyTrains(); 
            rrCoTrains.setRRCo(arrowConfiguration.getArrowRRCompany(i).getName());
            rrCoTrains.setTrains(arrowConfiguration.getArrowRRCompany(i).getTrains());
            osUpdateRRCoFilter.addRRCoTrains(rrCoTrains);
            consistRRCoFilter.addRRCoTrains(rrCoTrains);
        }

        l.debug("Completed creating beans");

    }
    /**
     * Loads the outage periods from the configuration file.
     * @param queue    
     * @param config
     */
    private void doLoadOutages(XAAPIServerMaintenance queue, ArrowConfiguration config) {
            
        queue.clearOutages();
        Iterator<ScheduledOutage> i = config.getScheduledOutage().iterator();
        while (i.hasNext()) {
            ArrowConfiguration.ScheduledOutage outage = 
                (ArrowConfiguration.ScheduledOutage) i.next();
            int day = -1;
            String dayName = outage.getDay();
            if (dayName.equalsIgnoreCase("Sunday")) {
                day = Calendar.SUNDAY;
            } else if (dayName.equalsIgnoreCase("Monday")) {
                day = Calendar.MONDAY;
            } else if (dayName.equalsIgnoreCase("Tuesday")) {
                day = Calendar.TUESDAY;
            } else if (dayName.equalsIgnoreCase("Wednesday")) {
                day = Calendar.WEDNESDAY;
            } else if (dayName.equalsIgnoreCase("Thursday")) {
                day = Calendar.THURSDAY;
            } else if (dayName.equalsIgnoreCase("Friday")) {
                day = Calendar.FRIDAY;
            } else if (dayName.equalsIgnoreCase("Saturday")) {
                day = Calendar.SATURDAY;
            } else {
                getLogger().error("Invalid outage day specified in configuration file: " + dayName);
                continue;
            }
            
            queue.addOutage(day,
                    outage.getStart().get(Calendar.HOUR),
                    outage.getStart().get(Calendar.MINUTE),
                    outage.getEnd().get(Calendar.HOUR),
                    outage.getEnd().get(Calendar.MINUTE));
        }
        
    }
    /**
     * Insert the method's description here.
     * Creation date: (3/31/2003 3:44:01 PM)
     * @param directory java.io.File
     */
    public void doReadConfigs() {

        File directory = getConfigDirectory();

        getLogger().info("Reading configuration files in " + directory.getPath());


        // connection configuration
        File f = new File(directory, "Connections.xml");
        mgr = new ConnectionConfigurationManager(f);
        ConnectionsWatchdog = new FileWatchdog(f, 60);
        ConnectionsWatchdog.addFileEventListener(new ConnectionsFileListener());
        
        mgr.loadByGroup(connectionGroup);
        arrowOSConnection = mgr.getGroup().getArrowOSConnection();
        arrowConsistConnection = mgr.getGroup().getArrowConsistConnection();
        arrowCrewConnection = mgr.getGroup().getArrowCrewConnection();
        getLogger().info(String.format("Arrow SOAP URL: '%s'", mgr.getGroup().getArrowOSConnection().getArrowURL()));
        
//        lmsDatabase = mgr.getGroup().getLMSConnection(); // remove
        
        psccConnection = mgr.getGroup().getPSCCConnection();
        
        territory = mgr.getGroup().getTerritory();

        //  Attempt to validate the supplied Territory from Connections.xml
        territory = Utils.validateTerritory(territory);
        
        setArrowConsistEnabled(mgr.getGroup().isArrowConsist());
        setArrowOSEnabled(mgr.getGroup().isArrowOS());
        setArrowCrewEnabled(mgr.getGroup().isArrowCrew());
        
        // PSCC configuration file
        File file = new File(directory, PSCC_CONFIG_FNAME);
        psccConfiguration = readPSCCConfig(file);
        if (psccConfiguration == null) {
            abend("Initialization failed reading PSCC Configuration file.");
        }
        psccWatchdog = new FileWatchdog(file, 60);
        psccWatchdog.addFileEventListener(new PSCCConfigFileListener());

        // Arrow configuration file
        file = new File(directory, ARROW_CONFIG_FNAME);
        arrowConfiguration = readArrowConfig(file);
        if (arrowConfiguration == null) {
            abend("Initialization failed reading Arrow Configuration file.");
        }
        arrowWatchdog = new FileWatchdog(file, 60);
        arrowWatchdog.addFileEventListener(new ArrowConfigFileListener());

        // LMS configuration file
//        file = new File(directory, LMS_CONFIG_FNAME);
//        lmsConfiguration = readLMSConfig(file);
//        if (lmsConfiguration == null) {
//            abend("Initialization failed reading LMS Configuration file.");
//        }
//        lmsWatchdog = new FileWatchdog(file, 60);
//        lmsWatchdog.addFileEventListener(new LMSConfigFileListener());

        // database configuration
//        try {
//            f = new File(directory, "DBConfig.txt");
//            if (!f.exists()) {
//                abend("DBConfig file " + f.getPath() + " does not exist");
//            } else {
//                DBManager.getDBManager().setDBConfigFile(f.getPath());
//            }
//            getLogger().debug("Read and parsed " + f.getName());
//        } catch (Exception e) {
//            abend("Unable to parse DBConfig from file dbconfig.txt: " + e.getMessage());
//
//        }
//
    }

    public void doScheduleTasks() {


        // zip up the log files
        //  default schedule for 12:01AM ok
        ScheduledDirectoryZip zipper = new ScheduledDirectoryZip();
        RegExFileFilter filter = new RegExFileFilter();
        // match names that look like "something.log.20yy_mm_dd"
        filter.setPattern(".*log.*20.*");

        zipper.setFilePrefix("zip");
        zipper.setDirectory(new File("."));
        zipper.setRecurseDirectory(true);
        zipper.setFilter(filter);

        // do it now ...
        zipper.processTimeout();

        zipper.schedule();

        // delete old zipped log files 
        //   run at 1 AM
        ScheduledDirectoryCleanup cleaner = new ScheduledDirectoryCleanup(1, 0);
        filter = new RegExFileFilter();
        filter.setPattern(".*zip");
        cleaner.setDirectory(new File("."));
        cleaner.setRecurseDirectory(true);
        cleaner.setFilter(filter);
        cleaner.setDaysBack(14);
        // do it now
        cleaner.processTimeout();

        cleaner.schedule();

    }
    /**
     * Insert the method's description here.
     * Creation date: (5/7/2003 2:22:56 PM)
     */
    public void doShutdown() {

    }
    /**
     * Start the interface
     */
    public void doStartInterface() {

        getLogger().debug("Starting message processing");

        // the source can either by a directory of files, a file, or
        //   a published socket.
        try {
            cctipRouterConnection.publish();
        } catch (Exception ioe) {
            getLogger().error("IO Error while reading data: " + ioe.getMessage(), ioe);
            System.exit(1);
        }

    }
    /**
     * Wires the connections together for online testing with Arrow.
     */
    public void doWireConnections() {

        getLogger().debug("Wiring connections");


        // source ->
        //  cctipRequestPrinter ->
        //   multicaster ->
        //     osUpdateFilter ->
        //         rrCompanyFilter1 ->
        //       osUpdateFormatter ->
        //         ArrowOSUpdateController ->
        //           printerMessageQueue

        //     trainInfoRqFilter ->
        //       rrCompanyFilter2 ->
        //       trainInfoRqFormatter ->
        //         consistRequestController ->
        //           ataResponseConverter ->
        //            printerMessageQueue 
        //               
        //     printerMessageQueue ->
        //       cctipReplyPrinter ->
        //         sink
        //
        //     Audit (singleton) ->
        //       prnterMessageQueue
        //     SendErrorMessage (signleton) ->
        //       printerMessageQueue

        cctipRouterConnection.setMessageListener(cctipRequestPrinter);
        cctipRequestPrinter.setMessageListener(multicaster);
        
        multicaster.addMessageListener(arrowMessageQueue);
        getLogger().info("doWireConnections: calling setMessageListener for ArrowFork, " + arrowMessageQueue.toString());
        arrowMessageQueue.setMessageListener(arrowFork);

        arrowFork.setMessageListener(osUpdateFilter);
        arrowFork.setMessageListener2(trainInfoRqFilter);

        osUpdateFilter.setMessageListener(osUpdateRRCoFilter);
        osUpdateRRCoFilter.setMessageListener(osUpdateFormatter);
        if (isArrowOSEnabled()) {
            osUpdateFormatter.setMessageListener(arrowOSUpdateController);
            arrowOSUpdateController.setMessageListener(printerMessageQueue);
        }

        trainInfoRqFilter.setMessageListener(consistRRCoFilter);
        consistRRCoFilter.setMessageListener(trainInfoRqFormatter);
        if (isArrowConsistEnabled() || isArrowCrewEnabled()) {
            trainInfoRqFormatter.setMessageListener(consistRequestController);
            consistRequestController.setAccessArrowConsist(isArrowConsistEnabled());
            consistRequestController.setAccessArrowCrew(isArrowCrewEnabled());
            consistRequestController.setMessageListener(atsConsistResponseFormatter);
            atsConsistResponseFormatter.setMessageListener(printerMessageQueue);
        }

        printerMessageQueue.setMessageListener(cctipReplyPrinter);
        cctipReplyPrinter.setMessageListener(cctipRouterConnection);

        // wire in the Audit singleton
        Audit.getInstance().setMessageListener(printerMessageQueue);
        SendErrorMessage.setListener(printerMessageQueue);

        getLogger().debug("Wiring completed");

    }
    /**
     * Gets the directory containing the configuration files.
     * @return java.io.File
     */
    public java.io.File getConfigDirectory() {
        return configDirectory;
    }
    /**
     * Gets a logger.
     * @return org.apache.log4j.Logger
     */
    private Logger getLogger() {
        return LogManager.getLogger(this.getClass().getName());
    }

    /**
     * Gets the ArrowOSEnabled property.
     * @return boolean
     */
    public boolean isArrowOSEnabled() {
        return arrowOSEnabled;
    }

    /**
     * Gets the ArrowConsistEnabled property.
     * @return boolean
     */
    public boolean isArrowConsistEnabled() {
        return arrowConsistEnabled;
    }
    /**
     * Gets the ArrowCrewEnabled property.
     * @return boolean
     */
    public boolean isArrowCrewEnabled() {
        return arrowCrewEnabled;
    }
    /**
     * Reads and parses the arrow configuration data
     * @param file - the file to read
     * @return - the parsed data.
     */
    private ArrowConfiguration readArrowConfig(File file) {

        ArrowConfiguration config = null;

        try {
            BufferedInputStream i = new BufferedInputStream(new FileInputStream(file));
            JAXBXMLSource xmls = new JAXBXMLSource(ArrowConfiguration.class, i);
            config = (ArrowConfiguration) xmls.getXmlBean();
            try {
                i.close();
            } catch (IOException ioe) {
                getLogger().error("Unable to close " + file.getName(), ioe);
            }

        } catch (FileNotFoundException e) {
            getLogger().error("Unable to open " + file.getName() + ": " + e.getMessage(), e);

        } catch (ClassNotFoundException e) {
            getLogger().error("Unable to create ArrowConfiguration object: " + e.getMessage(), e);

        } catch (javax.xml.bind.JAXBException e) {
            getLogger().error("Unable to parse " + file.getName() + ": " + e.getMessage(), e);

        } catch (Exception e) {
            getLogger().error(
                "Exception occurred while parsing " + file.getName() + ": " + e.getMessage(),
                e);
        }

        return config;

    }
    /**
     * Reads and parses the LMS Configuration file.
     * @param file - the file to read
     * @return - the parsed data.
     */
//    private LMSConfiguration readLMSConfig(File file) {
//
//        LMSConfiguration config = null;
//
//        try {
//            BufferedInputStream i = new BufferedInputStream(new FileInputStream(file));
//            JAXBXMLSource xmls = new JAXBXMLSource(LMSConfiguration.class, i);
//            config = (LMSConfiguration) xmls.getXmlBean();
//            try {
//                i.close();
//            } catch (IOException ioe) {
//                getLogger().error("Unable to close PSCC.xml", ioe);
//            }
//
//        } catch (FileNotFoundException e) {
//            getLogger().error("Unable to open " + file.getName() + ": " + e.getMessage(), e);
//
//        } catch (ClassNotFoundException e) {
//            getLogger().error("Unable to create LMSConfiguration object: " + e.getMessage(), e);
//
//        } catch (javax.xml.bind.JAXBException e) {
//            getLogger().error("Unable to parse " + file.getName() + ": " + e.getMessage(), e);
//
//        } catch (Exception e) {
//            getLogger().error(
//                "Exception occurred while parsing " + file.getName() + ": " + e.getMessage(),
//                e);
//        }
//
//        return config;
//    }

    /**
     * Reads the PSCC Configuration file.
     * @param file - the file to read
     * @return - the JAXB class containing the configuration params.
     */
    private PSCCConfiguration readPSCCConfig(File file) {

        PSCCConfiguration config = null;

        try {
            BufferedInputStream i = new BufferedInputStream(new FileInputStream(file));
            JAXBXMLSource xmls = new JAXBXMLSource(PSCCConfiguration.class, i);
            config = (PSCCConfiguration) xmls.getXmlBean();
            try {
                i.close();
            } catch (IOException ioe) {
                getLogger().error("Unable to close PSCC.xml", ioe);
            }

        } catch (FileNotFoundException e) {
            getLogger().error("Unable to open " + file.getName() + ": " + e.getMessage(), e);

        } catch (ClassNotFoundException e) {
            getLogger().error("Unable to create PSCCConfiguration object: " + e.getMessage(), e);

        } catch (javax.xml.bind.JAXBException e) {
            getLogger().error("Unable to parse " + file.getName() + ": " + e.getMessage(), e);

        } catch (Exception e) {
            getLogger().error(
                "Exception occurred while parsing " + file.getName() + ": " + e.getMessage(),
                e);
        }

        return config;
    }

    /**
     * Sets the ArrowOSEnable property
     * @param newArrowEnabled boolean - true - talk to Arrow.
     */
    public void setArrowOSEnabled(boolean newArrowEnabled) {
        arrowOSEnabled = newArrowEnabled;
    }
    
    /**
     * Sets the ArrowConsistEnable property
     * @param newArrowEnabled boolean - true - talk to Arrow.
     */
    public void setArrowConsistEnabled(boolean newArrowEnabled) {
        arrowConsistEnabled = newArrowEnabled;
    }
        
    /**
     * Sets the configuration directory.
     * @param newConfigDirectory java.io.File - the directory containing the 
     * configuration files.
     */
    public void setConfigDirectory(java.io.File newConfigDirectory) {
        configDirectory = newConfigDirectory;
    }
    /**
     * Sets the Arrow Crew Enabled property.
     * @param newArrowCrewEnabled boolean
     */
    public void setArrowCrewEnabled(boolean newArrowCrewEnabled) {
        arrowCrewEnabled = newArrowCrewEnabled;
    }

    /**
     * Gets the connection group name - which specifies which
     * group of connections to use.
     * @return - the conneection group name
     */
    public String getConnectionGroup() {
        return connectionGroup;
    }

    /**
     * Gets the connection group name - which specifies which
     * group of connections to use.
     * @param string - the connection group name
     */
    public void setConnectionGroup(String string) {
        connectionGroup = string;
    }

}
