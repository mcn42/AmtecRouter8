/*
* Revision History
*-------------------------------------------------------------------------------
*         |     |          
* DATE    |AUTH.|SPR   |   COMMENT
*         |     |          
*-------------------------------------------------------------------------------
* 04/13/15|PJA  |U266  |Handle configurable territory
* 04/24/17|BB   |U565  |Changes for JAXB 2.0
* 12/08/17|BB   |U638  |add .value() to getTrainStatus calls
*
* True Info: %W% %G% (%H%) %U% 
 */
package com.amtrak.rdt;

import com.amtrak.util.*;
import com.amtrak.accessmodel.*;
import com.amtrak.database.*;
import com.amtrak.messages.*;
import com.amtrak.rdt.database.*;
import com.amtrak.rdt.db.train.*;
import com.amtrak.rdt.db.trainstatus.TrainStatus;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * Insert the type's description here. Creation date: (11/22/2002 1:40:58 PM)
 *
 * @author:
 */
public class TrainInfoProcessor extends AbstractTrainInfoProcessor {

    // UN-4963 - Identify R & T OS and Train IDs for loop direction reversal
    private static final String[] DIRECTION_TEST_NAMES = {"R", "T"};
    private static final String[] DIRECTION_TEST_TRAINS = {"NJ3706"};

    private final Set<String> directionTestInterlockings = new TreeSet<>();
    private final Set<String> directionTestTrains = new TreeSet<>();
    private final OSTimeComparator osTimeComparator = new OSTimeComparator();

    /**
     * TrainInfoProcessor constructor comment.
     *
     * @param terr
     */
    public TrainInfoProcessor(String terr) {
        super(terr);
        getLogger().info("TrainInfoProcessor: territory: "
            + terr);
        this.directionTestInterlockings.addAll(Arrays.asList(DIRECTION_TEST_NAMES));
        this.directionTestTrains.addAll(Arrays.asList(DIRECTION_TEST_TRAINS));
    }

    /**
     * Processes a message event.
     *
     * This function is called by MessageSource classes whenever a message is
     * generated.
     *
     * @param message com.amtrak.messagebean.MessageEvent - the message to be
     * processed.
     * @return
     */
    @Override
    public com.amtrak.messageevent.MessageEvent processMessage(
        com.amtrak.messageevent.MessageEvent message) {

        // extract TrainInfo
        TrainInfo trainInfo;
        try {
            trainInfo = (TrainInfo) message.getContents();
        } catch (NoMarshallableAvailable e) {
            getLogger().error("Programming error: expecting TrainInfoType", e);
            return message;
        }

        if (getLogger().isDebugEnabled()) {
            getLogger().debug("Processing train info message: " + trainInfo.getTrainName());
        }

        // only allow a single thread to have a transaction out at a time.
        synchronized (AbstractTrainInfoProcessor.class) {
            updateDatabase(trainInfo);
        }

        // the message goes no farther ... 
        fireMessageEvent(message);

        return message;
    }

    /**
     * Insert the method's description here. Creation date: (11/22/2002 1:55:24
     * PM)
     *
     * @param trainInfo com.amtrak.messages.TrainInfo
     */
    private void updateDatabase(TrainInfo trainInfo) {

        boolean trainScheduledOrDeleted = false;
        boolean trainReported = false;

        if (trainInfo == null) {
            return;
        }

        // SPR-U638 Added .value() to getTrainStatus method. Without it
        // .equals will not match "Reported".
        if (trainInfo.getTrainStatus() != null) {
            if (trainInfo.getTrainStatus().value().equals("Reported")) {
                if (trainInfo.getReportTime() != null) {
                    trainReported = true;
                } else {
                    trainScheduledOrDeleted = true;
                }
            }
        } else {
            trainScheduledOrDeleted = true;
        }

        // SPR-U638 Added .value() to getTrainStatus method. Without it
        // .equals will not match "Scheduled" or "Unknown".
        if (trainInfo.isDeleteTrain()
            || trainInfo.getTrainStatus().value().equals("Scheduled")
            || trainInfo.getTrainStatus().value().equals("Unknown")) {
            trainScheduledOrDeleted = true;
        }

        // If passed, used the train id to find the train.  Otherwise, try the trainName, rrco, rundate
        //    combination.
        Train t;
        String uniqueTrainId;
        if (trainInfo.getTrainID() != null) {
            t = trainTable.findTrain(trainInfo.getTrainID());
            uniqueTrainId = trainInfo.getTrainID();
        } else {
            t = trainTable.findTrain(
                trainInfo.getTrainName(),
                translateRRCompany(trainInfo),
                TSUtil.createTimestamp(trainInfo.getRunDate()));
            uniqueTrainId = "";

        }

        // if it is an existing exitted train, do nothing so that it stays in our database.
        if (t != null) {
            TrainStatus ts;
            ts = trainStatusTable.findTrainStatus(t);
            if ((ts != null) && ts.getOffTerrFlag().equals("1") && trainInfo.isDeleteTrain()) {
                getLogger().info("Ignored delete request for train "
                    + trainInfo.getRRCompany() + " "
                    + trainInfo.getTrainName()
                    + " - exited the territory");
                return;
            }
        }

        try {
            DBManager.getDBManager().setAutoCommit(
                AccessModelFactory.RDT_DATABASE_LOGICAL_NAME,
                false);
        } catch (DataAccessException e) {
            dbError(e.getMessage(), e);
            // can't go on
            return;
        }

        try {
            if (t != null) {
                // always delete train if found
                deleteTrainData(t);
                if (trainInfo.isDeleteTrain()) {
                    getLogger().info("Deleted train "
                        + trainInfo.getRRCompany() + " "
                        + trainInfo.getTrainName() + " "
                        + uniqueTrainId);
                }
            }
            if (trainInfo.isDeleteTrain()) {
                if (t == null) {
                    getLogger().debug(
                        "Ignoring request to delete non-existent train: "
                        + trainInfo.getTrainName()
                        + " "
                        + trainInfo.getRRCompany()
                        + " "
                        + StringUtil.calendarToDateTimeString(trainInfo.getRunDate()));
                }
            } else {
                // ignore trains without a direction ...
                if ((trainInfo.getDirection() == null)
                    || (trainInfo.getDirection().value().length() == 0)) {
                    getLogger().debug("Skipping " + trainInfo.getTrainName() + ", no direction passed");
                    return;
                } else {
                    String dirs = "UNSEW";	// U==Unknown
                    int index = dirs.indexOf(trainInfo.getDirection().value().toUpperCase().charAt(0));
                    if (index < 0) {
                        getLogger().error(trainInfo.getTrainName() + ": Invalid direction "
                            + trainInfo.getDirection());
                        return;
                    } else if (index == 0) {
                        getLogger().debug("Skipping " + trainInfo.getTrainName() + ", Unknown direction passed");
                        return;
                    }
                }

                // ignore falses & temps
                if (trainInfo.getTrainName().toUpperCase().startsWith("TMP")
                    || trainInfo.getTrainName().toUpperCase().startsWith("FAL")) {
                    getLogger().debug("Skipping " + trainInfo.getTrainName() + ", false or temp");
                    return;
                }
                // Update/insert train
                if (t != null) {
                    // UN-4963 - Check for Train Reversal
                    // If the direction changed to WEST at 'R' or 'T', reset to EAST
                    Optional<String> olast = this.isLoopReverseTrain(trainInfo, t.getRrAbbr());
                    if (olast.isPresent()) {
                        Direction dir = this.stringToDirection(t.getDir());
                        if (dir == Direction.WEST) {
                            getLogger().info(String.format("Changing direction of Train %s%s at %s from WEST to EAST",
                                t.getRrAbbr(),
                                trainInfo.getTrainName(),
                                olast.get()));
                            trainInfo.setDirection(Direction.EAST);
                        }
                    }

                    insertTrainInfo(trainInfo, t.getTrainId());
                    getLogger().info("Updated train "
                        + trainInfo.getRRCompany() + " "
                        + trainInfo.getTrainName() + " "
                        + uniqueTrainId);
                } else {
                    insertTrainInfo(trainInfo);
                    getLogger().info("Inserted train "
                        + trainInfo.getRRCompany() + " "
                        + trainInfo.getTrainName() + " "
                        + uniqueTrainId);
                }

            }
            updateLastUpdateTime();

        } catch (DataAccessException e) {
            // data access exception, rollback whatever work was done
            getLogger().error("Error occurred inserting/updating train "
                + trainInfo.getRRCompany() + " "
                + trainInfo.getTrainName(), e);
            try {
                DBManager.getDBManager().rollback(AccessModelFactory.RDT_DATABASE_LOGICAL_NAME);
            } catch (DataAccessException e2) {
                getLogger().error("Unable to rollback transaction", e2);
            }
            // done
            return;
        }

        try {
            if (trainScheduledOrDeleted) {
                // update the pending train report record for this train, if any.
                //   note:  if the report is deleted, the train will either be deleted or scheduled,
                //   which is why we are only updating delete requests.
                int numUpdates = pendingTrainReportTable.succeedIfDeleteRequest(trainInfo.getTrainName(),
                    translateRRCompany(trainInfo));
                if (numUpdates > 0) {
                    getLogger().info("Updated status for Delete Train Report request for "
                        + trainInfo.getTrainName() + " "
                        + trainInfo.getRRCompany());
                }

            }
            if (trainReported) {
                // update the pending train report record for this train, if any.
                int numUpdates = pendingTrainReportTable.succeedIfReportRequest(trainInfo.getTrainName(),
                    translateRRCompany(trainInfo));
                if (numUpdates > 0) {
                    getLogger().info("Updated status for Add/Load Train Report request for "
                        + trainInfo.getTrainName() + " "
                        + trainInfo.getRRCompany());
                }

            }
        } catch (DataAccessException dae) {
            getLogger().error("Error occurred updating pending report status for "
                + trainInfo.getRRCompany() + " "
                + trainInfo.getTrainName(), dae);

        }

        // no exception, commit the work
        try {
            DBManager.getDBManager().commit(AccessModelFactory.RDT_DATABASE_LOGICAL_NAME);
        } catch (DataAccessException e) {
            dbError("Unable to commit transaction", e);
        }
    }

    /**
     * Determines if the Train is in directionTestTrains, calculates the Last OS
     * and tests if that location is in directionTestInterlockings. It returns
     * the last OS if any.
     *
     * @param trainInfo a non-null TrainInfo instance
     * @return An optional String representing the most recent OS Location
     * Indicates that Train should be reversed if present
     */
    private Optional<String> isLoopReverseTrain(TrainInfo trainInfo, String rrAbbr) {
        String train = String.format("%s%s", rrAbbr, trainInfo.getTrainName()).toUpperCase();
        if (!this.directionTestTrains.contains(train)) {
            return Optional.empty();
        }

        Optional<String> olast = this.getLastOS(trainInfo);
        if (olast.isPresent() && this.directionTestInterlockings.contains(olast.get())) {
            return olast;
        }
        return Optional.empty();
    }

    /**
     * Calculates the Direction represented by a String, if any
     *
     * @param dirStr A String representing a direction
     * @return A Direction enum value
     */
    public Direction stringToDirection(String dirStr) {
        Direction d = Direction.UNKNOWN;
        if (dirStr == null) {
            return d;
        }
        dirStr = dirStr.trim().toUpperCase();
        if (dirStr.isEmpty()) {
            return d;
        }
        switch (dirStr.charAt(0)) {
            case 'E':
                d = Direction.EAST;
                break;

            case 'W':
                d = Direction.WEST;
                break;

            case 'N':
                d = Direction.NORTH;
                break;

            case 'S':
                d = Direction.SOUTH;
                break;
            default:
        }
        return d;
    }

    /**
     * Finds the last OS in a TrainStatus OSTime list, ordered by OS time.
     *
     * @param trainInfo a non-null TrainInfo instance
     * @return An optional String representing the most recent OS Location
     */
    private Optional<String> getLastOS(TrainInfo trainInfo) {
        if (trainInfo.getOSTime() == null || trainInfo.getOSTime().isEmpty()) {
            return Optional.empty();
        }
        if (trainInfo.getOSTime().size() == 1) {
            return Optional.of(trainInfo.getOSTime().get(0).getLocation());
        }
        Collections.sort(trainInfo.getOSTime(), osTimeComparator);
        return Optional.of(trainInfo.getOSTime().get(trainInfo.getOSTime().size() - 1).getLocation());
    }
}
