/**
 * 
 * 04/24/2017 BB SPR-U565 Minor changes for JAXB 2.0
 * 12/20/2017 BB SPR-U198 Fix DecimalFormat to be thread safe.
 */
package com.amtrak.njt2;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;

import javax.xml.bind.JAXBException;

import com.amtrak.cctip.CCTIPStreamFormatter;
import com.amtrak.messagebean.IOStreamFormatter;
import com.amtrak.messagebean.IOStreamFormatterFactory;
import com.amtrak.messageevent.DataMessageEvent;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.messageevent.ReplyMessageEvent;
import com.amtrak.messageevent.RequestMessageEvent;
import com.amtrak.messages.AuditMessage;
import com.amtrak.messages.DeviceStatus;
import com.amtrak.messages.ErrorMessage;
import com.amtrak.messages.MessageBody;
import com.amtrak.messages.MessageEnvelope;
import com.amtrak.messages.MessageHeader;
import com.amtrak.messages.OSUpdate;
import com.amtrak.messages.ObjectFactory;
import com.amtrak.messages.StateMessage;
import com.amtrak.messages.TrainInfo;
import com.amtrak.messages.TrainInfoRequest;
import com.amtrak.util.JAXBXMLSource;

/**
 * @author Ron Ploeg
 * TODO - remove this class, revert to CCTIPStreamFormatter 
 *
 */
public class NJT2CCTIPStreamFormatter 
	extends com.amtrak.messagebean.AbstractXMLStreamFormatter
	implements IOStreamFormatterFactory {
	private String CONTENT_TRAININFO_REQUEST = "TrainInfoRequest";
	private String CONTENT_TRAININFO = "TrainInfo";
	private String CONTENT_OSUPDATE = "OsUpdate";
	private String CONTENT_ERRORMESSAGE = "ErrorMessage";
	private String CONTENT_AUDITMESSAGE = "AuditMessage";
	private String CONTENT_DEVICESTATUS = "DeviceStatus";
	private static transient long txId = 0;
	private final static transient java.lang.String NUMBER_FORMAT_MASK = "00000000";
    // SPR-U198 Use ThreadLocal to create a thread safe formatter.
    private final static transient ThreadLocal<DecimalFormat> NUMBER_FORMAT =
	new ThreadLocal<DecimalFormat> () {
		@Override
		protected DecimalFormat initialValue() {
			return new DecimalFormat(NUMBER_FORMAT_MASK);
		}
};
	private final java.io.ByteArrayOutputStream byteArrayStream = new ByteArrayOutputStream(1000);
	private static final String ENCLOSING_TAGS = "MessageEnvelope"; // xml doc types handled
	
	private boolean includeLength = false;
	/**
	 * CCTIPStreamFormatter constructor.
	 */
	public NJT2CCTIPStreamFormatter() {
		super();
		setEnclosingTags(ENCLOSING_TAGS);
		//getLogger().setLevel(Level.DEBUG);
	}
	/**
	 * Returns just the class portion of the full name.
	 * <p>
	 * For example, given <qt>java.util.List<qt>, returns <qt>List<qt>
	 * @return java.lang.String
	 * @param fullName java.lang.String
	 */
	/*
	private String className(String fullName) {
	
		String retValue = "";
		java.util.StringTokenizer tk = new java.util.StringTokenizer(fullName, ".");
		while (tk.hasMoreElements()) {
			retValue = tk.nextToken();
		}
		
		return retValue;
	}
	*/
	/**
	 * Convets an audit message from a AuditMessageType to an AuditMessage.
	 * @return com.amtrak.messages.AuditMessage
	 * @param type com.amtrak.messages.AuditMessageType
	 */
	private AuditMessage convertToRoot(AuditMessage type) {
		if (type instanceof AuditMessage) {
			return (AuditMessage) type;
		}
	
		try {
			JAXBXMLSource xml = new JAXBXMLSource(AuditMessage.class);
			AuditMessage root = (AuditMessage) xml.getXmlBean();
	
			root.setAuditCode(type.getAuditCode());
			root.setAuditSubCode(type.getAuditSubCode());
			root.setAuditText(type.getAuditText());
	
			return root;
		} catch (ClassNotFoundException cnfe) {
			getLogger().error("Unable to create " + AuditMessage.class.getName(), cnfe);
			return null;
		}
	
	}
	/**
	 * Converts an state message Type object into a root object.
	 * @return com.amtrak.messages.StateMessage
	 * @param type com.amtrak.messages.StateMessageType
	 */
	private com.amtrak.messages.StateMessage convertToRoot(StateMessage type) {
		if (type instanceof com.amtrak.messages.StateMessage) {
			return (com.amtrak.messages.StateMessage) type;
		}
	
		try {
			JAXBXMLSource xml = new JAXBXMLSource(com.amtrak.messages.StateMessage.class);
			com.amtrak.messages.StateMessage root =
				(com.amtrak.messages.StateMessage) xml.getXmlBean();
	
			root.setName(type.getName());
			root.setStatus(type.getStatus());
			root.setType(type.getType());
	
			return root;
		} catch (ClassNotFoundException cnfe) {
			getLogger().error("Unable to create " + ErrorMessage.class.getName(), cnfe);
			return null;
		}
	}
	
	/**
	 * Converts an state message Type object into a root object.
	 * @return com.amtrak.messages.StateMessage
	 * @param type com.amtrak.messages.StateMessageType
	 */
	private com.amtrak.messages.DeviceStatus convertToRoot(DeviceStatus type) {
		if (type instanceof com.amtrak.messages.DeviceStatus) {
			return (com.amtrak.messages.DeviceStatus) type;
		}
	
		try {
			JAXBXMLSource xml = new JAXBXMLSource(com.amtrak.messages.DeviceStatus.class);
			com.amtrak.messages.DeviceStatus root =
				(com.amtrak.messages.DeviceStatus) xml.getXmlBean();
			
			root.getStatus().clear();
			root.getStatus().addAll(type.getStatus());
			return root;
		} catch (ClassNotFoundException cnfe) {
			getLogger().error("Unable to create " + ErrorMessage.class.getName(), cnfe);
			return null;
		}
	}
	
	
	
	/**
	 * Converts an error message Type object into a root object.
	 * @return com.amtrak.messages.ErrorMessage
	 * @param type com.amtrak.messages.ErrorMessageType
	 */
	private com.amtrak.messages.ErrorMessage convertToRoot(ErrorMessage type) {
		if (type instanceof com.amtrak.messages.ErrorMessage) {
			return (com.amtrak.messages.ErrorMessage) type;
		}
	
		try {
			JAXBXMLSource xml = new JAXBXMLSource(com.amtrak.messages.ErrorMessage.class);
			com.amtrak.messages.ErrorMessage root =
				(com.amtrak.messages.ErrorMessage) xml.getXmlBean();
	
			root.setErrorDetail(type.getErrorDetail());
			root.setErrorSource(type.getErrorSource());
			root.setErrorText(type.getErrorText());
	
			return root;
		} catch (ClassNotFoundException cnfe) {
			getLogger().error("Unable to create " + ErrorMessage.class.getName(), cnfe);
			return null;
		}
	}
	/**
	 * Converts OSUpdateType object to an OSUpdate object
	 * @return com.amtrak.messages.OSUpdate
	 * @param type com.amtrak.messages.OSUpdateType
	 */
	private OSUpdate convertToRoot(OSUpdate type) {
		if (type instanceof OSUpdate) {
			return (OSUpdate) type;
		}
	
		try {
			JAXBXMLSource xml = new JAXBXMLSource(OSUpdate.class);
			OSUpdate root = (OSUpdate) xml.getXmlBean();
	
			root.setOSTime(type.getOSTime());
			root.setRRCompany(type.getRRCompany());
			root.setRunDate(type.getRunDate());
			root.setTrainName(type.getTrainName());
	
			return root;
		} catch (ClassNotFoundException cnfe) {
			getLogger().error("Unable to create " + OSUpdate.class.getName(), cnfe);
			return null;
		}
	}
	/**
	 * converts a TrainInfoRequestType to a TrainInfoRequest object
	 * @return com.amtrak.messages.TrainInfoRequest
	 * @param type com.amtrak.messages.TrainInfoRequestType
	 */
	private TrainInfoRequest convertToRoot(TrainInfoRequest type) {
		if (type instanceof TrainInfoRequest) {
			return (TrainInfoRequest) type;
		}
	
		try {
			JAXBXMLSource xml = new JAXBXMLSource(TrainInfoRequest.class);
			TrainInfoRequest root = (TrainInfoRequest) xml.getXmlBean();
	
			root.setDirection(type.getDirection());
			root.setRequestConsist(type.isRequestConsist());
			root.setRequestCrew(type.isRequestCrew());
			root.setRequestDirection(type.isRequestDirection());
			root.setRequestOSTimes(type.isRequestOSTimes());
			root.setRequestReportTime(type.isRequestReportTime());
			root.setRequestScheduleTimes(type.isRequestScheduleTimes());
			root.setRRCompany(type.getRRCompany());
			root.setRunDate(type.getRunDate());
			root.setTrainName(type.getTrainName());
	
			return root;
		} catch (ClassNotFoundException cnfe) {
			getLogger().error("Unable to create " + TrainInfoRequest.class.getName(), cnfe);
			return null;
		}
	}
	/**
	 * Converts a TrainInfoType object to a TrainInfo object
	 * @return com.amtrak.messages.TrainInfo
	 * @param type com.amtrak.messages.TrainInfoType
	 */
	private TrainInfo convertToRoot(TrainInfo type) {
		if (type instanceof TrainInfo) {
			return (TrainInfo) type;
		}
	
		try {
			JAXBXMLSource xml = new JAXBXMLSource(TrainInfo.class);
			TrainInfo root = (TrainInfo) xml.getXmlBean();
	
			root.setConsist(type.getConsist());
			root.setDeleteTrain(type.isDeleteTrain());
			root.setTrainID(type.getTrainID());		
			root.setDirection(type.getDirection());
			root.setReportTime(type.getReportTime());
			root.setRRCompany(type.getRRCompany());
			root.setRunDate(type.getRunDate());
			root.setTrainName(type.getTrainName());
			root.setTrainStatus(type.getTrainStatus());
			root.setEntryTime(type.getEntryTime());
			root.setExitTime(type.getExitTime());
	
			root.getCrew().addAll(type.getCrew());
			root.getOSTime().addAll(type.getOSTime());
			root.getScheduleTime().addAll(type.getScheduleTime());
			root.setCircuit(type.getCircuit());
	
			return root;
		} catch (ClassNotFoundException cnfe) {
			getLogger().error("Unable to create " + TrainInfo.class.getName(), cnfe);
			return null;
		}
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (11/26/2002 3:13:03 PM)
	 * @return java.io.ByteArrayOutputStream
	 */
	private java.io.ByteArrayOutputStream getByteArrayStream() {
		return byteArrayStream;
	}
	/**
	 * Gets a unique message transaction id everytime it is
	 * called - note, returns long converted to string.
	 *
	 * @return java.lang.String
	 */
	private String getNextTransactionId() {
		txId++;
		return Long.toString(txId);
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (4/21/2003 8:43:18 AM)
	 * @return boolean
	 */
	public boolean isIncludeLength() {
		return includeLength;
	}
	/**
	 * Reads data from the InputStream property, formats it into a
	 * MessageEvent, and sends it on its way via the MessageListener
	 * property
	 *
	 * @return boolean - true, the stream is still open and more
	 *                   data is possible.
	 *                   false, the stream terminated normally (such as
	 *					 reaching EOF on a file).
	 * @exception java.io.IOException - thrown in the case of an error on the
	 *                   stream.
	 */
	public boolean readStream() throws java.io.IOException {
	
		InputStream is = null;
		MessageEnvelope me = null;
		String messageString = null;
		
		boolean debug = getLogger().isDebugEnabled();
	
		try {
			if (debug)
				getLogger().debug("readStream() MessageEnvelope.unmarshall start");
	
			if (isIncludeLength()) {
	
				if (debug)
					getLogger().debug("readStream() .... looking for the length");
	
				// look for the length
				byte[] lengthBytes = new byte[NUMBER_FORMAT_MASK.length()];
				int lengthRead = getInputStream().read(lengthBytes);
				if (lengthRead < lengthBytes.length) {
					if (lengthRead == 0) {
						if (debug)
							getLogger().debug("readStream() ...  no data read, returning true");
						return true;
					} else if (lengthRead < 0) {
						if (debug)
							getLogger().debug("readStream() ...  end of file, returning false");
						return false;
					} else {
						getLogger().error(
							"Message fragment received reading length - expected "
								+ lengthBytes.length
								+ " bytes, got "
								+ lengthRead
								+ " bytes");
						throw new IOException(
							"Message fragment received reading length - expected "
								+ lengthBytes.length
								+ " bytes, got "
								+ lengthRead
								+ " bytes");
					}
				}
				int length = 0;
				try {
					length = NUMBER_FORMAT.get().parse(new String(lengthBytes)).intValue();
					if (debug)
						getLogger().debug("readStream() ... message length is " + length);
				} catch (java.text.ParseException pe) {
					String lengthByteString = new String(lengthBytes);
					getLogger().error("Unable to parse length (" + lengthByteString + ")", pe);
					throw new IOException("Exception occurred while parsing the length");
				}
	
				if ((length <= 0) || (length > 32000)) {
					getLogger().error("Invalid length received in header of message" + length);
					throw new IOException("Invalid length received in header");
				}
	
				byte[] message = new byte[length];
				int totalLengthRead = 0;
	
				do {
					lengthRead =
						getInputStream().read(
							message,
							totalLengthRead,
							message.length - totalLengthRead);
					if (lengthRead < 0) {
						getLogger().error(
							"Connection lost while reading message, read "
								+ totalLengthRead
								+ " of "
								+ length
								+ " bytes.");
						throw new IOException("Connection dropped while reading message");
					} else if (lengthRead == 0) {
						getLogger().error("Received 0 bytes on read, continuing");
					} else {
						totalLengthRead += lengthRead;
					}
				} while (totalLengthRead < length);
	
				messageString = new String(message);
				if (debug) {
					getLogger().debug(
						"readStream() ... read " + totalLengthRead + " bytes:\n" + messageString);
				}
	
				int offset = messageString.indexOf("<MessageEnvelope");
				if (offset < 0 || offset >= messageString.length()) {
					getLogger().error("Unable to find begining tag (<MessageEnvelope>");
					return true;
				}
				if (debug) {
					getLogger().debug(
						"readStream() ... ignore first "
							+ offset
							+ " bytes");
				}
				is = new ByteArrayInputStream(message, offset, totalLengthRead - offset);
	
			} else {
				if (debug)
					getLogger().debug("readStream() ... reading with no length");
				is = this.getNextXmlStream();
				messageString = null;
				if (is == null) {
					getLogger().debug("readStream(): normal end of file reached");
					return false;
				}
			}
	
			JAXBXMLSource xmls = new JAXBXMLSource(MessageEnvelope.class, is);
			me = (MessageEnvelope) xmls.getXmlBean();
			getLogger().debug("readStream() MessageEnvelope.unmarshall done");
		} catch (JAXBException e) {
			getLogger().error(
				getMessageSource() + ": Error occurred while converting message, message will be ignored\n",
				e);
			if (messageString != null) {
				getLogger().error("Message follows:\n");
			}
			return true;
		} catch (ClassNotFoundException cnfe) {
			getLogger().error(
				"Unable to load " + MessageEnvelope.class.getName() + " implementation class, message will be ignored",
				cnfe);
			return true;
		}
	
		// create the message
		MessageEvent message = null;
		if ((me.getMessageHeader().getMessageType().equalsIgnoreCase("UNSOLICITED"))
			|| (me.getMessageHeader().getMessageType().equalsIgnoreCase("REPLY"))) {
	
			message = new DataMessageEvent(me.getMessageHeader(), getMessageSource());
	
		} else if (me.getMessageHeader().getMessageType().equalsIgnoreCase("REQUEST")) {
			// by convention, we include the header as the source, which should allow us
			//    to match up to the reply.
			message = new RequestMessageEvent(me.getMessageHeader(), getMessageSource());
	
		}
	
		// build the body (data) - contained in the body of the message.
		Object data;
		if (me.getMessageBody().getAuditMessage() != null) {
			data = convertToRoot(me.getMessageBody().getAuditMessage());
		} else if (me.getMessageBody().getErrorMessage() != null) {
			data = convertToRoot(me.getMessageBody().getErrorMessage());
		} else if (me.getMessageBody().getOSUpdate() != null) {
			data = convertToRoot(me.getMessageBody().getOSUpdate());
		} else if (me.getMessageBody().getTrainInfo() != null) {
			data = convertToRoot(me.getMessageBody().getTrainInfo());
		} else if (me.getMessageBody().getTrainInfoRequest() != null) {
			data = convertToRoot(me.getMessageBody().getTrainInfoRequest());
		} else if (me.getMessageBody().getStateMessage() != null) {
			data = convertToRoot(me.getMessageBody().getStateMessage());
		} else if (me.getMessageBody().getDeviceStatus() != null) {
		    data=convertToRoot(me.getMessageBody().getDeviceStatus());
		} else {
			throw new IOException("CCTIPStreamFormatter: Unknown or no data in body of message");
		}
	
		if (data != null) {
			if (getLogger().isDebugEnabled()) {
				getLogger().debug("Received data type: " + data.getClass().getName());
				getLogger().debug(data);
			}
			message.setContents(data);
			message.setContentName(data.getClass().getName());
			fireMessage(message);
		} else {
			getLogger().error(getMessageSource() + ": No data in message");
		}
		return true;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (4/21/2003 8:43:18 AM)
	 * @param newIncludeLength boolean
	 */
	public void setIncludeLength(boolean newIncludeLength) {
		includeLength = newIncludeLength;
	}
	/**
	 * Writes a message on the OutputStream specified by the 
	 * @param os java.io.OutputStream
	 * @exception java.io.IOException The exception description.
	 */
	public void writeStream(com.amtrak.messageevent.MessageEvent message)
		throws java.io.IOException {
	
		// create the standard message envelope, message header, and message body.
//		try {
			ObjectFactory f = new ObjectFactory();
			MessageEnvelope envelope = f.createMessageEnvelope();
			MessageHeader header = f.createMessageHeader();
			MessageBody body = f.createMessageBody();
	
			// format the body
			Object data;
			try {
				data = message.getContents();
				if (data == null) {
					getLogger().error(
						getMessageSource()
							+ ": No data passed in message from "
							+ message.getMessageSource());
					return;
				}
			} catch (com.amtrak.util.NoMarshallableAvailable nma) {
				getLogger().error(
					getMessageSource()
						+ ": Unable to convert data from "
						+ message.getMessageSource());
				getLogger().error(getMessageSource() + ": " + nma.getMessage(), nma);
				return;
			}
	
			String contentName = "??? UNKNOWN ???";
			if (data instanceof AuditMessage) {
				body.setAuditMessage((AuditMessage) data);
				contentName = CONTENT_AUDITMESSAGE;
			} else if (data instanceof ErrorMessage) {
				body.setErrorMessage((ErrorMessage) data);
				contentName = CONTENT_ERRORMESSAGE;
			} else if (data instanceof OSUpdate) {
				body.setOSUpdate((OSUpdate) data);
				contentName = CONTENT_OSUPDATE;
			} else if (data instanceof TrainInfo) {
				body.setTrainInfo((TrainInfo) data);
				contentName = CONTENT_TRAININFO;
			} else if (data instanceof TrainInfoRequest) {
				body.setTrainInfoRequest((TrainInfoRequest) data);
				contentName = CONTENT_TRAININFO_REQUEST;
			} else if (data instanceof DeviceStatus) { 
			    body.setDeviceStatus((DeviceStatus) data);
			    contentName = CONTENT_DEVICESTATUS;
			} else {
				getLogger().error(
					getMessageSource()
						+ "Unexpected type of data received from "
						+ message.getMessageSource()
						+ ": "
						+ data.getClass().getName());
				return;
			}
	
			// now format the header
			header.setOriginator(getMessageSource());
			header.setContents(contentName);
			switch (message.getMessageType()) {
				case MessageEvent.REPLY_MESSAGE :
	
					// reply messages are a little more complicated. Try and
					//   get the id from the messageHeader originally sent,
					//   which should be the source object of the message.
					header.setMessageType("Reply");
					ReplyMessageEvent reply = (ReplyMessageEvent) message;
					if (reply.getRequestMessage().getSource() instanceof MessageHeader) {
						MessageHeader oldHeader =
							(MessageHeader) reply.getRequestMessage().getSource();
						header.setTransactionID(oldHeader.getTransactionID());
					} else {
						getLogger().error(
							getMessageSource() + ": original header not included as Source object");
						header.setTransactionID(getNextTransactionId());
					}
					break;
	
				case MessageEvent.REQUEST_MESSAGE :
					header.setMessageType("Request");
					header.setTransactionID(getNextTransactionId());
					break;
	
				default :
					header.setMessageType("Unsolicited");
					header.setTransactionID(getNextTransactionId());
					break;
			}
	
			// add the header and body to the envelope, and send it on its way.
			envelope.setMessageHeader(header);
			envelope.setMessageBody(body);
	
			try {
				// we need to get the length, so marshal it to a byte array stream.
				getByteArrayStream().reset();
	
				JAXBXMLSource xmls = new JAXBXMLSource(envelope);
				if (xmls.validateAndLog(envelope)) {
					xmls.marshal(getByteArrayStream());
	
					// now convert it to bytes, and send the length
					byte[] output = getByteArrayStream().toByteArray();
	
					if (getLogger().isDebugEnabled()) {
						getLogger().debug(
							"Writing data length: "
								+ output.length
								+ " followed by data type: "
								+ data.getClass().getName());
						String dump = NUMBER_FORMAT.get().format(output.length) + new String(output);
						getLogger().debug(dump);
					}
	
					getLogger().debug("Writing: " + NUMBER_FORMAT.get().format((long) output.length));
					getOutputStream().write(NUMBER_FORMAT.get().format((long) output.length).getBytes());
					getLogger().debug("Write complete");
	
					// now send the data
					getLogger().debug("Writing data:");
					getOutputStream().write(output);
					getLogger().debug("Write complete, flushing");
					getOutputStream().flush();
					getLogger().debug("Flush complete");
				} else {
					getLogger().error(
						getMessageSource()
							+ ":  unable to marshall message due to validation error\n");
					return;
				}
	
			} catch (JAXBException e) {
				getLogger().error(
					getMessageSource()
						+ ":  unable to marshall message due to validation error\n"
						+ e.getMessage(),
					e);
				return;
			}
//		} catch (JAXBException jbe) {
//			getLogger().error("Unable to create message envelope", jbe);
//			return;
//		}
	}
	/**
	 * Implementation of the IOSTreamFormatterFactory method. 
	 * @see com.amtrak.messagebean.IOStreamFormatterFactory#getInstance()
	 */
	public IOStreamFormatter getInstance() {
		CCTIPStreamFormatter formatter = new CCTIPStreamFormatter();
		formatter.setIncludeLength(this.isIncludeLength());
		return formatter;
	}
}
