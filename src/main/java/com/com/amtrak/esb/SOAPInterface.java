package com.amtrak.esb;
/* 
 * 07/10/2019 BB   UN-1291 Filter MARC trains to not request consist from LMS (ESB).
 */

import com.amtrak.config.ArrowConnection;
import com.amtrak.esb.SOAPServices;
import java.net.*;
import java.util.Iterator;
import java.util.List;
import java.io.*;
import com.amtrak.util.*;
import com.amtrak.messagebean.*;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRS;
import com.amtrak.TrainInfov2.TrainInfoRQ;
import com.amtrak.TrainInfov2.TrainInfoRQ.TrainInfo.Train;
import com.amtrak.TrainInfov2.TrainInfoRS;
import com.amtrak.TrainInfov2.TrainInfoRS.TrainDetails;
import com.amtrak.TrainInfov2.TrainInfoRS.TrainDetails.TrainDetail;
import com.amtrak.TrainManifest.ErrorType;
import com.amtrak.TrainManifest.ErrorsType;
import com.amtrak.TrainManifest.TrainManifestRQ;
import com.amtrak.TrainManifest.TrainManifestRS;


/**
 * Arrow server interface.
 *
 * Sends the specified message to the Arrow subsystem and receives
 * the reply.
 *
 * @author: 
 */
public class SOAPInterface extends AbstractServerInterface {
	private ArrowConnection fieldConfiguration = null;
	private URL _URL;
	private HttpURLConnection _HttpURLConnection;
	public static final byte[] NULL_BYTES = null;
	private boolean doctypeRequired = true;
	private SOAPServices soapServices = null;
	ArrowConnection connection = null;

	public SOAPServices getSoapServices() {
		if (soapServices == null) {
			soapServices = new SOAPServices(connection);
		}
		return soapServices;
	}
	public void setSoapServices(SOAPServices soapServices) {
		this.soapServices = soapServices;
	}
	static Object[][] DOCTYPE_MAP_DATA =
		{
			{ UpdateTrainStatusRQ.class, "UpdateTrainStatusRQ SYSTEM \"DTD\\UpdateTrainStatusRQ.dtd\"" },
			{ UpdateTrainStatusRS.class, "UpdateTrainStatusRS SYSTEM \"DTD\\UpdateTrainStatusRS.dtd\"" },
			{ TrainInfoRQ.class, "TrainInfoRQ SYSTEM \"DTD\\TrainInfoRQ.dtd\"" },
			{ TrainInfoRS.class, "TrainInfoRS SYSTEM \"DTD\\TrainInfoRS.dtd\"" }, 
			{ TrainManifestRQ.class, "TrainManifestRQ SYSTEM \"DTD\\TrainManifestRQ.dtd\"" },
			{ TrainManifestRS.class, "TrainManifestRS SYSTEM \"DTD\\TrainManifestRS.dtd\"" }
	};
	private transient java.util.Map<Object, Object> doctypeMap = null;
	private java.lang.String fieldMessageSent = new String();
	protected transient java.beans.PropertyChangeSupport propertyChange;
	/**
	 * ArrowServerInterface constructor.
	 */
	public SOAPInterface() {
		super();
		// establish the connection ahead of the first send request
		// this may throw an IOException
		// resetConnection();
	}
	/**
	 * Adds a doctype processing instruction
	 * @return java.lang.String
	 * @param xml com.amtrak.util.XMLSource
	 * @param s java.lang.String
	 */
	private String addDoctype(XMLSource xml, String s) {
		getLogger().info("addDoctype: called for string:\n" + s);

		Object e = null;
		try {
			e = xml.getXmlBean();
		} catch (Exception ex) {
			getLogger().error("Unable to determine doctype: " + ex.getMessage());
			return s;
		}
		if (e == null) {
			String xmls = new String(xml.getXML());
			getLogger().error(
				"Unable to determine doctype: no class exists for " + xmls.substring(0, 50));
			return s;
		}

		String doctype = (String) getDoctypeMap().get(e.getClass());
		if (doctype == null) {
			getLogger().error(
				"Unable to determine doctype:  unknown class " + e.getClass().getName());
			return s;
		}

		StringBuffer sb = new StringBuffer(s);
		int index = s.indexOf("?>");
		if (index > 0) {
			sb.insert(index + 2, "\n<!DOCTYPE " + doctype + ">");

			// also correct the standalone attribute of the string buffer
			int standaloneIndex = s.indexOf("standalone");
			if ((standaloneIndex > 0) && (standaloneIndex < index)) {
				// standalone already there
				int yesIndex = s.indexOf("yes", standaloneIndex + 11);
				if ((yesIndex > standaloneIndex + 10) && yesIndex < index) {
					// we have no for an answer
					sb.replace(yesIndex, yesIndex + 3, "no");
				}
			}
		} else {
			getLogger().error("Unable to add doctype: No <?XML ?> header");
			return s;
		}

		return sb.toString();
	}
	/**
	 * The addPropertyChangeListener method was generated to support the propertyChange field.
	 */
	public synchronized void addPropertyChangeListener(
		java.beans.PropertyChangeListener listener) {
		getPropertyChange().addPropertyChangeListener(listener);
	}
	/**
	 * The addPropertyChangeListener method was generated to support the propertyChange field.
	 */
	public synchronized void addPropertyChangeListener(
		java.lang.String propertyName,
		java.beans.PropertyChangeListener listener) {
		getPropertyChange().addPropertyChangeListener(propertyName, listener);
	}
	/**
	 * The firePropertyChange method was generated to support the propertyChange field.
	 */
	public void firePropertyChange(java.beans.PropertyChangeEvent evt) {
		getPropertyChange().firePropertyChange(evt);
	}
	/**
	 * The firePropertyChange method was generated to support the propertyChange field.
	 */
	public void firePropertyChange(java.lang.String propertyName, int oldValue, int newValue) {
		getPropertyChange().firePropertyChange(propertyName, oldValue, newValue);
	}
	/**
	 * The firePropertyChange method was generated to support the propertyChange field.
	 */
	public void firePropertyChange(
		java.lang.String propertyName,
		java.lang.Object oldValue,
		java.lang.Object newValue) {
		getPropertyChange().firePropertyChange(propertyName, oldValue, newValue);
	}
	/**
	 * The firePropertyChange method was generated to support the propertyChange field.
	 */
	public void firePropertyChange(
		java.lang.String propertyName,
		boolean oldValue,
		boolean newValue) {
		getPropertyChange().firePropertyChange(propertyName, oldValue, newValue);
	}
	/**
	 * Gets the configuration property (com.amtrak.config.ArrowConnection) value.
	 * @return The configuration property value.
	 * @see #setConfiguration
	 */
	public com.amtrak.config.ArrowConnection getConfiguration() {
		return fieldConfiguration;
	}
	/**
	 * Gets the configuration property (com.amtrak.config.ArrowConnection) value.
	 * @return The configuration property value.
	 * @see #setConfiguration
	 */
	public com.amtrak.esb.SOAPServices getSoapConfig() {
		return soapServices;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (2/26/2003 9:02:10 AM)
	 * @return java.util.Map
	 */
	private java.util.Map<Object, Object> getDoctypeMap() {
		if (doctypeMap == null) {
			doctypeMap = new java.util.HashMap<Object, Object>();
			for (int i = 0; i < DOCTYPE_MAP_DATA.length; i++) {
				doctypeMap.put(DOCTYPE_MAP_DATA[i][0], DOCTYPE_MAP_DATA[i][1]);
			}
		}
		return doctypeMap;
	}
	/**
	 * Gets the messageSent property (java.lang.String) value.
	 * @return The messageSent property value.
	 * @see #setMessageSent
	 */
	public java.lang.String getMessageSent() {
		return fieldMessageSent;
	}
	/**
	 * Accessor for the propertyChange field.
	 */
	protected java.beans.PropertyChangeSupport getPropertyChange() {
		if (propertyChange == null) {
			propertyChange = new java.beans.PropertyChangeSupport(this);
		};
		return propertyChange;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (5/8/2002 11:33:10 AM)
	 * @return java.net.URL
	 */
	private URL getURL() throws MalformedURLException {
		if (_URL == null) {
			_URL = new URL(getConfiguration().getArrowURL());
		}
		return _URL;
	}
	/**
	 * The hasListeners method was generated to support the propertyChange field.
	 */
	public synchronized boolean hasListeners(java.lang.String propertyName) {
		return getPropertyChange().hasListeners(propertyName);
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (2/25/2003 2:02:45 PM)
	 * @return boolean
	 */
	public boolean isDoctypeRequired() {
		return doctypeRequired;
	}
	/**
	 * Reset the HTTP connection to the Arrow Interface server.
	 * Creation date: (5/10/2002 10:40:58 AM)
	 */
	public void openConnection() throws IOException {
		if (_HttpURLConnection != null) {
			resetConnection();
		}
		// open an HTTP connection
		_HttpURLConnection = (HttpURLConnection) getURL().openConnection();
		// prepare  the connection to handle a POST command
		_HttpURLConnection.setDoOutput(true);
	}
	/**
	 * Sends the data to the remote system and waits for a reply.
	 *
	 * The basic rules for this function are:
	 *    1) It should not return until the request has been sent
	 *       and the reply received (or an error occurred).
	 *    2) It does not have to time the request, that is being
	 *       done externally.
	 *    3) It should return true if the request was successful, false
	 *       if the request failed.
	 *
	 * @param request - the data to be sent.
	 * @return boolean - true, the request succeeded and there is data.
	 *                   false, the request failed.
	 */
	protected void performSendRequest(com.amtrak.util.XMLSource request)
		throws ServerInterfaceException {

		setMessageSent("");
		try {
			String s = new String(request.getXML(), "ISO8859_1");
			if (isDoctypeRequired()) {
				s = addDoctype(request, s);
			}
			setMessageSent(s);
			if (getLogger().isInfoEnabled()) {
				logRequest(request);
			}

			if ( request.getXmlBean() instanceof TrainInfoRQ ) {
				TrainInfoRQ req = (TrainInfoRQ) request.getXmlBean();

				List<Train> trainlist = req.getTrainInfo().getTrain();
				Iterator<Train> trainIter = trainlist.listIterator();
				String trainId = "0";
				if (trainIter.hasNext()){
				   trainId = trainIter.next().getTrainNumber();
				} 
				TrainInfoRS resp = null;
				boolean marc_train = true;
				// MARC train Ids are 4 digits beginning with a 9. MARC trains do not have
				// consist so don't send a Train Info request to LMS (via the ESB). UN-1291
				if ( ! (trainId.substring(0,1).equals("9") && trainId.length() == 4 )){
					resp = getSoapServices().processTrainInfo(req);
					marc_train = false;
				}
				if (resp == null) { // processTrainInfo failed or it is a MARC train.
					if (!marc_train)
						getLogger().info("performSendRequest: processTrainInfo returned null");

					resp = new TrainInfoRS();
					TrainInfoRS.TrainDetails details = new TrainDetails();
					TrainInfoRS.TrainDetails.TrainDetail detail = new TrainDetail();
					detail.setTrainNumber(trainId);
					resp.setTrainDetails(details);
					
					//throw new ServerInterfaceException("processTrainInfo returned null");
				}
				saveResponse(resp);
			}
			else if ( request.getXmlBean() instanceof TrainManifestRQ ) {
				TrainManifestRQ req = (TrainManifestRQ) request.getXmlBean();
				TrainManifestRS resp = getSoapServices().getCrewManifest(req);
				if (resp == null) {
					String trainId = req.getCrewManifest().getTrainNumber();
					getLogger().info("performSendRequest:getCrewManifest for train " + trainId + " returned null");
					//Build an error response
					resp = new TrainManifestRS();
					ErrorType err = new ErrorType();
					ErrorsType errs = new ErrorsType();
					err.setType("0");
					err.setCode("000");
					err.setValue("getCrewManifest returned null");
					errs.getError().add(err);
					resp.setErrors(errs);
				}
				saveResponse(resp);
			}
			else if ( request.getXmlBean() instanceof UpdateTrainStatusRQ ) {
				UpdateTrainStatusRQ req = (UpdateTrainStatusRQ) request.getXmlBean();
				UpdateTrainStatusRS resp = getSoapServices().processUpdateTrainStatus(req);
				if (resp == null) {
					getLogger().info("performSendRequest: processTrainInfo returned null");
					//throw new ServerInterfaceException("processTrainInfo returned null");
				}
				saveResponse(resp);
			}
			else {
				getLogger().info("performSendRequest: Unexpected message type received" + request.getXmlBean().getClass().getName());
				//throw new ServerInterfaceException("Unexpected message type received" + request.getXmlBean().getClass().getName());
			}
		} catch (IOException e) {
			throw new ServerInterfaceException(e);
		}
	}
	
	/**
	 * Insert the method's description here.
	 * Creation date: (5/22/2003 3:16:18 PM)
	 * @return java.lang.StringBuffer
	 * @param sb java.lang.StringBuffer
	 */
	private StringBuffer removeDoctype(StringBuffer original) {

		StringBuffer sb = new StringBuffer(original.toString());

		// remove the doctype
		int docTypeIndex = sb.toString().toUpperCase().indexOf("<!DOCTYPE");
		if (docTypeIndex > 0) {
			int docTypeEnd = sb.toString().indexOf(">", docTypeIndex);
			sb.delete(docTypeIndex, docTypeEnd + 1);
		}

		// and look for the standalone entry
		int xmlHeaderEnd = sb.toString().indexOf("?>");
		if (xmlHeaderEnd > 0) {
			int noIndex = sb.toString().substring(0, xmlHeaderEnd).toUpperCase().indexOf("NO");
			if (noIndex > 0) {
				sb.delete(noIndex, noIndex + 1);
			}
		}

		return sb;
	}
	/**
	 * The removePropertyChangeListener method was generated to support the propertyChange field.
	 */
	public synchronized void removePropertyChangeListener(
		java.beans.PropertyChangeListener listener) {
		getPropertyChange().removePropertyChangeListener(listener);
	}
	/**
	 * The removePropertyChangeListener method was generated to support the propertyChange field.
	 */
	public synchronized void removePropertyChangeListener(
		java.lang.String propertyName,
		java.beans.PropertyChangeListener listener) {
		getPropertyChange().removePropertyChangeListener(propertyName, listener);
	}
	/**
	 * Reset the HTTP connection to the Arrow Interface server.
	 * Creation date: (5/10/2002 10:40:58 AM)
	 */
	public void resetConnection() throws IOException {
		if (_HttpURLConnection != null) {
			_HttpURLConnection.disconnect();
			_HttpURLConnection = null;
		}
	}
	
	/**
	 * Insert the method's description here.
	 * Creation date: (5/28/2017 2:30:12 PM)
	 */
	public void saveResponse(Object response) {
			setJAXBData(response);
	}
	/**
	 * Sets the configuration property (com.amtrak.config.ArrowConfiguration) value.
	 * @param configuration The new value for the property.
	 * @see #getConfiguration
	 */

	public void setSoapConfiguration(ArrowConnection configuration) {
		connection = configuration;
		getSoapServices().setSoapConfig(configuration);
	}
	/**
	 * Sets a flag indicating whether or not a doctype should be included in the message.
	 * @param newDoctypeRequired boolean - true, set the doctype.
	 */
	public void setDoctypeRequired(boolean newDoctypeRequired) {
		doctypeRequired = newDoctypeRequired;
	}
	/**
	 * Sets the messageSent property (java.lang.String) value.
	 * @param messageSent The new value for the property.
	 * @see #getMessageSent
	 */
	public void setMessageSent(java.lang.String messageSent) {
		String oldValue = fieldMessageSent;
		fieldMessageSent = messageSent;
		firePropertyChange("messageSent", oldValue, messageSent);
	}
	private void logRequest(com.amtrak.util.XMLSource request) {

		try {
			Object o = request.getXmlBean();
			if (o instanceof UpdateTrainStatusRQ) {
				UpdateTrainStatusRQ rq = (UpdateTrainStatusRQ) o;
				getLogger().info(
					"Sending OSUpdate for " + formatOSrq(rq));
				
			} else if (o instanceof TrainInfoRQ) {
				TrainInfoRQ rq = (TrainInfoRQ) o;				
				getLogger().info("Requesting consist for " + rq.getTrainInfo().getTrain().get(0).getTrainNumber());
			}
		} catch (Exception e) {
		}
	}
	/**
	 * Formats the request suitable for messages.
	 * @param rq - the request
	 * @return - the formatted string.
	 */
	private String formatOSrq(UpdateTrainStatusRQ rq) {
		StringBuffer b = new StringBuffer(rq.getTrainStatusInfo().getTrainNumber());
		b.append(" at ");
		b.append(rq.getTrainStatusInfo().getStation().getLocationCode());
		if (rq.getTrainStatusInfo().getStatus().getArrival() != null) {
			b.append(" ARR ");
			b.append(rq.getTrainStatusInfo().getStatus().getArrival().getValue().getHour());
			if (rq.getTrainStatusInfo().getStatus().getArrival().getValue().getMinute() < 10) {
				b.append(":0");
			} else {
				b.append(":");
			}
			b.append(rq.getTrainStatusInfo().getStatus().getArrival().getValue().getMinute());
		}
		if (rq.getTrainStatusInfo().getStatus().getDeparture() != null) {
			b.append(" DEP ");
			b.append(rq.getTrainStatusInfo().getStatus().getDeparture().getValue().getHour());
			if (rq.getTrainStatusInfo().getStatus().getDeparture().getValue().getMinute() < 10) {
				b.append(":0");
			} else {
				b.append(":");
			}
			b.append(rq.getTrainStatusInfo().getStatus().getDeparture().getValue().getMinute());
		}
		return b.toString();
	}
	public void setPropertyChange(java.beans.PropertyChangeSupport propertyChange) {
		this.propertyChange = propertyChange;
	}
}
