/*
    RDTDatabaseUpdate.java -- manages dynamic data for the Remote
                              Display Terminal (RDT)

* Revision History
*-------------------------------------------------------------------------------
*         |     |          
* DATE    |AUTH.|SPR   |   COMMENT
*         |     |          
*-------------------------------------------------------------------------------
* 04/10/15|PJA  |U266  |Pass territory to Trains Processor
* 04/24/2017 BB  SPR-U565 Minor changes for JAXB 2.0
* 01/11/2022 BB  UN-2495 update to log4j2
*
* True Info: %W% %G% (%H%) %U%
*/

package com.amtrak.cctip;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.accessmodel.AccessModel;
import com.amtrak.accessmodel.DataAccessException;
import com.amtrak.database.DBManager;
import com.amtrak.messagebean.MessageListener;
import com.amtrak.messagebean.beans.ClassFilter;
import com.amtrak.messagebean.beans.MessageQueue;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.messages.TrainInfo;
import com.amtrak.rdt.TrainInfoCircuitFilter;
import com.amtrak.rdt.TrainInfoDuplicateMessageFilter;
import com.amtrak.rdt.TrainInfoProcessor;
import com.amtrak.rdt.database.AccessModelFactory;
import com.amtrak.rdt.db.reportedtrain.ReportedTrainAccessModel;
import com.amtrak.rdt.db.train.TrainAccessModel;
import com.amtrak.rdt.db.trainstatus.TrainStatusAccessModel;
/**
 * Message beans involved in updating the RDT database..
 * 
 * @author:  John Hoffmann 
 */
public class RDTDatabaseUpdate implements MessageListener {

	private ClassFilter trainInfoFilter = null;
	private MessageQueue trainInfoMessageQueue = null;
	private TrainInfoProcessor trainInfoProcessor;
	private TrainInfoDuplicateMessageFilter trainInfoDuplicateMessageFilter = null;
	private TrainInfoCircuitFilter trainInfoCircuitFilter = null;
        private String myTerritory;

	/**
	 *  RDTDatabaseUpdate constructor .
	 */
	public RDTDatabaseUpdate() {
		super();
	}
	/**
	 * Creates the beans
	 */
	private void createBeans(String terr) {

		Logger l = getLogger();
		l.debug("Creating and configuring beans");

		// beans used in processing train info messages.
		//   filtera, queue, and processor. 
		trainInfoMessageQueue = new MessageQueue();
		trainInfoMessageQueue.setQueueName("TrainInfo");
		trainInfoMessageQueue.setState(MessageQueue.PROCESS);

		trainInfoFilter = new ClassFilter(TrainInfo.class);
		
		trainInfoCircuitFilter = new TrainInfoCircuitFilter();
		trainInfoDuplicateMessageFilter = new TrainInfoDuplicateMessageFilter();

		trainInfoProcessor
                    = new com.amtrak.rdt.TrainInfoProcessor(terr);
		trainInfoProcessor.setTerritoryName(terr);

		l.debug("Completed creating beans");

	}
	
	public void configure(String terr) {
	    createBeans(terr);
	    wireConnections();
	}
	
	/**
	 * Handle a shutdown of the process
	 */
	public void shutdown() {

	}
	/**
	 * Start the interface
	 */
	public void start() {
	}
        public void start(String terr) {
            myTerritory = terr;
            LogManager.getLogger(this.getClass().getName()).info
            ("Starting interface: territory: " + terr);
        }

	/**
	 * Wires the connections together for online testing with Arrow & LMS.
	 */
	private void wireConnections() {

		getLogger().debug("Wiring connections");

		trainInfoFilter.setMessageListener(trainInfoCircuitFilter);
		trainInfoCircuitFilter.setMessageListener(trainInfoDuplicateMessageFilter);
		trainInfoDuplicateMessageFilter.setMessageListener(trainInfoMessageQueue);
		trainInfoMessageQueue.setMessageListener(trainInfoProcessor);
		
		getLogger().debug("Wiring completed");

	}
	/**
	 * Insert the method's description here.
	 * Creation date: (3/31/2003 4:01:31 PM)
	 * @return org.apache.log4j.Logger
	 */
	private Logger getLogger() {
		return LogManager.getLogger(this.getClass().getName());
	}
	/**
	 * Processes a reset message from CCTIP by:
	 *   0)  Reseting the duplicate message filter, to allow dups to be processed.
	 *   1)  Deleting all reported trains.
	 *   2)  Exiting all active trains.
	 * 
	 * CCTIp will resend all trains, re-synching the database.
	 * 
	 */
	public void cctipLinkReset() {

		LogManager.getLogger(this.getClass().getName()).info("Reset message received");
		
		/*
		 * Clear the message history.
		 */
		trainInfoDuplicateMessageFilter.clearMessageHistory();
				
		/*
		 * Update the database.
		 */
		try {
			DBManager.getDBManager().setAutoCommit(
				AccessModelFactory.RDT_DATABASE_LOGICAL_NAME,
				false);
		} catch (DataAccessException e) {
			LogManager.getLogger(this.getClass().getName()).error(e.getMessage(), e);
			// can't go on
			return;
		}

			    	
		// reset the database
		try {
			ReportedTrainAccessModel reportedTrainAM = 
				AccessModelFactory.getReportedTrainAccessModel(AccessModel.UPDATE);
			reportedTrainAM.deleteAllReportedTrains();
			LogManager.getLogger(this.getClass().getName()).info("Deleted all reported trains");
		} catch (DataAccessException dae) {
			LogManager.getLogger(this.getClass().getName()).error("Unable to delete reported trains: " +
					dae.getMessage(), dae);
		}
			    
		try {
			TrainStatusAccessModel trainStatusAM = 
				AccessModelFactory.getTrainStatusAccessModel(AccessModel.UPDATE);
			trainStatusAM.takeTrainsOffTerritory();
			LogManager.getLogger(this.getClass().getName()).info("Temporarily exited all active trains");
		} catch (DataAccessException dae) {
			LogManager.getLogger(this.getClass().getName()).error("Unable to exit active trains: " +
					dae.getMessage(), dae);
		}
				
		try {
			TrainAccessModel trainAM = 
				AccessModelFactory.getTrainAccessModel(AccessModel.UPDATE);
			trainAM.updateLastUpdateTime();
					
		} catch (DataAccessException dae) {
			LogManager.getLogger(this.getClass().getName()).error("Unable to update last access data: " +
					dae.getMessage(), dae);
		}
			    
		// no exception, commit the work
		try {
			DBManager.getDBManager().commit(AccessModelFactory.RDT_DATABASE_LOGICAL_NAME);
		} catch (DataAccessException e) {
			LogManager.getLogger(this.getClass().getName()).error("Unable to commit transaction", e);
		}
		
		
	}
    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public MessageEvent processMessage(MessageEvent message) {
        
        // delegate to the first on the list ... 
        return trainInfoFilter.processMessage(message);
    }

}
