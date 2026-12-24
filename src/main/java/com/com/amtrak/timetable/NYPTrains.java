/**
 *
 * 04/24/2017 BB SPR-U565 Changes for JAXB 2.0
 */

package com.amtrak.timetable;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.io.*;

import javax.xml.bind.JAXBException;

import com.amtrak.config.NYPTrainsType;
import com.amtrak.config.ObjectFactory;
import com.amtrak.util.JAXBXMLSource;
/**
 * Class to translate the data in the schedule file sent from the "3rd floor" into a PIF file format usable 
 * by RSE to load scheduled trains.
 * 
 * @author: John Hoffmann. 
 */
public class NYPTrains {
    public static final transient java.text.DateFormat TIME_FORMAT =
        new SimpleDateFormat("HH:mm:ss");

    public static final String NYP = "NYP";
    public static final String Q_TOWER = "QSYD";
    public static final String SUNNYSIDE = "SSYD";
	private RawTimeTable rawTimeTable = null;
	
	
	private HashSet originating = new HashSet(300);
	private HashSet terminating = new HashSet(300);
	private HashSet thru = new HashSet(300);
	private HashSet notAmtrak = new HashSet(300);
	private HashSet noNYP = new HashSet(300);
	
    private ObjectFactory factor = new ObjectFactory();
	
/**
 * FileTranslater constructor.
 */
public NYPTrains() {
	super();

}
/**
 * Gets the raw (untranslated) train table.
 * @return timetable.amtrak.com.RawTimeTable - the raw train table.
 */
public RawTimeTable getRawTimeTable() {
	return rawTimeTable;
}
/**
 * main() implementation.  
 * @param args java.lang.String[]
 */
public static void main(String[] args) {

	// check the input parameters
	String usage = "Usage:  NYPTrains <input file or directory> <output file> <effective date>";
	if (args.length < 3) {
		System.out.println(usage);
		return;
	}

	String inputFilename = args[0];
	String outputFilename = args[1];
	String effectiveDateString = args[2];

	File f = new File(inputFilename);
	if (!f.exists()) {
		System.out.println("Error: " + inputFilename + " does not exist");
		System.out.println(usage);
		return;
	}

	f = new File(outputFilename);
	if (f.exists()) {
		if (!f.delete()) {
			System.out.println("Error: Unable to delete output file " + outputFilename);
			System.out.println(usage);
			return;
		}
	}

	boolean fileCreated = false;
	String errorMessage = null;
	try {
		if (f.createNewFile()) {
			fileCreated = true;
		}
	} catch (IOException ioe) {
		errorMessage = ioe.getMessage();
	}

	if (!fileCreated) {
		System.out.println("Error:  Unable to create output file " + outputFilename);
		if (errorMessage!=null) {
			System.out.println("        " + errorMessage);
		}
		System.out.println(usage);
		return;
	}


	// parse the effective date
	java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("MM/dd/yyyy");
	Calendar effectiveDate = Calendar.getInstance();
	effectiveDate.clear();
	try {
		effectiveDate.setTime(df.parse(effectiveDateString));
	} catch (Exception e) {
		System.out.println("Error:  Invalid date format (expecting MM/DD/YYYY");
		System.out.println(usage);
	}
		

	BufferedWriter bw;
	try {
		bw = new BufferedWriter(new FileWriter(f));
	} catch (IOException ioe) {
		System.out.println("Error:  Unable to open output file " + outputFilename);
		System.out.println("        " + ioe.getMessage());
		System.out.println(usage);
		return;
	}
	

	// parse the input file(s)
	System.out.println("Parsing input files");
	RawTimeTableParser parser = new RawTimeTableParser();
	if (!parser.parse(inputFilename)) {
		System.out.println("Error:  Unable to parse input file(s)");
		return;
	}

	

	// translate the input file.
	System.out.println("Translating data");
	NYPTrains ft = new NYPTrains();
	ft.setRawTimeTable(parser.getRawTimeTable());
	ft.categorize();
	

	
	// write it out
	System.out.println("Saving trains to " + outputFilename);
	try {
	    
		bw.write(new String(ft.toXml(effectiveDate)));
		bw.flush();
		bw.close();
	} catch (IOException ioe) {
		System.out.println("Error writing to " + outputFilename);
		System.out.println(ioe.getMessage());
		ioe.printStackTrace();
		return;
	} catch (Exception e) {
	    System.out.println("Error converting data");
	    System.out.println(e.getMessage());
	    e.printStackTrace();
	}


	// Log completion
	System.out.println("Completed: ");

		
}
    /**
 * @return
 */
private void categorize() {
    
	    Iterator i = getRawTimeTable().getTrains().iterator();
	    while (i.hasNext()) {
	        RawTrain train = (RawTrain)i.next();
	        
	        // amtrak
	        if (!RawTimeTableParser.AMTRAK.equalsIgnoreCase(train.getRRCompany())) {
	            notAmtrak.add(train);
	            continue;
	        }
	        
	        boolean hasNYP = false;
	        boolean NYPFirst = false;
	        boolean NYPLast = false;
	        boolean hasQ = false;
	        boolean hasR = false;
	        
	        Iterator j = train.getScheduledTimes().iterator();
	        int count = 0;
	        while (j.hasNext()) {
	            RawScheduleTime time = (RawScheduleTime)j.next();
	            if (time.getLocationName().equalsIgnoreCase(NYP)) {
	                hasNYP = true;
	                NYPFirst = (count == 0);
	                NYPLast = (count == train.getScheduledTimes().size()-1);
	            }
	            if (time.getLocationName().equalsIgnoreCase(SUNNYSIDE)) {
	                hasR = true;
	            }
	            if (time.getLocationName().equalsIgnoreCase(Q_TOWER)) {
	                hasQ = true;
	            }
	            count++;
	        }
	        
	        if (!hasNYP) {
	            noNYP.add(train);
	        } else if (hasQ || NYPFirst) {
	            originating.add(train);
	        } else if (hasR || NYPLast) {
	            terminating.add(train);
	        } else {
	            thru.add(train);
	        }
	        
	        
	    }
	
	}

	public byte[] toXml(Calendar effectiveDate) {
	    
	    try {

	        com.amtrak.config.NYPTrainsType trains = factor.createNYPTrainsType();
	        
	        trains.setEffectiveDate(effectiveDate);
	        
		    Iterator i = originating.iterator();
		    while (i.hasNext()) {
		        trains.getTrain().add(formatTrain((RawTrain)i.next(), "Originates"	));
		    }
		    
		    i = terminating.iterator();
		    while (i.hasNext()) {
		        trains.getTrain().add(formatTrain((RawTrain)i.next(), "Terminates"	));
		    }
		    
	
		    i = thru.iterator();
		    while (i.hasNext()) {
		        trains.getTrain().add(formatTrain((RawTrain)i.next(), "Thru"	));
		    }
		    
		    JAXBXMLSource xml = new JAXBXMLSource(trains);
		    return xml.getXML();
		    
		    
	    } catch (Exception e) {
	        System.out.println("Unable to format output " + e.getMessage());
	        e.printStackTrace();
	    }

	    return new byte[0];
	    

	}
	
	
	private NYPTrainsType.Train formatTrain(RawTrain rawTrain, String status) throws JAXBException {
	    
	    NYPTrainsType.Train train = factor.createNYPTrainsTypeTrain();
	    train.setName(rawTrain.getTrainName());
	    train.setStatus(status);
	    return train;

	}
    /**
     * @param rawTimeTable The rawTimeTable to set.
     */
    public void setRawTimeTable(RawTimeTable rawTimeTable) {
        this.rawTimeTable = rawTimeTable;
    }
    
    
}
