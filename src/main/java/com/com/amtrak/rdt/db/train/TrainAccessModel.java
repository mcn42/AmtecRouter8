package com.amtrak.rdt.db.train;

import java.sql.*;
import java.util.Calendar;

import com.amtrak.accessmodel.*;
/**
 * Insert the type's description here.
 * Creation date: (12/11/2002 11:38:31 AM)
 * @author: 
 */
public interface TrainAccessModel extends com.amtrak.accessmodel.AccessModel {
/**
 * Delete the train.
 * @param trainId Integer
 */
void deleteTrain(Integer trainId) throws DataAccessException;
/**
 * Find the train, returns null if not found.
 * 
 * @return com.amtrak.rdt.db.train.Train - the train, or null if not found
 * @param trainName java.lang.String - the train name 
 * @param rrAbbrev java.lang.String - the railroad company abbreviation
 * @param runDate java.sql.Timestamp - the run date.
 */
Train findTrain(String trainName, String rrAbbrev, Timestamp runDate);

/**
 * Find the train by the unique train id.
 * @param uniqueTrainId - unique train id from the workstation
 * @return - the train, or null if not found.
 */
Train findTrain(String uniqueTrainId);
/**
 * Gets the next train id.
 * @return int - the next train id.
 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
 */
int getNextTrainId() throws com.amtrak.accessmodel.DataAccessException;
/**
 * Inserts a train.
 * 
 * @param train com.amtrak.rdt.db.train.Train
 */
void insertTrain(Train train) throws DataAccessException;

/**
 * Update the last update time to now.
 * @exception DataAccessException - thrown if there is an error updating the table.
 */
void updateLastUpdateTime() throws DataAccessException;

/**
 * Select all trains with a scheduled run date older than or equal to
 * the date passed.
 *
 * @param cutoffDate - the selection date.
 */
void selectOlderThan(Calendar cutoffDate) throws DataAccessException; 

/**
 * Finds a pending report (one from the RDT that has not yet been satisfied)
 * and returns the corresponding train.
 * @param trainName - the train to search for
 * @param rrAbbr - the rr company.
 * @return - the train.
 */
Train findReportedTrain(String trainName, String rrAbbr);

}
