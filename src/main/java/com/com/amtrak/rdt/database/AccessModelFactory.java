package com.amtrak.rdt.database;

import com.amtrak.rdt.db.ostimesched.*;
import com.amtrak.rdt.db.pendingreports.PendingTrainReportAccessModel;
import com.amtrak.rdt.db.pendingreports.PendingTrainReportSQLAccessModel;
import com.amtrak.rdt.db.trainstatus.*;
import com.amtrak.rdt.entity.track.*;
import com.amtrak.rdt.entity.location.*;
import com.amtrak.rdt.entity.territory.*;
import com.amtrak.rdt.db.reportedtrain.*;
import com.amtrak.rdt.db.crewassignment.*;
import com.amtrak.rdt.db.consist.*;
import com.amtrak.rdt.db.train.*;
import com.amtrak.accessmodel.*;
import com.amtrak.rdt.entity.railroad.*;

/**
 * Insert the type's description here. Creation date: (12/10/2002 4:08:10 PM)
 * 
 * @author:
 */
public class AccessModelFactory {
    /**
     * Insert the method's description here. Creation date: (3/6/2001 10:29:34
     * AM)
     */
    public static ReportedTrainAccessModel getReportedTrainAccessModel(int mode)
            throws DataAccessException {
        ReportedTrainAccessModel table = null;
        ReportedTrainSQLAccessModel reportedTrainSQLTable = null;
        switch (mode) {
            case AccessModel.MEMORY_READ_ONLY:
                reportedTrainSQLTable = new ReportedTrainSQLAccessModel(factory);
                table = reportedTrainSQLTable;
                //table.importPersistentData(railroadSQLTable);
                break;
            case AccessModel.READ_ONLY:
                reportedTrainSQLTable = new ReportedTrainSQLAccessModel(factory);
                table = reportedTrainSQLTable;
                break;
            case AccessModel.UPDATE:
                reportedTrainSQLTable = new ReportedTrainSQLAccessModel(factory);
                table = reportedTrainSQLTable;
                break;
            default:
                throw new DataAccessException(
                        "ReportedTrain table access mode not supported: "
                                + stringModeName(mode));
        }
        return table;
    }

    public static final String RDT_DATABASE_LOGICAL_NAME = "AMTRAK-RDT";

    private static final AccessModelFactory factory = new AccessModelFactory();

    /**
     * AccessModelFactory constructor comment.
     */
    private AccessModelFactory() {
        super();
    }

    /**
     * Insert the method's description here. Creation date: (3/6/2001 10:29:34
     * AM)
     */
    public static ConsistAccessModel getConsistAccessModel(int mode)
            throws DataAccessException {
        ConsistAccessModel table = null;
        ConsistSQLAccessModel consistSQLTable = null;
        switch (mode) {
            case AccessModel.MEMORY_READ_ONLY:
                consistSQLTable = new ConsistSQLAccessModel(factory);
                table = consistSQLTable;
                //table.importPersistentData(railroadSQLTable);
                break;
            case AccessModel.READ_ONLY:
                consistSQLTable = new ConsistSQLAccessModel(factory);
                table = consistSQLTable;
                break;
            case AccessModel.UPDATE:
                consistSQLTable = new ConsistSQLAccessModel(factory);
                table = consistSQLTable;
                break;
            default:
                throw new DataAccessException(
                        "Consist table access mode not supported: "
                                + stringModeName(mode));
        }
        return table;
    }

    /**
     * Insert the method's description here. Creation date: (3/6/2001 10:29:34
     * AM)
     */
    public static CrewAssignmentAccessModel getCrewAssignmentAccessModel(
            int mode) throws DataAccessException {
        CrewAssignmentAccessModel table = null;
        CrewAssignmentSQLAccessModel crewAssignmentSQLTable = null;
        switch (mode) {
            case AccessModel.MEMORY_READ_ONLY:
                crewAssignmentSQLTable = new CrewAssignmentSQLAccessModel(
                        factory);
                table = crewAssignmentSQLTable;
                //table.importPersistentData(railroadSQLTable);
                break;
            case AccessModel.READ_ONLY:
                crewAssignmentSQLTable = new CrewAssignmentSQLAccessModel(
                        factory);
                table = crewAssignmentSQLTable;
                break;
            case AccessModel.UPDATE:
                crewAssignmentSQLTable = new CrewAssignmentSQLAccessModel(
                        factory);
                table = crewAssignmentSQLTable;
                break;
            default:
                throw new DataAccessException(
                        "CrewAssignment table access mode not supported: "
                                + stringModeName(mode));
        }
        return table;
    }

    /**
     * Insert the method's description here. Creation date: (3/6/2001 10:29:34
     * AM)
     */
    public static LocationAccessModel getLocationAccessModel(int mode)
            throws DataAccessException {
        LocationAccessModel table = null;
        LocationSQLAccessModel locationSQLTable = null;
        switch (mode) {
            case AccessModel.MEMORY_READ_ONLY:
                locationSQLTable = new LocationSQLAccessModel(factory);
                table = locationSQLTable;
                //table.importPersistentData(locationSQLTable);
                break;
            case AccessModel.READ_ONLY:
                locationSQLTable = new LocationSQLAccessModel(factory);
                table = locationSQLTable;
                break;
            default:
                throw new DataAccessException(
                        "Location table access mode not supported: "
                                + stringModeName(mode));
        }
        return table;
    }

    /**
     * Insert the method's description here. Creation date: (3/6/2001 10:29:34
     * AM)
     */
    public static OsTimeSchedAccessModel getOsTimeSchedAccessModel(int mode)
            throws DataAccessException {
        OsTimeSchedAccessModel table = null;
        OsTimeSchedSQLAccessModel osTimeSchedSQLTable = null;
        switch (mode) {
            case AccessModel.MEMORY_READ_ONLY:
                osTimeSchedSQLTable = new OsTimeSchedSQLAccessModel(factory);
                table = osTimeSchedSQLTable;
                //table.importPersistentData(railroadSQLTable);
                break;
            case AccessModel.READ_ONLY:
                osTimeSchedSQLTable = new OsTimeSchedSQLAccessModel(factory);
                table = osTimeSchedSQLTable;
                break;
            case AccessModel.UPDATE:
                osTimeSchedSQLTable = new OsTimeSchedSQLAccessModel(factory);
                table = osTimeSchedSQLTable;
                break;
            default:
                throw new DataAccessException(
                        "OsTime table access mode not supported: "
                                + stringModeName(mode));
        }
        return table;
    }

    /**
     * Insert the method's description here. Creation date: (3/6/2001 10:29:34
     * AM)
     */
    public static RailroadAccessModel getRailroadAccessModel(int mode)
            throws DataAccessException {
        RailroadAccessModel table = null;
        RailroadSQLAccessModel railroadSQLTable = null;
        switch (mode) {
            case AccessModel.MEMORY_READ_ONLY:
                railroadSQLTable = new RailroadSQLAccessModel(factory);
                table = railroadSQLTable;
                //table.importPersistentData(railroadSQLTable);
                break;
            case AccessModel.READ_ONLY:
                railroadSQLTable = new RailroadSQLAccessModel(factory);
                table = railroadSQLTable;
                break;
            default:
                throw new DataAccessException(
                        "Railroad table access mode not supported: "
                                + stringModeName(mode));
        }
        return table;
    }

    /**
     * Gets the PendingTrainReportAccessModel
     */
    public static PendingTrainReportAccessModel getPendingTrainReportAccessModel(
            int mode) throws DataAccessException {
        PendingTrainReportAccessModel table = null;
        PendingTrainReportSQLAccessModel sqlTable = null;
        switch (mode) {
            case AccessModel.MEMORY_READ_ONLY:
            case AccessModel.READ_ONLY:
            case AccessModel.UPDATE:
                sqlTable = new PendingTrainReportSQLAccessModel(factory);
                table = sqlTable;
                break;
            default:
                throw new DataAccessException(
                        "PendingTrainReport table access mode not supported: "
                                + stringModeName(mode));
        }
        return table;
    }

    /**
     * Insert the method's description here. Creation date: (3/6/2001 10:29:34
     * AM)
     */
    public static TerritoryAccessModel getTerritoryAccessModel(int mode)
            throws DataAccessException {
        TerritoryAccessModel table = null;
        TerritorySQLAccessModel territorySQLTable = null;
        switch (mode) {
            case AccessModel.MEMORY_READ_ONLY:
                territorySQLTable = new TerritorySQLAccessModel(factory);
                table = territorySQLTable;
                //table.importPersistentData(territorySQLTable);
                break;
            case AccessModel.READ_ONLY:
                territorySQLTable = new TerritorySQLAccessModel(factory);
                table = territorySQLTable;
                break;
            default:
                throw new DataAccessException(
                        "Territory table access mode not supported: "
                                + stringModeName(mode));
        }
        return table;
    }

    /**
     * Insert the method's description here. Creation date: (3/6/2001 10:29:34
     * AM)
     */
    public static TrackAccessModel getTrackAccessModel(int mode)
            throws DataAccessException {
        TrackAccessModel table = null;
        TrackSQLAccessModel trackSQLTable = null;
        switch (mode) {
            case AccessModel.MEMORY_READ_ONLY:
                trackSQLTable = new TrackSQLAccessModel(factory);
                table = trackSQLTable;
                //table.importPersistentData(trackSQLTable);
                break;
            case AccessModel.READ_ONLY:
                trackSQLTable = new TrackSQLAccessModel(factory);
                table = trackSQLTable;
                break;
            default:
                throw new DataAccessException(
                        "Track table access mode not supported: "
                                + stringModeName(mode));
        }
        return table;
    }

    /**
     * Insert the method's description here. Creation date: (3/6/2001 10:29:34
     * AM)
     */
    public static TrainAccessModel getTrainAccessModel(int mode)
            throws DataAccessException {
        TrainAccessModel table = null;
        TrainSQLAccessModel trainSQLTable = null;
        switch (mode) {
            case AccessModel.MEMORY_READ_ONLY:
                trainSQLTable = new TrainSQLAccessModel(factory);
                table = trainSQLTable;
                //table.importPersistentData(railroadSQLTable);
                break;
            case AccessModel.READ_ONLY:
                trainSQLTable = new TrainSQLAccessModel(factory);
                table = trainSQLTable;
                break;
            case AccessModel.UPDATE:
                trainSQLTable = new TrainSQLAccessModel(factory);
                table = trainSQLTable;
                break;
            default:
                throw new DataAccessException(
                        "Train table access mode not supported: "
                                + stringModeName(mode));
        }
        return table;
    }

    /**
     * Insert the method's description here. Creation date: (3/6/2001 10:29:34
     * AM)
     */
    public static TrainStatusAccessModel getTrainStatusAccessModel(int mode)
            throws DataAccessException {
        TrainStatusAccessModel table = null;
        TrainStatusSQLAccessModel lastOsSQLTable = null;
        switch (mode) {
            case AccessModel.MEMORY_READ_ONLY:
                lastOsSQLTable = new TrainStatusSQLAccessModel(factory);
                table = lastOsSQLTable;
                //table.importPersistentData(railroadSQLTable);
                break;
            case AccessModel.READ_ONLY:
                lastOsSQLTable = new TrainStatusSQLAccessModel(factory);
                table = lastOsSQLTable;
                break;
            case AccessModel.UPDATE:
                lastOsSQLTable = new TrainStatusSQLAccessModel(factory);
                table = lastOsSQLTable;
                break;
            default:
                throw new DataAccessException(
                        "TrainStatus table access mode not supported: "
                                + stringModeName(mode));
        }
        return table;
    }

    /**
     * Insert the method's description here. Creation date: (3/16/2001 1:05:35
     * PM)
     * 
     * @return java.lang.String
     * @param accessMode
     *                  int
     */
    public static String stringModeName(int accessMode) {
        switch (accessMode) {
            case 1:
                return "MEMORY_READ_ONLY";
            case 2:
                return "MEMORY_UPDATE";
            case 3:
                return "READ_ONLY";
            case 4:
                return "UPDATE";
            case 5:
                return "PERSISTENT";
            case 6:
                return "MEMORY_ONLY";
            default:
                return "Access mode not recognized: " + accessMode;
        }
    }

}
