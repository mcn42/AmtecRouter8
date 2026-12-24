/*
 * Created on Sep 9, 2003
 * Manually modified Apr 13, 2015 P Argenio
 * -- handle Territory
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 *
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.rdt;

import java.util.Calendar;

import org.apache.logging.log4j.Logger;

import com.amtrak.accessmodel.DataAccessException;
import com.amtrak.accessmodel.DataAccessIterator;
import com.amtrak.database.DBManager;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.rdt.database.AccessModelFactory;
import com.amtrak.rdt.db.train.Train;
import com.amtrak.util.TimeoutHandler;

/**
 * @author jhoffmann
 *
 * To change the template for this generated type comment go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
public class RDTDatabaseCleanup extends AbstractTrainInfoProcessor implements TimeoutHandler {

	private int daysBack = 7;


	/**
	 * 
	 */
	public RDTDatabaseCleanup(String terr) {
		super(terr);
	}

	/* (non-Javadoc)
	 * @see com.amtrak.util.TimeoutHandler#processTimeout()
	 */
	public void processTimeout() {

		Train t = null;
		Logger l = getLogger();

		synchronized (AbstractTrainInfoProcessor.class) {
			
			l.info("Starting nightly purge of trains");
			int numDeleted = 0;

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
				Calendar c = Calendar.getInstance();
				c.add(Calendar.DAY_OF_MONTH, -daysBack);
				trainTable.selectOlderThan(c);

				DataAccessIterator iter = trainTable.getSelected();
				while (iter.hasNext()) {
					t = (Train) iter.next();
					deleteTrainData(t);
					l.info("Purged " +
						   t.getRrAbbr() + " " +
					       t.getTrainName() + " " +
					       t.getRunDate());
					numDeleted++;
				}

			} catch (DataAccessException e) {
				// data access exception, rollback whatever work was done
				if (t != null) {
					l.error("Exception thrown while purging " +
							t.getRrAbbr() + " " +
							t.getTrainName() + " " +
							t.getRunDate(), e);
				} else {	
					l.error("Exception thrown while reading / purging first train");
				}
				try {
					DBManager.getDBManager().rollback(AccessModelFactory.RDT_DATABASE_LOGICAL_NAME);
				} catch (DataAccessException e2) {
					getLogger().error(e2);
				}
				// done
				return;
			}

			// no exception, commit the work
			try {
				DBManager.getDBManager().commit(AccessModelFactory.RDT_DATABASE_LOGICAL_NAME);
			} catch (DataAccessException e) {
				dbError("Unable to commit transaction", e);
			}
			
			// finally, log the completion of the task.
			l.info("Finished nightly purge of trains - " + numDeleted + " purged");

		}
	}

	/* (non-Javadoc)
	 * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
	 */
	public MessageEvent processMessage(MessageEvent message) {
		// does nothing (just included to as it is required by
		//   its parent class.
		return message;
	}

	/**
	 * @return
	 */
	public int getDaysBack() {
		return daysBack;
	}

	/**
	 * @param i
	 */
	public void setDaysBack(int i) {
		daysBack = i;
	}

}
