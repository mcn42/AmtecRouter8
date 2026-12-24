package com.amtrak.rdt.db.trainstatus;

import com.amtrak.accessmodel.*;
import com.amtrak.rdt.db.train.Train;
/**
 * Insert the type's description here.
 * Creation date: (12/13/2002 11:24:31 AM)
 * @author: 
 */
public interface TrainStatusAccessModel extends com.amtrak.accessmodel.AccessModel {
/**
 * Delete all references to the given train.
 * @param trainId java.lang.Integer
 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
 */
void deleteTrain(Integer trainId, Integer territoryId) throws DataAccessException;
/**
 * Insert a train status row.
 * @param schedule com.amtrak.rdt.db.lastos.LastOs
 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
 */
void insertTrainStatus(TrainStatus trainStatus) throws DataAccessException;

/**
 * Take all the trains off-territory
 */
void  takeTrainsOffTerritory() throws DataAccessException;

/**
 * Finds a train status record for a given train id.
 * @param train - the train to find.
 * @return null - TrainStatus not found.
 *                
 */
TrainStatus findTrainStatus(Train train);

}
