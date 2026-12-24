package com.amtrak.rdt.db.pendingreports;

import com.amtrak.accessmodel.*;
/**
 * Interface for access reported trains.
 * @author: John Hoffmann
 */
public interface PendingTrainReportAccessModel extends com.amtrak.accessmodel.AccessModel {
	

	/**
	 * Delete all pending reports that are older than the passed parameter.
	 * 
	 * @param minutes - the number of minutes back.
	 * @exception com.amtrak.accessmodel.DataAccessException Thrown if update failed.
	 * @return - number of rows deleted.
	 */
	int deleteOlderThan(int minutes) throws DataAccessException;


	/**
	 * Fails the update if still pending.
	 * @param trainName - the train to be updated
	 * @param rrAbbr - the rr company of the train.
	 * @param status - the new status
	 * @param errorMessage - the new error error message.
	 * @throws DataAccessException - thrown if the update fails.
	 */
  	int failIfPending(String trainName, String rrAbbr, String errorMessage)
							  throws DataAccessException;
							  
	/**
	 * Flags the request as successful if the request was for a report.
	 * @param trainName - the train
	 * @param rrAbbr - the railroad abbreviation
	 * @throws DataAccessException
	 */
	int succeedIfReportRequest(String trainName, String rrAbbr)
								  throws DataAccessException;
				
	/**
	 * Flags the request as successful if the request for a delete.
	 * @param trainName - the train.
	 * @param rrAbbr - the railroad abbreviation.
	 * @throws DataAccessException
	 */				  
	int succeedIfDeleteRequest(String trainName, String rrAbbr)
								  throws DataAccessException;
	

} // ReportedTrainAccessModel
