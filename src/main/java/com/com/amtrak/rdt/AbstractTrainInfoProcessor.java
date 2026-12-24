/*
 * AbstractTrainInfoProcessor.java
 *
   05/06/2009  PJA/Ron Ploeg/Aarti  -- Zero time is illegal so use 1 now for writing OS times to the DB
 *  2/8/2010   P Argenio  SPR-U104: Force ZERO_TIME to the Unix epoch
 *  4/1/2010       "      SPR-U112: Correct the TimeOnDuty zero time
 *  4/13/2015  P Argenio  SPR-U266: Configurable territory
 *  04/24/2017 BB         SPR-U565 Changes for JAXB 2.0
 *  6/30/2016  Bill B     SPR-U583  Handle null numEngines & numCars
 *  01/11/2022 BB         UN-2495 update to log4j2
 *  
   True Info: %W% %G% (%H%) %U%
*/
package com.amtrak.rdt;

import java.sql.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import javax.naming.spi.ObjectFactory;
import org.apache.logging.log4j.*;
import java.util.Set;
import java.util.TreeSet;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import com.amtrak.messagebean.AbstractMessagePipe;
import com.amtrak.accessmodel.*;
import com.amtrak.cctip.SendErrorMessage;
import com.amtrak.messages.*;
import com.amtrak.rdt.database.*;
import com.amtrak.rdt.entity.location.*;
import com.amtrak.rdt.entity.railroad.RailroadAccessModel;
import com.amtrak.rdt.entity.territory.*;
import com.amtrak.rdt.entity.track.*;
import com.amtrak.rdt.db.train.*;
import com.amtrak.rdt.db.consist.*;
import com.amtrak.rdt.db.crewassignment.*;
import com.amtrak.rdt.db.reportedtrain.*;
import com.amtrak.rdt.db.ostimesched.*;
import com.amtrak.rdt.db.pendingreports.PendingTrainReportAccessModel;
import com.amtrak.rdt.db.trainstatus.*;
import com.amtrak.rdt.db.trainstatus.TrainStatus;
import com.amtrak.util.TSUtil;
import com.amtrak.util.StringUtil;
/**
 * Abstract class implementing a number of useful functions for managing the
 * data in the train related tables.
 * 
 * @author: John Hoffmann
 */
public abstract class AbstractTrainInfoProcessor extends AbstractMessagePipe {
    private static final Logger logger = LogManager.getLogger(AbstractTrainInfoProcessor.class.getName());

    private static final AtomicReference<Set<String>> invalidLocations = new AtomicReference<>(new TreeSet<>());
    private static final AtomicReference<Set<String>> invalidTracks = new AtomicReference<>(new TreeSet<>());

    public static final String DEFAULT_TERRITORY_NAME = "CETCWEST";

    public static final String DEFAULT_TRAIN_TYPE = "passenger";

    // protected final static ObjectFactory factory = new ObjectFactory();

    protected final static transient DateFormat TIME_FORMAT = new SimpleDateFormat(
            "hh:mm:ssa");

    // SPR-U104: Force to Jan 1, 1970 to avoid GMT-5 issue
    public final static transient java.sql.Timestamp ZERO_TIMESTAMP = new java.sql.Timestamp(70, 0, 1, 0, 0, 0, 0);

    //
    protected com.amtrak.rdt.db.consist.Consist consist = null;

    protected ConsistAccessModel consistTable;

    protected CrewAssignmentAccessModel crewAssignmentTable;

    protected java.lang.String fieldTerritoryName = new String();

    protected LocationAccessModel locationTable;

    protected final Map mergedRecords = new HashMap(40);

    protected OsTimeSchedAccessModel osTimeSchedTable;

    protected ReportedTrainAccessModel reportedTrainTable;

    protected java.lang.Integer territoryId;

    protected TerritoryAccessModel territoryTable;

    protected TrackAccessModel trackTable;

    protected TrainStatusAccessModel trainStatusTable;

    protected TrainAccessModel trainTable;

    protected RailroadAccessModel railRoadTable;

    protected PendingTrainReportAccessModel pendingTrainReportTable;
    private String myTerritory;

    /**
     * TrainInfoProcessor constructor comment.
     */
    public AbstractTrainInfoProcessor(String terr) {
        super();
        myTerritory = terr;
        openTables();
    }

    /**
     * Logs (and fires an error message) for Database Errors.
     * 
     * @author jhoffmann
     * 
     */
    protected void dbError(String message, Throwable exception) {
        // first, log it.
        getLogger().error(message, exception);
        SendErrorMessage.error("RDT Database", message, exception.getMessage());

    }

    /**
     * Logs (and fires an error message) for Database Errors.
     * The logStackTrace flag can be used to prevent writing the
     * full stack trace to the log
     * 
     * @author MCN
     * 
     */
    protected void dbError(String message, Throwable exception, boolean logStackTrace) {
        // first, log it.
        if (logStackTrace) {
            getLogger().error(message, exception);
        } else {
            getLogger().error(message);
        }

        SendErrorMessage.error("RDT Database", message, exception.getMessage());

    }

    /**
     * Delete data for given train. Remove rows in all tables which refer to the
     * given trainId. Creation date: (12/12/2002 7:28:57 AM)
     * 
     * @param train
     *              com.amtrak.rdt.db.train.Train
     */
    protected void deleteTrainData(Train train) throws DataAccessException {

        // delete TrainStatus for train
        try {
            trainStatusTable.deleteTrain(train.getTrainId(), getTerritoryId());
            if (getLogger().isDebugEnabled()) {
                getLogger()
                        .debug("LastOs train deleted: " + train.getTrainId());
            }
        } catch (DataAccessException e) {
            dbError("Unable to delete LastOs train: " + train.getTrainId()
                    + ": " + e.getMessage(), e);
            throw e;
        }

        // delete OSTime for train
        try {
            osTimeSchedTable.deleteTrain(train.getTrainId(), getTerritoryId());
            if (getLogger().isDebugEnabled()) {
                getLogger()
                        .debug("OsTime train deleted: " + train.getTrainId());
            }
        } catch (DataAccessException e) {
            dbError("Unable to delete OsTime train: " + train.getTrainId()
                    + ": " + e.getMessage(), e);
            throw e;
        }

        // delete ReportedTrain for train
        try {
            reportedTrainTable.deleteTrain(train.getTrainId());
            if (getLogger().isDebugEnabled()) {
                getLogger().debug(
                        "ReportedTrain train deleted: " + train.getTrainId());
            }
        } catch (DataAccessException e) {
            dbError("Unable to delete ReportedTrain train: "
                    + train.getTrainId() + ": " + e.getMessage(), e);
            throw e;
        }

        // delete Consist for train
        try {
            consistTable.deleteTrain(train.getTrainId());
            if (getLogger().isDebugEnabled()) {
                getLogger().debug(
                        "Consist train deleted: " + train.getTrainId());
            }
        } catch (DataAccessException e) {
            dbError("Unable to delete Consist train: " + train.getTrainId()
                    + ": " + e.getMessage(), e);
            throw e;
        }

        // delete CrewAssignment for train
        try {
            crewAssignmentTable.deleteTrain(train.getTrainId());
            if (getLogger().isDebugEnabled()) {
                getLogger().debug(
                        "CrewAssignment train deleted: " + train.getTrainId());
            }
        } catch (DataAccessException e) {
            dbError("Unable to delete CrewAssignment train: "
                    + train.getTrainId() + ": " + e.getMessage(), e);
            throw e;
        }

        // delete Train
        try {
            trainTable.deleteTrain(train.getTrainId());
            if (getLogger().isInfoEnabled()) {
                getLogger().debug("Train deleted: " + train.getTrainId());
            }
        } catch (DataAccessException e) {
            dbError("Unable to delete train: " + train.getTrainId() + ": "
                    + e.getMessage(), e);
            throw e;
        }

    }

    /**
     * Format a crew members name.
     * 
     * @return java.lang.String - the formatted name.
     * @param fullName
     *                 com.amtrak.messages.FullName
     */
    protected String formatName(FullName fullName) {
        StringBuffer sb = new StringBuffer();
        boolean firstName = false;
        if (fullName.getFirstName() != null
                && fullName.getFirstName().trim().length() > 0) {
            sb.append(fullName.getFirstName().trim());
            firstName = true;
        }
        if (fullName.getLastName() != null
                && fullName.getLastName().trim().length() > 0) {
            if (firstName) {
                sb.append(" ");
            }
            sb.append(fullName.getLastName());
        }
        return sb.toString();
    }

    /**
     * Gets the logger.
     * 
     * @return org.apache.log4j.Logger
     */
    public org.apache.logging.log4j.Logger getLogger() {
        return LogManager.getLogger(this.getClass().getName());
    }

    /**
     * Gets the territory id.
     * 
     * @return java.lang.Integer - the territory id.
     */
    protected java.lang.Integer getTerritoryId() {

        if (territoryId == null) {
            Territory t = territoryTable.findByName(getTerritoryName());
            if (t == null) {
                getLogger().fatal(
                        "Not a valid territory: " + getTerritoryName());
                System.exit(1);
            }
            territoryId = t.getTerritoryId();
        }
        return territoryId;
    }

    /**
     * Gets the territoryName property (java.lang.String) value.
     * 
     * @return The territoryName property value.
     * @see #setTerritoryName
     */
    public java.lang.String getTerritoryName() {
        if (fieldTerritoryName == null || fieldTerritoryName.length() < 1) {
            fieldTerritoryName = myTerritory;
        }
        return fieldTerritoryName;
    }

    /**
     * Inserts a row into consist.
     * 
     * @param trainInfo
     *                  com.amtrak.messages.TrainInfo - the trainInfo message.
     * @param trainId
     *                  java.lang.Integer - the trainId.
     */
    protected void insertConsist(TrainInfo trainInfo, Integer trainId)
            throws DataAccessException {

        String trainName = trainInfo.getTrainName();
        String rrAbbr = translateRRCompany(trainInfo);
        Timestamp ts = TSUtil.createTimestamp(trainInfo.getRunDate());

        com.amtrak.messages.Consist c = trainInfo.getConsist();
        // we expect 0 or 1 consist records
        if (c != null) {
            // use the first engine
            List<String> subList = c.getEngine();
            String engineNum = "";
            if (subList.size() > 0) {
                engineNum = (String) subList.get(0);
            }
            int numCars;
            if (c.getNumCars() != null)
                numCars = c.getNumCars();
            else
                numCars = 0;
            int numEngines;
            if (c.getNumEngines() != null) // in Arrow testing sometimes the engine unitNumber was null
                                           // causing a null num-engines
                numEngines = c.getNumEngines();
            else
                numEngines = 0;
            consist = new com.amtrak.rdt.db.consist.Consist();
            consist.setTrainId(trainId);
            consist.setTerritoryId(getTerritoryId());
            consist.setEngineNum(engineNum);
            consist.setNumOfCars(new Integer(numCars));
            consist.setNumOfEngs(new Integer(numEngines));
            try {
                consistTable.insertConsist(consist);
                if (getLogger().isDebugEnabled()) {
                    getLogger().debug(
                            "Inserted consist: " + trainName + " " + rrAbbr
                                    + " " + StringUtil.timestampToString(ts)
                                    + " " + consist.getTrainId() + " "
                                    + consist.getTerritoryId() + " "
                                    + consist.getEngineNum() + " "
                                    + consist.getNumOfCars() + " "
                                    + consist.getNumOfEngs());
                }
            } catch (DataAccessException e) {
                dbError("Error inserting consist: " + trainName + " " + rrAbbr
                        + " " + StringUtil.timestampToString(ts) + " "
                        + consist.getTrainId() + " " + consist.getTerritoryId()
                        + " " + consist.getEngineNum() + " "
                        + consist.getNumOfCars() + " " + consist.getNumOfEngs()
                        + ": " + e.getMessage(), e);
                throw e;
            }
        }

    }

    /**
     * Insert the method's description here. Creation date: (12/12/2002 2:14:01
     * PM)
     * 
     * @param trainInfo
     *                  com.amtrak.messages.TrainInfo
     * @param trainId
     *                  java.lang.Integer
     */
    protected void insertCrew(TrainInfo trainInfo, Integer trainId)
            throws DataAccessException {

        String trainName = trainInfo.getTrainName();
        String rrAbbr = translateRRCompany(trainInfo);
        Timestamp ts = TSUtil.createTimestamp(trainInfo.getRunDate());

        List list = trainInfo.getCrew();
        for (int i = 0; i < list.size(); i++) {
            com.amtrak.messages.Crew c = (com.amtrak.messages.Crew) list.get(i);
            // we are interested only in engineers and conductors
            String craft = c.getCraft();
            CrewAssignment crewAssignment = new CrewAssignment();
            if (craft.equals("C")) {
                crewAssignment.setJob(CrewAssignment.JOB_CONDUCTOR);
            } else if (craft.equals("E")) {
                crewAssignment.setJob(CrewAssignment.JOB_ENGINEER);
            } else {
                // and we don't expect to find anything except engineers and
                // conductors
                getLogger().error(
                        "Programming error: " + trainName + " " + rrAbbr + " "
                                + StringUtil.timestampToString(ts) + " "
                                + ": unknown craft in TrainInfo message: "
                                + craft);
                continue;
            }
            crewAssignment.setTrainId(trainId);
            crewAssignment.setTerritoryId(getTerritoryId());
            if (c.getSignupTime() != null) {
                crewAssignment.setTimeOnDuty(TSUtil.createTimestamp(c
                        .getSignupTime()));
            } else {
                crewAssignment.setTimeOnDuty(ZERO_TIMESTAMP);
            }
            crewAssignment.setName(formatName(c.getFullName()));
            try {
                crewAssignmentTable.insertCrewAssignment(crewAssignment);
                if (getLogger().isDebugEnabled()) {
                    getLogger().debug(
                            "Inserted crew assignment: " + trainName + " "
                                    + rrAbbr + " "
                                    + StringUtil.timestampToString(ts) + " "
                                    + crewAssignment.getTrainId() + " "
                                    + crewAssignment.getTerritoryId() + " "
                                    + crewAssignment.getName() + " "
                                    + crewAssignment.getJob() + " "
                                    + crewAssignment.getTimeOnDuty());
                }
            } catch (DataAccessException e) {
                dbError("Error inserting crew assignment: " + trainName + " "
                        + rrAbbr + " " + StringUtil.timestampToString(ts) + " "
                        + crewAssignment.getTrainId() + " "
                        + crewAssignment.getTerritoryId() + " "
                        + crewAssignment.getName() + " "
                        + crewAssignment.getJob() + " "
                        + crewAssignment.getTimeOnDuty() + ": "
                        + e.getMessage(), e);
                throw e;
            }
        }

    }

    /**
     * Insert the method's description here. Creation date: (12/12/2002 2:14:01
     * PM)
     * 
     * @param trainInfo
     *                  com.amtrak.messages.TrainInfo
     * @param trainId
     *                  java.lang.Integer
     */
    protected void insertOsAndLastOs(TrainInfo trainInfo, Integer trainId)
            throws DataAccessException {

        String trainName = trainInfo.getTrainName();
        String rrAbbr = translateRRCompany(trainInfo);
        Timestamp ts = TSUtil.createTimestamp(trainInfo.getRunDate());

        com.amtrak.messages.OSTime latestOs = null;
        Integer locationId = null;
        Integer trackId = null;
        String direction = OsTimeSched.DIR_UNKNOWN;

        // we need to merge the information in the <OSTime> and <Schedule>
        // groups.
        // first, create OSTimeSched records for every Schedule entry and save
        // them
        // in mergeRecords;
        mergedRecords.clear();
        List list = trainInfo.getScheduleTime();
        for (int i = 0; i < list.size(); i++) {
            OSTime os = (OSTime) list.get(i);
            Location l = locationTable.findByTerritoryAndName(getTerritoryId(),
                    os.getLocation());
            if (l == null) {
                addInvalidLocation(os.getLocation());
                getLogger().info(
                        "Unable to insert sched os time train, invalid location: "
                                + trainName + " " + rrAbbr + " "
                                + StringUtil.timestampToString(ts) + " "
                                + os.getLocation());
                continue;
            }

            OsTimeSched osTime = new OsTimeSched();
            osTime.setTrainId(trainId);
            osTime.setLocationId(l.getLocationId());
            osTime.setSchedTime(TSUtil.createTimestamp(os.getTime()));
            osTime.setActTime(ZERO_TIMESTAMP);
            osTime.setTrackId(null);
            osTime.setDir(OsTimeSched.DIR_UNKNOWN);
            osTime.setAutomatic(OsTimeSched.MANUAL);
            mergedRecords.put(osTime.getLocationId(), osTime);

            if (getLogger().isDebugEnabled()) {
                getLogger().debug(
                        "Added scheduled information for " + trainName + " "
                                + l.getLocationName());
            }
        }

        // now read the actual OS Times
        list = trainInfo.getOSTime();
        for (int i = 0; i < list.size(); i++) {
            com.amtrak.messages.OSTime os = (com.amtrak.messages.OSTime) list
                    .get(i);

            // get the location id
            Location l = locationTable.findByTerritoryAndName(getTerritoryId(),
                    os.getLocation());
            if (l == null) {
                addInvalidLocation(os.getLocation());
                // UN-3070 - Skip error messages for "Departure" OS Locations
                if (os.getLocation().endsWith(" D"))
                    continue;

                String msg = String.format("Unable to insert act os time train, invalid location: %s %s %s %s",
                        trainName,
                        rrAbbr,
                        StringUtil.timestampToString(ts),
                        os.getLocation());
                getLogger().info(msg);

                continue;
            }

            // see if we have the record already started with the scheduled
            // time.
            OsTimeSched osTime = (OsTimeSched) mergedRecords.get(l
                    .getLocationId());
            if (osTime == null) {
                osTime = new OsTimeSched();
                osTime.setTrainId(trainId);
                osTime.setLocationId(l.getLocationId());
                osTime.setSchedTime(ZERO_TIMESTAMP);
                if (getLogger().isDebugEnabled()) {
                    getLogger().debug(
                            "Creating a new OSTimeSched for " + trainName + " "
                                    + l.getLocationName()
                                    + " - no schedule info found");
                }

            } else {
                if (getLogger().isDebugEnabled()) {
                    getLogger().debug(
                            "Merging OS information with schedule for "
                                    + trainName + " " + l.getLocationName());
                }
            }

            // either way, we got it. Now fill in the rest of the information
            // ...
            Track trk = trackTable.findByLocationAndName(l.getLocationId(), os
                    .getTrack());
            if (trk == null) {
                addInvalidTrack(l.getLocationName(), os.getTrack());
                getLogger().info(
                        "Unable to insert os time, invalid track: " + trainName
                                + " " + rrAbbr + " "
                                + StringUtil.timestampToString(ts) + " "
                                + os.getLocation() + " " + os.getTrack());
                continue;
            }
            osTime.setTrackId(trk.getTrackId());
            if (os.isManual()) {
                osTime.setAutomatic(OsTimeSched.MANUAL);
            } else {
                osTime.setAutomatic(OsTimeSched.AUTOMATIC);
            }
            osTime.setActTime(TSUtil.createTimestamp(os.getTime()));
            osTime.setDir(OsTimeSched.DIR_UNKNOWN);
            String dir = trainInfo.getDirection().value();
            // we expect one direction, but it is optional
            if (dir != null) {
                if (dir.equalsIgnoreCase("NORTH")) {
                    osTime.setDir(OsTimeSched.DIR_NORTH);
                } else if (dir.equalsIgnoreCase("EAST")) {
                    osTime.setDir(OsTimeSched.DIR_EAST);
                } else if (dir.equalsIgnoreCase("SOUTH")) {
                    osTime.setDir(OsTimeSched.DIR_SOUTH);
                } else if (dir.equalsIgnoreCase("WEST")) {
                    osTime.setDir(OsTimeSched.DIR_WEST);
                }
            }
            if (latestOs == null) {
                latestOs = os;
                locationId = l.getLocationId();
                trackId = osTime.getTrackId();
                direction = osTime.getDir();
            } else if (!(latestOs.getTime().after(os.getTime()))) {
                latestOs = os;
                locationId = l.getLocationId();
                trackId = osTime.getTrackId();
                direction = osTime.getDir();
            }

            // just add it to the merge records (replacing the one there, if
            // there was one
            mergedRecords.put(l.getLocationId(), osTime);
        }
        Iterator iter = mergedRecords.values().iterator();
        while (iter.hasNext()) {
            OsTimeSched osTime = (OsTimeSched) iter.next();
            try {
                osTimeSchedTable.insertOsTimeSched(osTime);
                if (getLogger().isDebugEnabled()) {
                    getLogger().debug(
                            "Inserted os time: "
                                    + trainName
                                    + " "
                                    + rrAbbr
                                    + " "
                                    + StringUtil.timestampToString(ts)
                                    + " "
                                    + osTime.getTrainId()
                                    + " "
                                    + osTime.getTrackId()
                                    + " "
                                    + StringUtil.timestampToString(osTime
                                            .getActTime())
                                    + " "
                                    + osTime.getDir());
                }
            } catch (DataAccessException e) {
                dbError("Error inserting os time: " + trainName + " " + rrAbbr
                        + " " + StringUtil.timestampToString(ts) + " "
                        + osTime.getTrainId() + " " + osTime.getTrackId() + " "
                        + StringUtil.timestampToString(osTime.getActTime())
                        + " " + osTime.getDir() + ": " + e.getMessage(), e);
                throw e;
            }
        }

        // now update the train status records with the OS information
        if ((latestOs != null) || (trainInfo.getEntryTime() != null)
                || (trainInfo.getExitTime() != null)) {
            insertTrainStatus(trainInfo, trainId, latestOs, locationId, trackId);
        }

    }

    /**
     * Insert the method's description here. Creation date: (12/12/2002 2:14:01
     * PM)
     * 
     * @param trainInfo
     *                  com.amtrak.messages.TrainInfo
     * @param trainId
     *                  java.lang.Integer
     */
    protected void insertReportedTrain(TrainInfo trainInfo, Integer trainId)
            throws DataAccessException {

        String trainName = trainInfo.getTrainName();
        String rrAbbr = translateRRCompany(trainInfo);
        Timestamp ts = TSUtil.createTimestamp(trainInfo.getRunDate());

        OSTime r = trainInfo.getReportTime();
        // for (int i=0; i<list.size(); i++) {
        if (r != null) {
            // com.amtrak.messages.ReportTime r =
            // (com.amtrak.messages.ReportTime) list.get(i);
            ReportedTrain reportedTrain = new ReportedTrain();
            reportedTrain.setTrainId(trainId);
            // get the location id
            Location l = locationTable.findByTerritoryAndName(getTerritoryId(),
                    r.getLocation());
            if (l == null) {
                addInvalidLocation(l.locationName);
                getLogger().info(
                        "Unable to insert reported train, invalid location: "
                                + trainName + " " + rrAbbr + " "
                                + StringUtil.timestampToString(ts) + " "
                                + r.getLocation());
                return;
            }
            reportedTrain.setLocationId(l.getLocationId());
            // get the track id
            Track trk = trackTable.findByLocationAndName(l.getLocationId(), r
                    .getTrack());
            if (trk == null) {
                addInvalidTrack(l.getLocationName(), r.getTrack());
                getLogger().info(
                        "Unable to insert reported train, invalid track: "
                                + trainName + " " + rrAbbr + " "
                                + StringUtil.timestampToString(ts) + " "
                                + r.getLocation() + " " + r.getTrack());
                return;
            }
            reportedTrain.setTrackId(trk.getTrackId());
            reportedTrain.setTime(TSUtil.createTimestamp(r.getTime()));

            // set the stati fields based upon "pending"
            Calendar c = Calendar.getInstance();
            String now = TIME_FORMAT.format(c.getTime());
            try {
                reportedTrainTable.insertReportedTrain(reportedTrain);
                if (getLogger().isDebugEnabled()) {
                    getLogger().debug(
                            "Inserted reported train: "
                                    + trainName
                                    + " "
                                    + rrAbbr
                                    + " "
                                    + StringUtil.timestampToString(ts)
                                    + " "
                                    + reportedTrain.getTrainId()
                                    + " "
                                    + reportedTrain.getLocationId()
                                    + " "
                                    + reportedTrain.getTrackId()
                                    + " "
                                    + StringUtil
                                            .timestampToString(reportedTrain
                                                    .getTime()));
                }
            } catch (DataAccessException e) {
                dbError("Error inserting reported train: " + trainName + " "
                        + rrAbbr + " " + StringUtil.timestampToString(ts) + " "
                        + reportedTrain.getTrainId() + " "
                        + reportedTrain.getLocationId() + " "
                        + reportedTrain.getTrackId() + " "
                        + StringUtil.timestampToString(reportedTrain.getTime())
                        + ": " + e.getMessage(), e);
                throw e;
            }
        }

    }

    /**
     * Insert the method's description here. Creation date: (12/12/2002 2:14:01
     * PM)
     * 
     * @param trainInfo
     *                  com.amtrak.messages.TrainInfo
     * @param trainId
     *                  java.lang.Integer
     */
    protected void insertTrain(TrainInfo trainInfo, Integer trainId)
            throws DataAccessException {

        Train train = new Train();
        train.setTrainId(trainId);
        train.setUniqueTrainId(trainInfo.getTrainID());
        train.setTrainName(trainInfo.getTrainName());
        train.setRrAbbr(translateRRCompany(trainInfo));
        Timestamp ts = TSUtil.createTimestamp(trainInfo.getRunDate());
        train.setRunDate(ts);

        train.setDir(Train.DIR_UNKNOWN);
        if (trainInfo.getDirection() != null) {
            switch (trainInfo.getDirection().value().trim().toUpperCase().charAt(0)) {
                case 'N':
                    train.setDir(Train.DIR_NORTH);
                    break;
                case 'S':
                    train.setDir(Train.DIR_SOUTH);
                    break;
                case 'E':
                    train.setDir(Train.DIR_EAST);
                    break;
                case 'W':
                    train.setDir(Train.DIR_WEST);
                    break;

                default:
                    if (trainInfo.getDirection().value().equalsIgnoreCase("Unknown")) {
                        getLogger().debug(
                                "Skipping insert of "
                                        + trainInfo.getTrainName()
                                        + " - does not have a direction");
                        return;
                    }
                    getLogger().error(
                            "insertTrain(): Invalid direction ("
                                    + trainInfo.getDirection() + ") passed");
                    break;
            }
        }

        train.setTrainType(DEFAULT_TRAIN_TYPE);

        try {
            trainTable.insertTrain(train);
            if (getLogger().isDebugEnabled()) {
                getLogger().debug(
                        "Inserted train: "
                                + train.getTrainId()
                                + " "
                                + train.getTrainName()
                                + " "
                                + train.getRrAbbr()
                                + " "
                                + StringUtil.timestampToString(train
                                        .getRunDate()));
            }
        } catch (DataAccessException e) {
            dbError("Unable to insert train: " + train.getTrainId() + " "
                    + train.getTrainName() + " " + train.getRrAbbr() + " "
                    + StringUtil.timestampToString(train.getRunDate()) + ": "
                    + e.getMessage(), e);
            throw e;

        }
    }

    /**
     * Insert database entries using given TrainInfo. Use the next available
     * trainId. Creation date: (12/12/2002 7:32:03 AM)
     * 
     * @param trainInfo
     *                  com.amtrak.messages.TrainInfo
     */
    protected Integer insertTrainInfo(TrainInfo trainInfo)
            throws DataAccessException {
        Integer trainId = null;
        try {
            trainId = new Integer(trainTable.getNextTrainId());
            insertTrainInfo(trainInfo, trainId);
        } catch (DataAccessException e) {
            String trainName = trainInfo.getTrainName();
            String rrAbbr = translateRRCompany(trainInfo);
            Timestamp ts = TSUtil.createTimestamp(trainInfo.getRunDate());
            dbError("Error inserting train info: " + trainName + " " + rrAbbr
                    + " " + StringUtil.timestampToString(ts) + " "
                    + e.getMessage(), e);
        }
        return trainId;
    }

    /**
     * Insert database entries using given TrainInfo and the given trainId.
     * 
     * @param trainInfo-   the information to be inserted.
     * @param trainid      - the train id to be inserted.
     * @param enteredTrain - the entered train information to be merged.
     */
    protected void insertTrainInfo(TrainInfo trainInfo, Integer trainId)
            throws DataAccessException {

        // insert row into Train
        insertTrain(trainInfo, trainId);

        // insert rows into CrewAssignment
        insertCrew(trainInfo, trainId);

        // insert rows into Consist
        insertConsist(trainInfo, trainId);

        // insert rows into ReportedTrain
        insertReportedTrain(trainInfo, trainId);

        // insert rows into OsTime and LastOs
        insertOsAndLastOs(trainInfo, trainId);

    }

    /**
     * Insert the method's description here. Creation date: (12/12/2002 2:14:01
     * PM)
     * 
     * @param trainInfo
     *                  com.amtrak.messages.TrainInfo
     * @param trainId
     *                  java.lang.Integer
     */
    protected void insertTrainStatus(TrainInfo trainInfo, Integer trainId,
            OSTime os, Integer locationId, Integer trackId)
            throws DataAccessException {

        String trainName = trainInfo.getTrainName();
        String rrAbbr = translateRRCompany(trainInfo);
        Timestamp ts = TSUtil.createTimestamp(trainInfo.getRunDate());

        TrainStatus trainStatus = new TrainStatus();
        trainStatus.setTrainId(trainId);
        trainStatus.setTerritoryId(getTerritoryId());

        java.sql.Timestamp entryTime = ZERO_TIMESTAMP; // SPR-5 5/6/2009
        if (trainInfo.getEntryTime() != null) {
            entryTime = TSUtil.createTimestamp(trainInfo.getEntryTime());
        }
        trainStatus.setEntryTime(entryTime);

        java.sql.Timestamp exitTime = ZERO_TIMESTAMP; // SPR-5 5/6/2009
        if (trainInfo.getExitTime() != null) {
            exitTime = TSUtil.createTimestamp(trainInfo.getExitTime());
        }
        trainStatus.setExitTime(exitTime);

        if (os != null) {
            trainStatus.setLocationId(locationId);
            trainStatus.setTrackId(trackId);
            trainStatus.setLastOSTime(TSUtil.createTimestamp(os.getTime()));
        } else {
            trainStatus.setLocationId(null);
            trainStatus.setTrackId(null);
            trainStatus.setLastOSTime(null);
        }

        if (trainInfo.getTrainStatus().value().equals("Active")) {
            trainStatus.setOffTerrFlag(TrainStatus.OFF_TERR_FALSE);
            getLogger().debug("trainInfo.getTrainStatus setting to OFF_TERR_FALSE");
            // los.setOffTerrFlag(LastOs.OFF_TERR_TRUE);
        } else {
            trainStatus.setOffTerrFlag(TrainStatus.OFF_TERR_TRUE);
            getLogger().debug("trainInfo.getTrainStatus setting to OFF_TERR_TRUE");
        }

        // UT-486 LastOSTime cannot be NULL
        if (trainStatus.getLastOSTime() == null) {
            String msg = String.format("Skipping NULL LastOSTime for: %s %s %s %s",
                    trainName,
                    rrAbbr,
                    StringUtil.timestampToString(ts),
                    trainStatus.getTrainId());
            getLogger().debug(msg);
            return;
        }

        try {
            trainStatusTable.insertTrainStatus(trainStatus);

            getLogger().debug(
                    "Inserted train status: " + trainName + " " + rrAbbr
                            + " " + StringUtil.timestampToString(ts));
        } catch (DataAccessException e) {
            String msg = String.format("Error inserting last os: %s %s %s %s: %s",
                    trainName,
                    rrAbbr,
                    StringUtil.timestampToString(ts),
                    trainStatus.getTrainId(),
                    e.getMessage());
            dbError(msg, e, false);
            throw e;
        }
    }

    /**
     * Insert the method's description here. Creation date: (12/12/2002 9:20:49
     * AM)
     */
    protected void openTables() {
        try {
            territoryTable = AccessModelFactory
                    .getTerritoryAccessModel(AccessModel.READ_ONLY);
        } catch (DataAccessException e) {
            getLogger().fatal("Unable to open Territory table", e);
            System.exit(1);
        }

        try {
            trackTable = AccessModelFactory
                    .getTrackAccessModel(AccessModel.READ_ONLY);
        } catch (DataAccessException e) {
            getLogger().fatal("Unable to open Track table", e);
            System.exit(1);
        }

        try {
            locationTable = AccessModelFactory
                    .getLocationAccessModel(AccessModel.READ_ONLY);
        } catch (DataAccessException e) {
            getLogger().fatal("Unable to open Location table", e);
            System.exit(1);
        }

        try {
            trainTable = AccessModelFactory
                    .getTrainAccessModel(AccessModel.UPDATE);
        } catch (DataAccessException e) {
            getLogger().fatal("Unable to open Train table", e);
            System.exit(1);
        }

        try {
            consistTable = AccessModelFactory
                    .getConsistAccessModel(AccessModel.UPDATE);
        } catch (DataAccessException e) {
            getLogger().fatal("Unable to open Consist table", e);
            System.exit(1);
        }

        try {
            crewAssignmentTable = AccessModelFactory
                    .getCrewAssignmentAccessModel(AccessModel.UPDATE);
        } catch (DataAccessException e) {
            getLogger().fatal("Unable to open CrewAssignment table", e);
            System.exit(1);
        }

        try {
            reportedTrainTable = AccessModelFactory
                    .getReportedTrainAccessModel(AccessModel.UPDATE);
        } catch (DataAccessException e) {
            getLogger().fatal("Unable to open ReportedTrain table", e);
            System.exit(1);
        }

        try {
            osTimeSchedTable = AccessModelFactory
                    .getOsTimeSchedAccessModel(AccessModel.UPDATE);
        } catch (DataAccessException e) {
            getLogger().fatal("Unable to open OsTime table", e);
            System.exit(1);
        }

        try {
            trainStatusTable = AccessModelFactory
                    .getTrainStatusAccessModel(AccessModel.UPDATE);
        } catch (DataAccessException e) {
            getLogger().fatal("Unable to open LastOs table", e);
            System.exit(1);
        }

        try {
            railRoadTable = AccessModelFactory
                    .getRailroadAccessModel(AccessModel.READ_ONLY);
        } catch (DataAccessException e) {
            getLogger().fatal("Unable to open RailRoad table", e);
            System.exit(1);
        }

        try {
            pendingTrainReportTable = AccessModelFactory
                    .getPendingTrainReportAccessModel(AccessModel.UPDATE);
        } catch (DataAccessException e) {
            getLogger().fatal("Unable to open PendingTrainReport table", e);
            System.exit(1);
        }

    }

    /**
     * Insert the method's description here. Creation date: (12/12/2002 8:05:05
     * AM)
     * 
     * @param newTerritoryId
     *                       java.lang.Integer
     */
    protected void setTerritoryId(java.lang.Integer newTerritoryId) {
        territoryId = newTerritoryId;
    }

    /**
     * Sets the territoryName property (java.lang.String) value.
     * 
     * @param territoryName
     *                      The new value for the property.
     * @see #getTerritoryName
     */
    public void setTerritoryName(java.lang.String territoryName) {
        fieldTerritoryName = territoryName;
    }

    /**
     * Extracts and translates the RRCompany from the TrainInfo message.
     * 
     * @return java.lang.String
     * @param trainInfo
     *                  com.amtrak.messages.TrainInfo
     */
    public String translateRRCompany(TrainInfo trainInfo) {

        if (trainInfo.getRRCompany() != null && !trainInfo.getRRCompany().equalsIgnoreCase("Unknown")) {
            return railRoadTable.translateRRCompany(trainInfo.getRRCompany());
        } else {
            getLogger().warn(
                    "No railroad information passed for "
                            + trainInfo.getTrainName());
            return "   ";
        }

    }

    /**
     * Updates the last update time.
     */
    protected void updateLastUpdateTime() {

        try {
            trainTable.updateLastUpdateTime();
        } catch (DataAccessException e) {
            getLogger().error(
                    "Unable to update the last updated time for the database",
                    e);
        }

    }

    private static void addInvalidLocation(String locName) {
        if (invalidLocations.get().add(locName)) {
            logger.warn(String.format("Adding new invalid Location '%s'", locName));
            String locs = invalidLocations.get().stream().collect(Collectors.joining(", "));
            logger.warn(String.format("All invalid Locations:\n%s", locs));
        }
    }

    private static void addInvalidTrack(String locName, String track) {
        String trkloc = String.format("%s@%s", locName, track);
        if (invalidTracks.get().add(locName)) {
            logger.warn(String.format("Adding new invalid Track '%s'", trkloc));
            String trks = invalidTracks.get().stream().collect(Collectors.joining(", "));
            logger.warn(String.format("All invalid Tracks:\n%s", trks));
        }
    }
}
