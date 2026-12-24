/**
 *
 * 04/24/2017 BB SPR-U565 Changes for JAXB 2.0
 */

package com.amtrak.rdt;

import com.amtrak.util.*;
import com.amtrak.util.Timer;
import com.amtrak.messagebean.AbstractMessagePipe;
import com.amtrak.accessmodel.*;
import com.amtrak.database.*;
import com.amtrak.messages.*;
import com.amtrak.rdt.database.*;
import com.amtrak.rdt.entity.railroad.RailroadAccessModel;
import com.amtrak.rdt.db.pendingreports.PendingTrainReportAccessModel;
/**
 * Processes requests to report a train or to modify a train report.
 * @author: John Hoffmann
 */
public class TrainReportRequestProcessor extends AbstractMessagePipe {
	
	
		/**
		 * @author jhoffmann
		 *
		 * Timeout handler for requests.
		 */
		public class RequestTimer implements TimeoutHandler {
			private String trainName;
			private String rrAbbr;
			private String errorMessage;
	
		/**
		 * Timeout handler for requests.
		 */
		public RequestTimer(
			String theTrainName,
			String theRRAbbr,
			String theErrorMessage) {
			super();
			trainName = theTrainName;
			rrAbbr = theRRAbbr;
			errorMessage = theErrorMessage;
		}
		
		/* (non-Javadoc)
		 * @see com.amtrak.util.TimeoutHandler#processTimeout()
		 */
		public void processTimeout() {
		
			try {
				
				PendingTrainReportAccessModel accessModel = 
					AccessModelFactory.getPendingTrainReportAccessModel(AccessModel.UPDATE);
					
				// set the autocommitt mode
				DBManager.getDBManager().setAutoCommit(
					AccessModelFactory.RDT_DATABASE_LOGICAL_NAME,
					false);
		
				accessModel.failIfPending(trainName, rrAbbr, errorMessage);
				
				// no exception, commit the work
				DBManager.getDBManager().commit(AccessModelFactory.RDT_DATABASE_LOGICAL_NAME);
			} catch (Exception e) {
				getLogger().error("Unable to update pending train report status for " +
									rrAbbr + " " + trainName, e);
				// roll it back
				try {
					DBManager.getDBManager().rollback(
						AccessModelFactory.RDT_DATABASE_LOGICAL_NAME);
				} catch (DataAccessException e2) {	}
			} // catch
		}; // method
	

	}; // inner class
	
	private RailroadAccessModel railRoadTable;
	
	public static final int TIMEOUT = 10;


	/**
	 * TrainInfoProcessor constructor comment.
	 */
	public TrainReportRequestProcessor() {
		super();
		try {
			railRoadTable = AccessModelFactory.getRailroadAccessModel(AccessModel.READ_ONLY);
		} catch (DataAccessException dae) {
			getLogger().error("Unable to create access model for RR Companies");
		}
	}

	/**
	 * Processes a message event.
	 *
	 * This function is called by MessageSource classes whenever a message is generated.
	 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
	 */
	public com.amtrak.messageevent.MessageEvent processMessage(
		com.amtrak.messageevent.MessageEvent message) {
			
			// extract TrainInfo
		TrainInfo trainInfo;
		try {
			trainInfo = (TrainInfo) message.getContents();
		} catch (Exception e) {
			getLogger().error("Programming error: expecting TrainInfoType", e);
			return message;
		}

		if (getLogger().isDebugEnabled()) {
			getLogger().debug("Processing train info message: " + trainInfo.getTrainName());
		}
		
		// set up a timer
		doTimeRequest(trainInfo.getTrainName(), translateRRCompany(trainInfo), "Request timed out");


		// and send it on its merry way.
		fireMessageEvent(message);

		return message;
	}


	/**
	 * Creates a timer to time the request.  If the timer expires and the request status matches
	 * currentRequestStatus, the report is updated with the newReportStatus, the appropriate failed
	 * request status, and the error message.
	 * @param trainid - the train id.
	 * @param newReportStatus - the new report status
	 * @param currentRequestStatus - the current request status
	 * @param message - the new error message.
	 */
	private void doTimeRequest(String trainName, String rrAbbr, String message) {
		
		RequestTimer timeoutHandler = new RequestTimer(trainName, rrAbbr, message);
		//TODO - get timeout from config file.
		Timer timer = new Timer(timeoutHandler, TIMEOUT);
		timer.schedule();

	}
	
	/**
	 * Extracts and translates the RRCompany from the TrainInfo message.
	 *
	 * @return java.lang.String
	 * @param trainInfo com.amtrak.messages.TrainInfo
	 */
	private String translateRRCompany(TrainInfo trainInfo) {

		if (trainInfo.getRRCompany() != null) {
			return railRoadTable.translateRRCompany(trainInfo.getRRCompany());
		} else {
			getLogger().error("No railroad information passed for " + trainInfo.getTrainName());
			return "   ";
		}

	}

}
