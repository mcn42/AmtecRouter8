package com.amtrak.rdt.db.reportedtrain;

import com.amtrak.accessmodel.*;
/**
 * Interface for access reported trains.
 * @author: John Hoffmann
 */
public interface ReportedTrainAccessModel extends com.amtrak.accessmodel.AccessModel {
	/**
	 * Delete all references to the given train.
	 * 
	 * @param trainId java.lang.Integer - the train to be deleted.
	 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
	 */
	void deleteTrain(Integer trainId) throws DataAccessException;
	/**
	 * Insert a reportedTrain row.
	 * @param reportedTrain - the reported train to be inserted.
	 */
	void insertReportedTrain(ReportedTrain reportedTrain) throws DataAccessException;


	/**
	 * Finds the reported train, if it exists.
	 */
	public ReportedTrain findReportedTrain(Integer trainId);

	/**
	* Deletes all reported train information
	*/
	public void deleteAllReportedTrains() throws DataAccessException;


} // ReportedTrainAccessModel
