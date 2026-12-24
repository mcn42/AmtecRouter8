/*
   Main for the CCTIP Gateway Router 

* Revision History
*-------------------------------------------------------------------------------
*         |     |          
* DATE    |AUTH.|SPR   |   COMMENT
*         |     |          
*-------------------------------------------------------------------------------
* 04/10/15|PJA  |U266  |Read territory from Connections.xml
* 04/24/2017 BB  SPR-U565 Minor changes for JAXB 2.0
* 06/21/2017 BB  SPR-U565 Changes to support new Arrow EBS router
* 01/11/2022 BB  UN-2495 update to log4j2
*
* True Info: %W% %G% (%H%) %U%
*/
package com.amtrak.cctip;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.config.Group;
import com.amtrak.config.NJTConfiguration;
//import com.amtrak.config.NJTConfiguration;
import com.amtrak.config.PSCCConfiguration;
import com.amtrak.config.PSCCConnection;
import com.amtrak.config.UrlPort;
import com.amtrak.database.DBManager;
import com.amtrak.rdt.PendingTrainReportCleanup;
import com.amtrak.rdt.RDTDatabaseCleanup;
import com.amtrak.messagebean.beans.Multicaster;
import com.amtrak.njt2.NJT2Router;
import com.amtrak.util.JAXBXMLSource;
import com.amtrak.util.Utils;
import com.amtrak.util.Timer;

/**
 * Main router for the PSCC / CETC West interface:
 * - receives and sends messages to CCTIP
 * - receives and sends messages to ATSRouter (running on a different
 * box)
 * - updates the RDT database
 * - receives messages from the RDT.
 * 
 * @author: John Hoffmann
 */
public class CCTIPRouter {

    /**
     * Link listener
     */
    public class CCTIPLinkListener extends CCTIPRouter implements
            PropertyChangeListener {

        public CCTIPLinkListener() {
            super();
        }

        /*
         * (non-Javadoc)
         * 
         * @see java.beans.PropertyChangeListener#propertyChange(java.beans.
         * PropertyChangeEvent)
         */
        public void propertyChange(PropertyChangeEvent evt) {

            if ((evt.getPropertyName() == CCTIPConnectionMonitor.LINK_RESET_PROPERTY)) {

                if (atsRelay != null) {
                    atsRelay.cctipLinkReset();
                }
                if (njt != null) {
                    njt.cctipLinkReset();
                }
                if (rdtDatabase != null) {
                    rdtDatabase.cctipLinkReset();
                }
                if (rdtTrainReports != null) {
                    rdtTrainReports.cctipLinkReset();
                }

            } else if ((evt.getPropertyName() == CCTIPConnectionMonitor.LINK_DOWN_PROPERTY)) {
                if (njt != null) {
                    njt.cctipLinkDown();
                }
            }

        }

    }
    // /**
    // *Utility class for parsing command line
    // */
    // private static class CommandLineFlags {
    // String name;
    // boolean setting;
    // int flagId;
    // CommandLineFlags(String n, boolean s, int f) {
    // name = n;
    // setting = s;
    // flagId = f;
    // };
    // }

    public static final transient String PSCC_CONFIG_FNAME = "pscc.xml";

    // private static final CommandLineFlags FLAGS[] = {
    // };

    public final static transient java.lang.String USAGE = "Usage:  CCTIPRouter <config dir>";
    private java.io.File configDirectory = null;

    private PSCCConfiguration psccConfiguration = null;
    private PSCCConnection psccConnection = null;
    private UrlPort njtConnection = null;
    private NJTConfiguration njtConfig = null;

    private Multicaster multicaster = null;

    private ATSRelay atsRelay = null;
    private CCTIPInterface cctipInterface = null;
    private NJTransit njt = null;
    private RDTDatabaseUpdate rdtDatabase = null;
    private RDTTrainReports rdtTrainReports = null;

    private CCTIPLinkListener cctipLinkListener = null;

    private NJT2Router njt2Router = null;

    private boolean njtEnabled;
    private boolean njtInEnabled; // added 4/6/2009 RP
    private boolean ArrowCrewEnabled;
    private boolean arrowConsistEnabled;
    private boolean arrowOsEnabled;
    private boolean rdtEnabled;

    /**
     * Prints the error message, usage, and abends.
     * 
     * @param s java.lang.String
     */
    private static void abend(String s) {

        System.out.println(s);
        System.out.println(USAGE);
        System.exit(1);
    }

    /**
     * Starts the application.
     * 
     * @param args an array of command-line arguments
     */
    public static void main(java.lang.String[] args) {
        Logger l = LogManager.getLogger(CCTIPRouter.class);
        ZonedDateTime ldt = ZonedDateTime.now(ZoneId.systemDefault());
        l.info(String.format("CCTIP Router process starting; JDK time is %s", ldt));

        CCTIPRouter me = new CCTIPRouter();

        // args[0] is the config directory.
        // args[1] is the data directory [deprecated]

        try {

            // get the directory with configuration files.
            File configDir = new File(args[0]);
            if (!configDir.exists() || !configDir.isDirectory()) {
                abend(args[0] + " is not a directory");
            }
            me.setConfigDirectory(configDir);

            // configure log4j
            // UN-4565 Set log4j config as startup property

            // Replace DOMConfigurator class for Log4j 2
            // String log4jFilePath = configDir + File.separator + "cctip_log4j.xml";
            // ConfigurationSource source = new ConfigurationSource(new
            // FileInputStream(log4jFilePath));
            // Configurator.initialize(null, source);

            // configure JAXB
            com.amtrak.util.XMLUtility.setJAXBProviderSun();

            l.info("CCTipRouter starting...");

            l.info("Java Version: " + System.getProperty("java.version", "?"));
            l.info("Classpath   : " + System.getProperty("java.class.path", "?"));

            // read the configuration files
            // SPR-U266: territory handling
            String terr = me.doReadConfigs();

            // begin RDJP
            if (me.njtInEnabled) {
                me.runNJT2Router(me.getConfigDirectory().getName());
            } else {
                // end RDJP

                // create the beans to wire
                // SPR-266: add "terr" param
                me.configure(terr);

                // schedule the regularly scheduled tasks
                // SPR-266: add "terr" param
                me.doScheduleTasks(terr);

                // read the file
                me.doStartInterface(terr);
            }

        } catch (Exception e) {
            LogManager.getLogger(CCTIPRouter.class.getName()).fatal("Unexpected Exception: " + e.getMessage(), e);
            System.exit(1);
        }
    }

    /**
     * Sets the appropriate flag based upon value of string
     * 
     * @param line - the command line value
     * @return boolean - true if found
     */
    // private boolean setFlag(String line) {
    // for (int i = 0; i < FLAGS.length; i++) {
    // if (line.equalsIgnoreCase(FLAGS[i].name)) {
    // switch (FLAGS[i].flagId) {
    // default :
    // abend("VERY BAD PROGRAMMING ERROR");
    // }
    // return true;
    // }
    // }
    // return false;
    // }
    /**
     * ReadCCTipOutput constructor comment.
     */
    public CCTIPRouter() {
        super();
    }

    /**
     * Creates the beans
     */
    public void configure(String terr) {

        Logger l = getLogger();

        // configure the interface to CCTIP (GIP)
        cctipInterface = new CCTIPInterface();
        cctipInterface.configure(psccConnection.getCTCWSUrl(),
                psccConnection.getCTCWSPort());
        cctipLinkListener = new CCTIPLinkListener();
        cctipInterface.addPropertyChangeListener(cctipLinkListener);

        // multicaster for messages coming from CCTIP. Will be filtered and then
        // processed by the appropriate handler.
        multicaster = new Multicaster();
        cctipInterface.setMessageListener(multicaster);

        if (njtEnabled) {
            njt = new NJTransit();
            njt.configure(njtConfig, njtConnection);
            multicaster.addMessageListener(njt);
        } else {
            njt = null;
        }

        if (rdtEnabled) {
            rdtDatabase = new RDTDatabaseUpdate();
            rdtDatabase.configure(terr); // SPR-U266 add terr
            multicaster.addMessageListener(rdtDatabase);

            rdtTrainReports = new RDTTrainReports();
            rdtTrainReports.configure(psccConnection.getRDTPort());
            rdtTrainReports.setMessageListener(cctipInterface);

        } else {
            rdtDatabase = null;
            rdtTrainReports = null;
        }

        if (arrowConsistEnabled || arrowOsEnabled || ArrowCrewEnabled) {
            // we need to send messages to the gateway
            atsRelay = new ATSRelay();
            atsRelay.configure(
                    psccConnection.getATSGatewayUrl(),
                    psccConnection.getATSGatewayPort(),
                    arrowOsEnabled,
                    arrowConsistEnabled,
                    ArrowCrewEnabled);
            atsRelay.setMessageListener(cctipInterface);
            multicaster.addMessageListener(atsRelay);
        }

    }

    /**
     * Reads the configuration files.
     * 
     * @param directory java.io.File - the directory containing the configurations.
     */
    public String doReadConfigs() {

        File directory = getConfigDirectory();

        getLogger().info("Reading configuration files in " + directory.getPath());

        // connection configuration
        File f = new File(directory, "Connections.xml");
        ConnectionConfigurationManager mgr = new ConnectionConfigurationManager(f);
        mgr.loadByHost();
        Group group = mgr.getGroup();

        // SPR-U266: Read territory from config file
        String terr = mgr.getTerritory();
        // UN-5256 - CETC West abbreviation is now CWEST
        // CETC West is now the weird one:
        terr = terr.replaceAll("\\s", "");
        terr = terr.toUpperCase();
        
        //  Attempt to validate the supplied Territory from Connections.xml
        terr = Utils.validateTerritory(terr);

        psccConnection = group.getPSCCConnection();
        njtConnection = group.getNJTConnection();

        // set the flags as to what we are processing
        rdtEnabled = group.isRDT();
        arrowOsEnabled = group.isArrowOS();
        arrowConsistEnabled = group.isArrowConsist();
        ArrowCrewEnabled = group.isArrowCrew();
        njtEnabled = group.isNJT();
        njtInEnabled = group.isNJTIn();

        // PSCC configuration file
        File psccConfigFile = new File(directory, PSCC_CONFIG_FNAME);
        psccConfiguration = readPSCCConfig(psccConfigFile);
        if (psccConfiguration == null) {
            abend("Initialization failed reading PSCC Configuration file.");
        }

        if (njtEnabled) {
            File njtConfigurationFile = new File(directory, NJT_CONFIG_FNAME);
            njtConfig = readNJTConfig(njtConfigurationFile);
            if (njtConfig == null) {
                abend("Initialization failed read NJT Configuration file");
            }
        }

        // database configuration
        try {
            File dbFile = new File(directory, "DBConfig.txt");
            if (!dbFile.exists()) {
                abend("DBConfig file " + dbFile.getPath() + " does not exist");
            } else {
                DBManager.getDBManager().setDBConfigFile(dbFile.getPath());
            }

        } catch (Exception e) {
            abend("Unable to parse DBConfig from file dbconfig.txt: " + e.getMessage());

        }

        return terr;

    }

    /**
     * Reads the PSCC Configuration file.
     * 
     * @param directory - the directory the file is in
     * @return - the JAXB class containing the configuration params.
     */
    private PSCCConfiguration readPSCCConfig(File f) {

        PSCCConfiguration config = null;

        try {
            BufferedInputStream i = new BufferedInputStream(new FileInputStream(f));
            JAXBXMLSource xmls = new JAXBXMLSource(PSCCConfiguration.class, i);
            config = (PSCCConfiguration) xmls.getXmlBean();
            try {
                i.close();
            } catch (IOException ioe) {
                getLogger().error("Unable to close PSCC.xml", ioe);
            }

        } catch (FileNotFoundException e) {
            getLogger().error("Unable to open PSCC.xml " + e.getMessage(), e);

        } catch (ClassNotFoundException e) {
            getLogger().error("Unable to create PSCCConfiguration object: " + e.getMessage(), e);

        } catch (javax.xml.bind.JAXBException e) {
            getLogger().error("Unable to parse PSCC.xml" + e.getMessage(), e);

        }

        return config;
    }

    /**
     * Schedule the tasks (database cleanup, garbage collection, etc.
     * SPR-U266: add "terr" parameter
     */

    public void doScheduleTasks(String terr) {
        if (rdtEnabled) {
            // schedule database cleanup for 3:00am
            Calendar c = Calendar.getInstance();
            c = Calendar.getInstance();
            c.set(Calendar.HOUR_OF_DAY, 3);
            c.set(Calendar.MINUTE, 0);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);
            // SPR-U266: add "terr" parameter
            RDTDatabaseCleanup dbCleanup = new RDTDatabaseCleanup(terr);
            Timer t = new Timer(dbCleanup, c, 1, Calendar.DAY_OF_MONTH, true, true);
            t.schedule();

            // cleanup the pending reported train files every hour.
            c = Calendar.getInstance();
            c.set(Calendar.MINUTE, 15);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);
            PendingTrainReportCleanup ptrCleanup = new PendingTrainReportCleanup();
            ptrCleanup.setOlderThan(60); // older than 60 minutes.
            Timer t2 = new Timer(ptrCleanup, c, 1, Calendar.HOUR_OF_DAY, true, true);
            t2.schedule();

            // do a cleanup of the database now (what the hell)
            dbCleanup.processTimeout();
        }

    }

    /**
     * Handle a shutdown of the process
     */
    public void doShutdown() {

    }

    /**
     * Start the interface
     * SPR-U266: add "terr" parameter
     */
    public void doStartInterface(String terr) {

        getLogger().info("Starting message processing");

        if (atsRelay != null) {
            atsRelay.start();
        }

        if (njt != null) {
            njt.start();
        }

        if (rdtDatabase != null) {
            rdtDatabase.start(terr); // SPR-U266: add "terr" param
        }

        if (rdtTrainReports != null) {
            rdtTrainReports.start();
        }

        cctipInterface.startInterface();

    }

    /**
     * Insert the method's description here.
     * Creation date: (5/7/2003 12:46:37 PM)
     * 
     * @return java.io.File
     */
    public java.io.File getConfigDirectory() {
        return configDirectory;
    }

    /**
     * Insert the method's description here.
     * Creation date: (3/31/2003 4:01:31 PM)
     * 
     * @return org.apache.log4j.Logger
     */
    private Logger getLogger() {
        return LogManager.getLogger(this.getClass().getName());
    }

    /**
     * Sets the directory containing the configuration files.
     * 
     * @param newConfigDirectory java.io.File
     */
    public void setConfigDirectory(java.io.File newConfigDirectory) {
        configDirectory = newConfigDirectory;
    }

    public static final transient String NJT_CONFIG_FNAME = "NJT.xml";

    /**
     * Reads the NJT Configuration file.
     * 
     * @param directory - the directory the file is in
     * @return - the JAXB class containing the configuration params.
     */
    private NJTConfiguration readNJTConfig(File f) {

        NJTConfiguration config = null;

        try {
            BufferedInputStream i = new BufferedInputStream(new FileInputStream(f));
            JAXBXMLSource xmls = new JAXBXMLSource(NJTConfiguration.class, i);
            config = (NJTConfiguration) xmls.getXmlBean();
            try {
                i.close();
            } catch (IOException ioe) {
                getLogger().error("Unable to close " + f.getPath(), ioe);
            }

        } catch (FileNotFoundException e) {
            getLogger().error("Unable to open " + f.getPath(), e);

        } catch (ClassNotFoundException e) {
            getLogger().error("Unable to create " + f.getPath() + "  object ", e);

        } catch (javax.xml.bind.JAXBException e) {
            getLogger().error("Unable to parse " + f.getPath(), e);

        }

        return config;
    }

    private void runNJT2Router(String configDirName) {
        njt2Router = NJT2Router.getInstance();
        if (njt2Router != null) {
            njt2Router.runInstance(configDirName);
        } else {
            getLogger().error("Unable to obtain new NJT2Router instance");
        }

    }

}
