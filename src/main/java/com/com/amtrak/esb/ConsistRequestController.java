package com.amtrak.esb;

/*
 * 07/28/2015 BB SPR-U587 Correct spelling of Consist queue name
 */
//import javax.xml.bind.*;
import com.amtrak.messages.*;
import com.amtrak.config.ArrowConfiguration;
import com.amtrak.config.ArrowConnection;
//import com.amtrak.config.Database;

import com.amtrak.messagebean.*;
import com.amtrak.messagebean.beans.*;
import com.amtrak.messageevent.*;
import com.amtrak.util.*;
//import com.amtrak.link.*;
/**
 * Controller class for managing the connections to Amtrak's corporate systems
 * to get consist information.  The class manages both the Arrow interface, to get
 * car and engine information, and the DB2 interface, to retrieve consist information.
 * Messages from the two interfaces are combined to create one message returned back
 * to the CETC and PSCC systems.
 *
 * Note:  This bean is NOT thread safe and should be preceeded by a MessageQueue bean
 * to insure it is processed in a single queue if required.
 *
 * @author:
 *   John Hoffmann
 *   Copyright (c) The National Passenger Railroad Corporation.
 */
public class ConsistRequestController extends AbstractMessagePipe {
	private Log4JPrinter consistReplyPrinter;
	
	private MessageQueue arrowConsistQueue = null;
	private TimedRequest arrowConsistRequester = null;
	private TrainInfoRQFormatter arrowConsistRequestFormatter = null;
//	private ArrowSOAPServices arrowSOAPServices = null;
	
	private SOAPInterface arrowSOAPInterface = null;
	private Fork fork = null;
	
	private MessageQueue arrowCrewQueue = null;
	private TimedRequest arrowCrewRequester = null;
	private TrainManifestRQFormatter arrowCrewRequestFormatter = null;

	private com.amtrak.messagebean.MessageListener arrowCrewResponseListener = null;
	private com.amtrak.messagebean.MessageListener arrowConsistResponseListener = null;
	private com.amtrak.util.Semaphore semaphore = new Semaphore();
	
	private boolean arrowConsistResponded = false;
	private boolean arrowCrewResponded = false;
	private TrainInfoRSConverter arrowConsistResponseConverter = null;
	private TrainManifestRSConverter arrowCrewResponseConverter = null;
	
	final String className = this.getClass().getName();
	private boolean accessArrowCrew = true;
	private boolean accessArrowConsist = true;

	private Log4JPrinter arrowCrewRequestPrinter = null;
	private Log4JPrinter arrowRequestPrinter = null;
	private Log4JPrinter atsRequestPrinter = null;
	private Log4JPrinter arrowCrewResponsePrinter = null;
	private Log4JPrinter arrowResponsePrinter = null;
	
	/**
	 * ConsistRequestController constructor comment.
	 */
	public ConsistRequestController() {
		super();
		initialize();
	}
	/**
	 * ConsistRequestController constructor comment.
	 */
	public ConsistRequestController(
		ArrowConfiguration arrowConfig,
		ArrowConnection arrowConnection,

		String territory) {
		super();
		setArrowConsistConfig(arrowConfig, arrowConnection, territory);
		setArrowCrewConfig(arrowConfig, arrowConnection, territory);
		initialize();
	}
	/**
	 * Checks to see if the current transaction is complete - ie, if both
	 * Arrow Consist and Crew have responded.  If so, fires the semaphore to resume
	 * processing.
	 */
	private void checkIfDone() {
		if (isArrowConsistResponded() && isArrowCrewResponded()) {
			getSemaphore().fireSemaphore();
		}
	}
	/**
	 * Return the ArrowQueue property value.
	 * @return com.amtrak.messagebean.beans.MessageQueue
	 */
	private com.amtrak.messagebean.beans.MessageQueue getArrowConsistQueue() {
		if (arrowConsistQueue == null) {
			arrowConsistQueue = new MessageQueue();
			arrowConsistQueue.setState(MessageQueue.PROCESS);
			arrowConsistQueue.setQueueName("ArrowConsistQueue");
		}

		return arrowConsistQueue;
	}

	/**
	 * Return the ArrowRequester property value.
	 * @return com.amtrak.messagebean.beans.TimedRequest
	 */
	private com.amtrak.messagebean.beans.TimedRequest getArrowConsistRequester() {
		if (arrowConsistRequester == null) {
			arrowConsistRequester = new com.amtrak.messagebean.beans.TimedRequest();
			arrowConsistRequester.setTimeoutMilles(30000);
			arrowConsistRequester.setInterfaceName("ArrowConsist");
		}
		return arrowConsistRequester;
	}
	/**
	 * Return the ArrowRequestFormatter property value.
	 * @return com.amtrak.ats.ArrowConsistRequestFormatter
	 */
	private TrainInfoRQFormatter getArrowConsistRequestFormatter() {
		if (arrowConsistRequestFormatter == null) {
			arrowConsistRequestFormatter =
				new com.amtrak.esb.TrainInfoRQFormatter();
		}
		return arrowConsistRequestFormatter;
	}
	
	/**
	 * Return the ArrowRequestFormatter property value.
	 * @return com.amtrak.ats.ArrowConsistRequestFormatter
	 */
	private TrainManifestRQFormatter getArrowCrewRequestFormatter() {
		if (arrowCrewRequestFormatter == null) {
			arrowCrewRequestFormatter =
				new com.amtrak.esb.TrainManifestRQFormatter();
		}
		getLogger().debug("arrowCrewRequestFormatter: setting to " + arrowCrewRequestFormatter.toString());
		return arrowCrewRequestFormatter;
	}
	/**
	 * Return the ArrowResponseConverter property value.
	 * @return com.amtrak.ats.ArrowConsistResponseConverter
	 */
	private TrainInfoRSConverter getArrowTrainInfoRSConverter() {
		if (arrowConsistResponseConverter == null) {
			arrowConsistResponseConverter =
				new com.amtrak.esb.TrainInfoRSConverter();
		}

		return arrowConsistResponseConverter;
	}
	/**
	 * Return the ArrowResponseConverter property value.
	 * @return com.amtrak.ats.ArrowConsistResponseConverter
	 */
	private TrainManifestRSConverter getArrowTrainManifestRSConverter() {
		if (arrowCrewResponseConverter == null) {
			arrowCrewResponseConverter =
				new com.amtrak.esb.TrainManifestRSConverter();
		}
		getLogger().debug("getArrowTrainManifestRSConverter: setting to " + arrowCrewResponseConverter.toString());
		return arrowCrewResponseConverter;
	}
	/**
	 * Gets the arrowResponseListener property (com.amtrak.messagebean.MessageListener) value.
	 * @return The arrowResponseListener property value.
	 */
	private com.amtrak.messagebean.MessageListener getArrowConsistResponseListener() {
		if (arrowConsistResponseListener == null) {
			arrowConsistResponseListener = new MessageListener() {
				public MessageEvent processMessage(MessageEvent event) {
					setArrowConsistResponded(true);
					checkIfDone();
					return event;
				};
			};
		}
		return arrowConsistResponseListener;
	}
	/**
	 * Return the ArrowServerInterface property value.
	 * @return com.amtrak.ats.ArrowServerInterface
	 */
	private SOAPInterface getArrowSOAPInterface() {
		if (arrowSOAPInterface == null) {
			arrowSOAPInterface = new com.amtrak.esb.SOAPInterface();
		}
		return arrowSOAPInterface;
	}


	/**
	 * Return the Fork property value.
	 * @return com.amtrak.messagebean.beans.Fork
	 */
	private com.amtrak.messagebean.beans.Fork getFork() {
		if (fork == null) {
			fork = new com.amtrak.messagebean.beans.Fork();
		}
		return fork;
	}
	/**
	 * Return the ArrowCrewQueue property value.
	 * @return com.amtrak.messagebean.beans.MessageQueue
	 */

	private com.amtrak.messagebean.beans.MessageQueue getArrowCrewQueue() {
		if (arrowCrewQueue == null) {
			arrowCrewQueue = new com.amtrak.messagebean.beans.MessageQueue();
			arrowCrewQueue.setState(MessageQueue.PROCESS);
			arrowCrewQueue.setQueueName("ArrowCrewQueue");
		}
		getLogger().debug("getArrowCrewQueue: setting to " + arrowCrewQueue.getQueueName() + " " + arrowCrewQueue.toString());
		return arrowCrewQueue;
	}

	/**
	 * Return the arrowCrewRequester property value.
	 * @return com.amtrak.messagebean.beans.TimedRequest
	 */
	private com.amtrak.messagebean.beans.TimedRequest getArrowCrewRequester() {
		if (arrowCrewRequester == null) {
			arrowCrewRequester = new com.amtrak.messagebean.beans.TimedRequest();
			arrowCrewRequester.setTimeoutMilles(60000);
			arrowCrewRequester.setInterfaceName("ArrowCrewInterface");
		}
		getLogger().debug("getArrowCrewRequester: setting to " + arrowCrewRequester.toString());
		return arrowCrewRequester;
	}

	/**
	 * Gets the ArrowCrewResponseListener property (com.amtrak.messagebean.MessageListener) value.
	 * @return The ArrowCrewResponseListener property value.
	 */
	private com.amtrak.messagebean.MessageListener getArrowCrewResponseListener() {
		if (arrowCrewResponseListener == null) {
			arrowCrewResponseListener = new MessageListener() {
				public MessageEvent processMessage(MessageEvent event) {
					setArrowCrewResponded(true);
					checkIfDone();
					return event;
				};
			};
		}
		return arrowCrewResponseListener;
	}

	/**
	 * Gets the semaphore used to signal when both elements have been
	 * read.
	 * 
	 * @return com.amtrak.util.Semaphore
	 */
	private com.amtrak.util.Semaphore getSemaphore() {
		return semaphore;
	}

	/**
	 * Initializes connections
	 * @exception java.lang.Exception The exception description.
	 */
	private void initConnections() {

		// First, add this as the error message listeners.


		// Next, configure the interfaces
		getArrowConsistRequester().setServerInterface(getArrowSOAPInterface());
		getArrowCrewRequester().setServerInterface(getArrowSOAPInterface());

		// next, connect the message beans
		//  fork -> arrowConsistQueue -> arrowSAOPInterface -> arrowConsistRequestFormatter -> 
		//     \    arrowSAOPInterface-> 
		//		\			arrowTrainInfoRSFormatter -> arrowConsistResponseListener
		//       \
		//        \-> arrowCrewQueue -> arrowCrewQueue -> arrowSOAPInterface ->
		//         \    ArrowCrewRequestFormatter -> arrowSOAPInterface ->
		//          \     arrowTrainManifestRSConverter -> arrowCrewResponseListener
		

		getAtsRequestPrinter().setMessageListener(getFork());
		
		getFork().setMessageListener(getArrowConsistQueue());
		getArrowConsistQueue().setMessageListener(getArrowConsistRequestFormatter());
		getArrowConsistRequestFormatter().setMessageListener(getArrowConsistRequestPrinter());
		getArrowConsistRequestPrinter().setMessageListener(getArrowConsistRequester());
		getArrowConsistRequester().setMessageListener(getArrowConsistResponsePrinter());
		getArrowConsistResponsePrinter().setMessageListener(getArrowTrainInfoRSConverter());
		getArrowTrainInfoRSConverter().setMessageListener(getArrowConsistResponseListener());

		getFork().setMessageListener2(getArrowCrewQueue());
		getArrowCrewQueue().setMessageListener(getArrowCrewRequestFormatter());
		getArrowCrewRequestFormatter().setMessageListener(getArrowCrewRequestPrinter());
		getArrowCrewRequestPrinter().setMessageListener(getArrowCrewRequester());
		getArrowCrewRequester().setMessageListener(getArrowCrewResponsePrinter());
		getArrowCrewResponsePrinter().setMessageListener(getArrowTrainManifestRSConverter());
		getArrowTrainManifestRSConverter().setMessageListener(getArrowCrewResponseListener());
		
	}
	/**
	 * Initialize the class.
	 */

	private void initialize() {
		initConnections();

	}
	/**
	 * Insert the method's description here.
	 * Creation date: (4/30/2002 2:40:21 PM)
	 * @return boolean
	 */
	private boolean isArrowConsistResponded() {
		return arrowConsistResponded;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (4/30/2002 2:40:50 PM)
	 * @return boolean
	 */
	private boolean isArrowCrewResponded() {
		return arrowCrewResponded;
	}


	/**
	 * Processes a message event.
	 *
	 * This function is called by MessageSource classes whenever a message is generated.
	 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
	 */
	public MessageEvent processMessage(MessageEvent message) {

		// only handle CETCConsistRequests
		if (message.getMessageType() != MessageEvent.REQUEST_MESSAGE) {
			getLogger().error(
				this.getClass().getName()
					+ ".processMessage(): "
					+ "invalid message type for request");
			return message;
		}

		RequestMessageEvent request = (RequestMessageEvent) message;

		Object data = null;
		try {
			data = message.getContents();
		} catch (Exception e) {
			getLogger().error(
				this.getClass().getName()
					+ ".processMessage(): "
					+ "Unable to get data for request ",
				e);
			return message;
		}

		if ((data == null)
			|| !(data instanceof com.amtrak.messages.CetcConsistRequest)) {
			getLogger().error(
				this.getClass().getName()
					+ ".processMessage(): "
					+ "Invalid contents for request - expecting CetcConsistRequest, got "
					+ message.getContentName());
			return message;
		}

		// now create the bean to hold the response
		ATSConsistResponse atsResponse = null;
//		try {
			com.amtrak.messages.ObjectFactory factory =
				new com.amtrak.messages.ObjectFactory();
			atsResponse = factory.createATSConsistResponse();
			atsResponse.setTrainId(((CetcConsistRequest) data).getTrainId());
			atsResponse.setDirection(
				((CetcConsistRequest) data).getDirection());
			getArrowTrainInfoRSConverter().setCombinedResponse(atsResponse);
			getArrowTrainManifestRSConverter().setCombinedResponse(atsResponse);
//   No JAXBException is thrown in this code block
//		} catch (JAXBException jbe) {
//			getLogger().error(
//				this.getClass().getName()
//					+ ".processMessage(): "
//					+ "unable to create AtsConsistResponse JAXB bean to hold response",
//				jbe);
//			return message;
//		}

		//	flag that we are waiting for responses
		if (isAccessArrowConsist()) {
			setArrowConsistResponded(false);
		} else {
			setArrowConsistResponded(true);
			atsResponse.setArrowErrorMessage("Arrow Consist is not active");
			atsResponse.setArrowStatus(false);
		}

		if (isAccessArrowCrew()) {
			setArrowCrewResponded(false);
		} else {
			setArrowCrewResponded(true);
			atsResponse.setLMSErrorMessage("Arrow Crew is not active");  // Methods are in Arrow consist response
			atsResponse.setLMSStatus(false);                             // TODO modify AmtrakConfiguration.xsd
																		 // to replace LMSStatus, etc...
		}

		// let my delegates do the work.
		if (getLogger().isDebugEnabled())
			getLogger().debug(
				"ConsistSOAPRequestController Request Received: "
					+ atsResponse.getTrainId());
		getFork().processMessage(message);

		getSemaphore().waitForSemaphore();

		// combine the two messages.
		try {

			// create a new bean to validate
			JAXBXMLSource xmlSource = new JAXBXMLSource(atsResponse);
			if (!xmlSource.validateAndLog(atsResponse)) {
				getLogger().error(
					this.getClass().getName()
						+ ".processMessage(): "
						+ "Unable to convert data from Arrow Consist and Crew interfaces");
				return null;
			}


			sendDataReply(request, atsResponse);


		} catch (Exception e) {
			getLogger().error(
				this.getClass().getName()
					+ ".processMessage(): "
					+ "Unable to convert data from Arrow Consist and Crew interfaces",
				e);
			return null;
		}

		return null;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (12/30/2002 3:54:21 PM)
	 */
	private void sendDataReply(RequestMessageEvent request, ATSConsistResponse response) {
		ReplyMessageEvent reply =
			new ReplyMessageEvent(
				this,
				this.getClass().getName(),
				response,
				request);
		// notify listeners
		if (getLogger().isDebugEnabled()) {
			getLogger().debug(
				"ConsistSOAPRequestController Consist and Crew combined, now notifying listeners with reply for Train: "
					+ response.getTrainId() + ", Conductor: " + response.getConductor() + ", Engineer: " + response.getEngineer() + "\nCars: " + response.getCar().toString()) ;
		}
		fireMessageEvent(reply);
	}
	
	/**
	 * Sets the arrowConfig property (com.amtrak.config.ArrowConfiguration) value.
	 * @param arrowConfig The new value for the property.
	 * @see #getArrowConfig
	 */
	public void setArrowConsistConfig(
		com.amtrak.config.ArrowConfiguration consistConfig, ArrowConnection consistConnection, String territory) {
			
		getArrowSOAPInterface().setSoapConfiguration(consistConnection);
		getArrowConsistRequestFormatter().setConfig(consistConfig);
		getArrowConsistRequestFormatter().setArrowConnection(consistConnection);
		getArrowTrainInfoRSConverter().setConfiguration(consistConfig, territory);
		getArrowConsistRequester().setTimeoutMilles(consistConnection.getTimeout()*1000);
	}
	
	/**
	 * Sets the arrowConfig property (com.amtrak.config.ArrowConfiguration) value.
	 * @param arrowConfig The new value for the property.
	 * @see #getArrowConfig
	 */
	public void setArrowCrewConfig(
		com.amtrak.config.ArrowConfiguration crewConfig, ArrowConnection crewConnection, String territory) {
			
		getArrowSOAPInterface().setSoapConfiguration(crewConnection);
		getArrowCrewRequestFormatter().setConfig(crewConfig);
		getArrowCrewRequestFormatter().setArrowConnection(crewConnection);
		getArrowTrainManifestRSConverter().setConfiguration(crewConfig, territory);
		getArrowConsistRequester().setTimeoutMilles(crewConnection.getTimeout()*1000);
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (4/30/2002 2:40:21 PM)
	 * @param newArrowResponded boolean
	 */
	private void setArrowConsistResponded(boolean newArrowResponded) {
		arrowConsistResponded = newArrowResponded;
	}
	
	/**
	 * Insert the method's description here.
	 * Creation date: (4/30/2002 2:40:50 PM)
	 * @param newArrowCrewResponded boolean
	 */
	private void setArrowCrewResponded(boolean newArrowCrewResponded) {
		arrowCrewResponded = newArrowCrewResponded;
	}
	/**
	 * @return true, Arrow Consist system is accessed.
	 */
	public boolean isAccessArrowConsist() {
		return accessArrowConsist;
	}

	/**
	 * @return true,  Arrow Crew system is accessed.
	 */
	public boolean isAccessArrowCrew() {
		return accessArrowCrew;
	}

	/**
	 * Turns processing of Arrow Conssist on and off, setting the
	 * state of arrowConsistQueue appropriately.
	 * *
	 * @param b - if true (default), Arrow Consist system is accessed.
	 */
	public void setAccessArrowConsist(boolean b) {
		accessArrowConsist = b;

		if (b) {
			getArrowConsistQueue().setState(MessageQueue.PROCESS);
		} else {
			getArrowConsistQueue().setState(MessageQueue.CONSUME);
		}
		getLogger().debug("setAccessArrowConsist: state is set to" + getArrowConsistQueue().getState());
	}

	/**
	 * Turns processing of Arrow Crew on / off (also sets the state
	 * of the ArrowCrewQueue consume to PROCESS if on, CONSUME if off.
	 * @param b - if true (default), Arrow Crew is accessed.
	 */
	public void setAccessArrowCrew(boolean b) {
		accessArrowCrew = b;

		if (b) {
			getArrowCrewQueue().setState(MessageQueue.PROCESS);
		} else {
			getArrowCrewQueue().setState(MessageQueue.CONSUME);
		}
		getLogger().debug("setAccessArrowCrew: state is set to" + getArrowCrewQueue().getState());
	}

	/**
	 * Create / return the arrow request printer
	 * @return - the printer
	 */
	public Log4JPrinter getArrowConsistRequestPrinter() {
		if (arrowRequestPrinter == null) {
			arrowRequestPrinter = new Log4JPrinter();
			arrowRequestPrinter.setName(Log4JPrinter.class.getName()+".ArrowConsistRequestPrinter");
			arrowRequestPrinter.setMessageHeaderIncluded(true);
		}
		return arrowRequestPrinter;
	}

	/**
	 * create / return the arrow response printer
	 * @return - the printer
	 */
	public Log4JPrinter getArrowConsistResponsePrinter() {
		if (arrowResponsePrinter == null) {
			arrowResponsePrinter = new Log4JPrinter();
			arrowResponsePrinter.setName(Log4JPrinter.class.getName() + ".ArrowConsistResponsePrinter");
			arrowResponsePrinter.setMessageHeaderIncluded(true);
		}
		return arrowResponsePrinter;
	}

	/**
	 * Create / configure / return the ATS request printer
	 * @return the ATS request printer
	 */
	public Log4JPrinter getAtsRequestPrinter() {
		if (atsRequestPrinter == null) {
			atsRequestPrinter = new Log4JPrinter();
			atsRequestPrinter.setName(Log4JPrinter.class.getName() + ".AtsRequestPrinter");
			atsRequestPrinter.setMessageHeaderIncluded(true);
		}
		return atsRequestPrinter;
	}


	/**
	 * Create / configure return the Arrow Crew request printer
	 * @return - the printer bean
	 */
	public Log4JPrinter getArrowCrewRequestPrinter() {
		if (arrowCrewRequestPrinter == null) {
			arrowCrewRequestPrinter = new Log4JPrinter();
			arrowCrewRequestPrinter.setName(Log4JPrinter.class.getName() + ".ArrowCrewRequestPrinter");
			arrowCrewRequestPrinter.setMessageHeaderIncluded(true);
		}
		getLogger().debug("getArrowCrewRequestPrinter: setting to " + arrowCrewRequestPrinter.toString());
		return arrowCrewRequestPrinter;
	}

	/**
	 * Create / configure / retrun the Arrow Crew response printer
	 * @return - the printer bean
	 */
	public Log4JPrinter getArrowCrewResponsePrinter() {
		if (arrowCrewResponsePrinter == null) {
			arrowCrewResponsePrinter = new Log4JPrinter();
			arrowCrewResponsePrinter.setName(Log4JPrinter.class.getName() + ".ArrowCrewResponsePrinter");
			arrowCrewResponsePrinter.setMessageHeaderIncluded(true);;
		}
		getLogger().debug("getArrowCrewResponsePrinter: setting to " + arrowCrewResponsePrinter.toString());
		return arrowCrewResponsePrinter;
	}
	
	/**
	 * Create / configure /return the Consist reply printer
	 * @return - the printer bean
	 */
	public Log4JPrinter getConsistReplyPrinter() {
		if (consistReplyPrinter == null) {
			consistReplyPrinter = new Log4JPrinter();
			consistReplyPrinter.setName(Log4JPrinter.class.getName() + ".ConsistReplyPrinter");
			consistReplyPrinter.setMessageHeaderIncluded(true);
			}
		return consistReplyPrinter;
	}

}
