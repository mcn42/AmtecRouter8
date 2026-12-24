/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.esb;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.config.ArrowConfiguration;
import com.amtrak.config.NYPTrainsType;
import com.amtrak.timetable.NYPTrains;
import com.amtrak.util.JAXBXMLSource;
import com.amtrak.util.RegExFileFilter;
import com.amtrak.util.Timer;


/**
 * @author jhoffmann
 *
 * Loads the NYPTrains based 
 */
public class LoadNYPTrains extends Timer {
    
    private static SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy");

    private class TrainInfo  {
        Calendar effectiveDate;
        NYPTrainsType.Train train;
    }
    
    private File configDirectory;
    private NYPTrainsFilter filter;
    //private Category logger = Logger.getLogger(this.getClass().getName());
    private Logger logger = LogManager.getLogger(this.getClass().getName());
	


	/**
	 * Creates a timer to zip the file at the specified hour and minute
	 * @param hour - the hour (24 hour clock, 0 relative)
	 * @param minute - the minute.
	 */
	public LoadNYPTrains(File configDir, NYPTrainsFilter filter, int hour, int minute) {
		super();
		Calendar c = Calendar.getInstance();
		c.set(Calendar.HOUR_OF_DAY, hour);
		c.set(Calendar.MINUTE, minute);
		c.set(Calendar.SECOND, 0);
		c.set(Calendar.MILLISECOND, 0);
		init(configDir, filter, c);
		
	}

	/**
	 * Initializes the class
	 * @param pStartTime
	 */
	private void init(File configDir, NYPTrainsFilter filter, Calendar pStartTime) {
		setOffset(24);
		setOffsetType(Calendar.HOUR_OF_DAY);
		setReoccurring(true);
		setStartTime(pStartTime);
		setSeparateThread(true);
		
		this.configDirectory = configDir;
		this.filter = filter;
		
		loadTrains();
		
	}

	/**
	 * Processes a timeout by zipping and removing files.
	 * @see com.amtrak.util.TimeoutHandler#processTimeout()
	 */
	public void processTimeout() {
		loadTrains();
	}
	
	/**
	 * Actually loads the trains
	 *
	 */
	private void loadTrains() {
	    
	    logger.info("Loading originating, terminating, and thru trains for NYP");
	    RegExFileFilter fileNameFilter = new RegExFileFilter();
	    fileNameFilter.setPattern(".*N|nY|yP|p.*X|xM|mL|l");

	    HashMap trains = new HashMap(400);
	    FileFilter fileFilter = new FileFilter() {
	        public boolean accept(File path) {
	            return path.getName().toLowerCase().startsWith("nyp") &&
	                path.getName().toLowerCase().endsWith("xml");
	        }
	    };
	    
	    File[] files = configDirectory.listFiles(fileFilter);
	    
	    for (int i=0; i<files.length; i++) {
	        loadTrains(trains, files[i]);
	    }
	    
	    HashSet thruTrains = new HashSet(200);
	    HashSet orginatingTrains = new HashSet(200);
	    HashSet terminatingTrains = new HashSet(200);
	    Iterator iter = trains.values().iterator();
	    while (iter.hasNext()) {
	        TrainInfo train = (TrainInfo)iter.next();
	        if (train.train.getStatus().equalsIgnoreCase("Originates")) {
	            orginatingTrains.add(train.train.getName());
	        } else if (train.train.getStatus().equalsIgnoreCase("Terminates")){
	            terminatingTrains.add(train.train.getName());
	        } else if (train.train.getStatus().equalsIgnoreCase("Thru")) {
	            thruTrains.add(train.train.getName());
	        } else {
	            logger.error("Train " + train.train.getName() + " has an invalid status: " + train.train.getStatus() + ", ignored");
	        }
	    }
	    
	    synchronized (filter) {
	        filter.setOriginatingTrains(orginatingTrains);
	        filter.setTerminatingTrains(terminatingTrains);
	        filter.setThruTrains(thruTrains);
	    }
	    
	    logger.info("Loading complete");
	    
	}

	private void loadTrains(Map trains, File file) {
	    
	    NYPTrainsType nypTrains = readNYPTrains(file);
	    if (nypTrains == null) {
	        return;
	    }
	    
	    if (nypTrains.getEffectiveDate().after(Calendar.getInstance())) {
	        logger.info("Skipping " + file.getPath()  + 
	                " effective date: " + 
	                df.format(nypTrains.getEffectiveDate().getTime()) +
	                " is in the future");
	        return;
	    }
	    
	    logger.info("Loading Penn Station Trains from " + file.getPath() +
	            " effective date: " +df.format( nypTrains.getEffectiveDate().getTime()));
	    
	    Iterator i = nypTrains.getTrain().iterator();
	    while (i.hasNext()) {
	        NYPTrainsType.Train train = (NYPTrainsType.Train) i.next();
	        TrainInfo ti = (TrainInfo) trains.get(train.getName());
	        if (ti != null) {
	            if (ti.effectiveDate.before(nypTrains.getEffectiveDate())) {
	                logger.info("Keeping " + ti.train.getStatus() + " train " + train.getName());
	            } else {
	                logger.info("Updating " + train.getStatus() + " train " + train.getName());
	                ti.train = train;
	            }
	        } else {
	            logger.info("Adding " + train.getStatus() + " train " + train.getName());
	            ti = new TrainInfo();
	            ti.effectiveDate = nypTrains.getEffectiveDate();
	            ti.train = train;
	            trains.put(train.getName(), ti);
	        }
	    }
	    
	    
	}
	
	/**
	 * Reads and parses the arrow configuration data
	 * @param file - the file to read
	 * @return - the parsed data.
	 */
	private NYPTrainsType readNYPTrains(File file) {

	    NYPTrainsType config = null;

		try {
			BufferedInputStream i = new BufferedInputStream(new FileInputStream(file));
// The following was changed from NYPTrains. Not 100% sure that's right.
// JAXB 1.0 created NYPTrains and NYPTrainsType. JAXB 2.0 only NYPTrainsType BB 7/26/16
			JAXBXMLSource xmls = new JAXBXMLSource(com.amtrak.config.NYPTrainsType.class, i);
			config = (NYPTrainsType) xmls.getXmlBean();
			try {
				i.close();
			} catch (IOException ioe) {
				logger.error("Unable to close " + file.getName(), ioe);
			}

		} catch (FileNotFoundException e) {
			logger.error("Unable to open " + file.getName() + ": " + e.getMessage(), e);

		} catch (ClassNotFoundException e) {
			logger.error("Unable to create NYPTrains object: " + e.getMessage(), e);

		} catch (javax.xml.bind.JAXBException e) {
			logger.error("Unable to parse " + file.getName() + ": " + e.getMessage(), e);

		} catch (Exception e) {
			logger.error(
				"Exception occurred while parsing " + file.getName() + ": " + e.getMessage(),
				e);
		}

		return config;

	}
}
