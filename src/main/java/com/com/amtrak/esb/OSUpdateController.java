package com.amtrak.esb;

import com.amtrak.config.*;
import com.amtrak.messagebean.*;
import com.amtrak.messagebean.beans.*;

/**
 * Controller for updating the Arrow subsystem with OS times.
 *
 * This message bean is based upon the compound message bean and
 * essentially links together the request formatter, which formats the
 * update request, the interface bean to for accessing the Arrow subsystem,
 * and the response formatter, for formating the reply.
 *
 * Generated visually by Visual Age.
 *
 * @author: John Hoffmann
 */
public class OSUpdateController extends CompoundMessagePipe {
	private OSRequestScheduler requestScheduler;
	private SOAPInterface arrowSoapInterface = null;
	private OSResponseConverter responseConverter = null;
	private TimedRequest requester = null;
	private OSRequestFormatter requestFormatter = null;
	private ArrowConfiguration arrowConfiguration = null;
	private ArrowConnection arrowConnection = null;
	protected transient java.beans.PropertyChangeSupport propertyChange;
	private OSMessageQueue messageQueue = null;
	private OSRetryBean retry = null;
	private Log4JPrinter requestPrinter = null;
	private Log4JPrinter replyPrinter = null;
	private OSDuplicateFilter duplicateFilter = null;
	private MessagePipe nypTrainsFilter = null;
	private String territory = null;
	
	/**
	 * ArrowOSUpdateController constructor comment.
	 */
	public OSUpdateController(String territory) {
		super();
		this.territory = territory;
		nypTrainsFilter = new SimplePipe();
		initialize();
	}
	
	public OSUpdateController(NYPTrainsFilter filter, String territory) {
	    super();
		this.territory = territory;
	    nypTrainsFilter = filter;
	    initialize();
	}
	
	/**
	 * The addPropertyChangeListener method was generated to support the propertyChange field.
	 * @param listener java.beans.PropertyChangeListener
	 */
	public synchronized void addPropertyChangeListener(
		java.beans.PropertyChangeListener listener) {
		getPropertyChange().addPropertyChangeListener(listener);
	}
	/**
	 * The addPropertyChangeListener method was generated to support the propertyChange field.
	 * @param propertyName java.lang.String
	 * @param listener java.beans.PropertyChangeListener
	 */
	public synchronized void addPropertyChangeListener(
		java.lang.String propertyName,
		java.beans.PropertyChangeListener listener) {
		getPropertyChange().addPropertyChangeListener(propertyName, listener);
	}

	/**
	 * The firePropertyChange method was generated to support the propertyChange field.
	 * @param evt java.beans.PropertyChangeEvent
	 */
	public void firePropertyChange(java.beans.PropertyChangeEvent evt) {
		getPropertyChange().firePropertyChange(evt);
	}
	/**
	 * The firePropertyChange method was generated to support the propertyChange field.
	 * @param propertyName java.lang.String
	 * @param oldValue int
	 * @param newValue int
	 */
	public void firePropertyChange(java.lang.String propertyName, int oldValue, int newValue) {
		getPropertyChange().firePropertyChange(propertyName, oldValue, newValue);
	}
	/**
	 * The firePropertyChange method was generated to support the propertyChange field.
	 * @param propertyName java.lang.String
	 * @param oldValue java.lang.Object
	 * @param newValue java.lang.Object
	 */
	public void firePropertyChange(
		java.lang.String propertyName,
		java.lang.Object oldValue,
		java.lang.Object newValue) {
		getPropertyChange().firePropertyChange(propertyName, oldValue, newValue);
	}
	/**
	 * The firePropertyChange method was generated to support the propertyChange field.
	 * @param propertyName java.lang.String
	 * @param oldValue boolean
	 * @param newValue boolean
	 */
	public void firePropertyChange(
		java.lang.String propertyName,
		boolean oldValue,
		boolean newValue) {
		getPropertyChange().firePropertyChange(propertyName, oldValue, newValue);
	}
	/**
	 * Return the ArrowConfiguration property value.
	 * @return com.amtrak.config.ArrowConfiguration
	 */
		private com.amtrak.config.ArrowConfiguration getArrowConfiguration() {
		return arrowConfiguration;
	}
	/**
	 * Return the ArrowSoapInterface property value.
	 * @return com.amtrak.ats.ArrowServerInterface
	 */
	private SOAPInterface getArrowSoapInterface() {
		if (arrowSoapInterface == null) {
			arrowSoapInterface = new com.amtrak.esb.SOAPInterface();
		}
		return arrowSoapInterface;
	}
	/**
	 * Method generated to support the promotion of the Configuration attribute.
	 * @return com.amtrak.config.ArrowConfiguration
	 */
	public com.amtrak.config.ArrowConfiguration getConfiguration() {
		return getArrowConfiguration();
	}

	/**
	 * Return the MessageQueue property value.
	 * @return com.amtrak.messagebean.beans.MessageQueue
	 */
	/* WARNING: THIS METHOD WILL BE REGENERATED. */
	private com.amtrak.esb.OSMessageQueue getMessageQueue() {
		if (messageQueue == null) {
			messageQueue = new com.amtrak.esb.OSMessageQueue();
			messageQueue.setQueueName("OSUpdateQueue");
			messageQueue.setRetryBean(getRetry());
		}
		return messageQueue;
	}
	/**
	 * Accessor for the propertyChange field.
	 * @return java.beans.PropertyChangeSupport
	 */
	protected java.beans.PropertyChangeSupport getPropertyChange() {
		if (propertyChange == null) {
			propertyChange = new java.beans.PropertyChangeSupport(this);
		};
		return propertyChange;
	}
	/**
	 * Return the Requester property value.
	 * @return com.amtrak.messagebean.beans.TimedRequest
	 */
	private com.amtrak.messagebean.beans.TimedRequest getRequester() {
		if (requester == null) {
			requester = new com.amtrak.messagebean.beans.TimedRequest();
			requester.setTimeoutMilles(30000);
		}
		return requester;
	}
	/**
	 * Return the RequestFormatter property value.
	 * @return com.amtrak.ats.ArrowOSRequestFormatter
	 */
	private OSRequestFormatter getRequestFormatter() {
		if (requestFormatter == null) {
			requestFormatter = new com.amtrak.esb.OSRequestFormatter(this.territory);
		}
		return requestFormatter;
	}
	/**
	 * Return the ResponseConverter property value.
	 * @return com.amtrak.ats.ArrowOSResponseConverter
	 */
	private OSResponseConverter getResponseConverter() {
		if (responseConverter == null) {
			responseConverter = new com.amtrak.esb.OSResponseConverter();
			responseConverter.setMessageListener(this);
		}
		return responseConverter;
	}
	/**
	 * Return the Retry property value.
	 * @return com.amtrak.ats.ArrowOSRetryBean
	 */
	private OSRetryBean getRetry() {
		if (retry == null) {
			retry = new com.amtrak.esb.OSRetryBean();
			if (getArrowConfiguration() != null) {
				retry.setRetryableErrors(getArrowConfiguration().getRetryableErrors());
			} else {
				retry.setRetryableErrors(new String[0]);
			}

		}
		return retry;
	}
	/**
	 * The hasListeners method was generated to support the propertyChange field.
	 * @return boolean
	 * @param propertyName java.lang.String
	 */
	public synchronized boolean hasListeners(java.lang.String propertyName) {
		return getPropertyChange().hasListeners(propertyName);
	}
	/**
	 * Initializes connections
	 * @exception java.lang.Exception The exception description.
	 */

	private void initConnections() {

		getRequester().setServerInterface(getArrowSoapInterface());
		if (getConfiguration() != null) {
			getRequestFormatter().setConfiguration(getConfiguration());
			getArrowSoapInterface().setSoapConfiguration(getArrowConnection());
			getResponseConverter().setConfiguration(getConfiguration());
			getRequester().setTimeoutMilles(getArrowConnection().getTimeout() * 1000000);
			getRetry().setRetryableErrors(arrowConfiguration.getRetryableErrors());
		}

		getRetry().setRetryListener(getMessageQueue());

	}
	/**
	 * Initialize the class.
	 */
	private void initialize() {
		initConnections();
		initListeners();
	}
	/**
	 * Creates the compound pipe by linking together a request formatter, a
	 * reply formater, and an interface bean.
	 */
	private void initListeners() {

		//
		// link the pipes together - requestformatter -> requester -> replyformatter
		//

		addMessageListener(getRequestFormatter());
		addMessageListener(nypTrainsFilter);
		addMessageListener(getDuplicateFilter());
		addMessageListener(getRequestScheduler());
		addMessageListener(getMessageQueue());
		addMessageListener(getRequestPrinter());
		addMessageListener(getRequester());
		addMessageListener(getReplyPrinter());
		addMessageListener(getRetry());
		addMessageListener(getResponseConverter());

		// Now start the message queue
		getMessageQueue().setState(MessageQueue.PROCESS);

	}
	/**
	 * @returns an ScheduleOSRequest bean.
	 */
	private OSRequestScheduler getRequestScheduler() {
		
		if (requestScheduler == null) {
			requestScheduler = new OSRequestScheduler();
		}
		
		return requestScheduler;

	}

	/**
	 * The removePropertyChangeListener method was generated to support the propertyChange field.
	 * @param listener java.beans.PropertyChangeListener
	 */
	public synchronized void removePropertyChangeListener(
		java.beans.PropertyChangeListener listener) {
		getPropertyChange().removePropertyChangeListener(listener);
	}
	/**
	 * The removePropertyChangeListener method was generated to support the propertyChange field.
	 * @param propertyName java.lang.String
	 * @param listener java.beans.PropertyChangeListener
	 */
	public synchronized void removePropertyChangeListener(
		java.lang.String propertyName,
		java.beans.PropertyChangeListener listener) {
		getPropertyChange().removePropertyChangeListener(propertyName, listener);
	}
	/**
	 * Set the ArrowConfiguration to a new value.
	 * @param newValue com.amtrak.config.ArrowConfiguration
	 */
	private void setArrowConfiguration(com.amtrak.config.ArrowConfiguration newValue) {
		if (arrowConfiguration != newValue) {
			com.amtrak.config.ArrowConfiguration oldValue = getArrowConfiguration();
			arrowConfiguration = newValue;
			getRequestFormatter().setConfiguration(newValue);
			getResponseConverter().setConfiguration(newValue);
			getRetry().setRetryableErrors(arrowConfiguration.getRetryableErrors());
			firePropertyChange("Configuration", oldValue, newValue);
		};
	}
	

	
	/**
	 * Method generated to support the promotion of the Configuration attribute.
	 * @param arg1 com.amtrak.config.ArrowConfiguration
	 */
	public void setConfiguration(com.amtrak.config.ArrowConfiguration arg1) {
		setArrowConfiguration(arg1);
	}

	/**
	 * Insert the method's description here.
	 * Creation date: (11/20/2002 1:38:53 PM)
	 * @param listener com.amtrak.messagebean.MessageListener
	 */
	public void setMessageListener(MessageListener listener) {
		getResponseConverter().setMessageListener(listener);
	}
	/**
	 * Gets the Arrow reply printer
	 * @return - the printer
	 */
	public Log4JPrinter getReplyPrinter() {
		if (replyPrinter == null) {
			replyPrinter = new Log4JPrinter();
			replyPrinter.setMessageHeaderIncluded(true);
			replyPrinter.setName(Log4JPrinter.class.getName() + ".ArrowOSReplyPrinter");
		}
		return replyPrinter;
	}

	/**
	 * Gets the request printer.
	 * @return - the request printer.
	 */
	public Log4JPrinter getRequestPrinter() {
		if (requestPrinter == null) {
			requestPrinter = new Log4JPrinter();
			requestPrinter.setMessageHeaderIncluded(true);
			requestPrinter.setName(Log4JPrinter.class.getName() + ".ArrowOSRequestPrinter");
		}
		return requestPrinter;
	}

	/**
	 * @return
	 */
	public ArrowConnection getArrowConnection() {
		return arrowConnection;
	}

	/**
	 * @param connection
	 */
	public void setArrowConnection(ArrowConnection connection) {
		if (arrowConnection != connection) {
			arrowConnection = connection;
			getRequestFormatter().setArrowConnection(connection);
			getArrowSoapInterface().setSoapConfiguration(connection);
			getRequester().setTimeoutMilles(connection.getTimeout() * 1000);
		};
	}

	/**
	 * Gets the duplicate filter.
	 * @return
	 */
	private OSDuplicateFilter getDuplicateFilter() {
		if (duplicateFilter == null) {
			duplicateFilter = new OSDuplicateFilter();
		}
		return duplicateFilter;
	}
	

}
