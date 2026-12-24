/*
 * Created on Sep 9, 2003
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 *
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.rdt;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.accessmodel.AccessModel;
import com.amtrak.accessmodel.DataAccessException;
import com.amtrak.database.DBManager;
import com.amtrak.rdt.database.AccessModelFactory;
import com.amtrak.rdt.db.pendingreports.PendingTrainReportAccessModel;
import com.amtrak.util.TimeoutHandler;

/**
 * @author jhoffmann
 *
 * To change the template for this generated type comment go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
public class PendingTrainReportCleanup implements TimeoutHandler {

	private int olderThan = 60;			// default to one hour (60 minutes)
	private PendingTrainReportAccessModel accessModel;
	private Logger logger;


	/**
	 * 
	 */
	public PendingTrainReportCleanup() {
		super();
		logger = LogManager.getLogger(this.getClass().getName());
		try {
			accessModel = AccessModelFactory.getPendingTrainReportAccessModel(AccessModel.UPDATE);
		} catch (DataAccessException dae) {
			
		}
	}

	/* (non-Javadoc)
	 * @see com.amtrak.util.TimeoutHandler#processTimeout()
	 */
	public void processTimeout() {


		logger.info("Starting purge of pending train report records older than " + getOlderThan() + " minutes");
		int numDeleted = 0;

		try {
			DBManager.getDBManager().setAutoCommit(
				AccessModelFactory.RDT_DATABASE_LOGICAL_NAME,
				false);
		} catch (DataAccessException e) {
			logger.error("Unable to start transaction for purge", e);
			// can't go on
			return;
		}
		
		try {
			numDeleted = accessModel.deleteOlderThan(getOlderThan());
		} catch (DataAccessException e) {
			logger.error("Exception thrown while purging pendind report records", e);
			try {
				DBManager.getDBManager().rollback(AccessModelFactory.RDT_DATABASE_LOGICAL_NAME);
			} catch (DataAccessException e2) {
				logger.error(e2);
			}
			// done
			return;
		}

			// no exception, commit the work
		try {
			DBManager.getDBManager().commit(AccessModelFactory.RDT_DATABASE_LOGICAL_NAME);
		} catch (DataAccessException e) {
			logger.error("Unable to commit transaction", e);
		}
			
		// finally, log the completion of the task.
		logger.info("Finished purge of pending train report records - " + numDeleted + " purged");

	}



	/**
	 * Returns the "olderThan" property - records older than "olderThan" minutes
	 * will be purged.  Records newer than "olderThan" will be saved.
	 * 
	 * @return - the olderThan property.
	 */
	public int getOlderThan() {
		return olderThan;
	}

	/**
	 * Sets the the olderThan property
	 * @see getOlderThan
	 * @param i - the olderThan property.
	 */
	public void setOlderThan(int i) {
		olderThan = i;
	}

}
