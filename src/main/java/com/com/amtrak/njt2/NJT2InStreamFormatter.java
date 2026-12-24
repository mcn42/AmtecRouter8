
package com.amtrak.njt2;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
//import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.util.Iterator;

import javax.xml.bind.JAXBException;

import com.amtrak.cctip.CCTIPConnectionMonitor;
import com.amtrak.messageevent.DataMessageEvent;
import com.amtrak.messageevent.MessageEvent;
//import com.amtrak.messages.DeviceStatusType;
//import com.amtrak.messages.ErrorMessage;
import com.amtrak.messages.MessageEnvelope;
//import com.amtrak.messages.TrainInfo;
//import com.amtrak.messages.TrainInfoType;
import com.amtrak.njt.AbstractNJTStreamFormatter;
import com.amtrak.config.NJT2Config;

//import com.amtrak.njt2msgs.DeviceStatus;
import com.amtrak.njt2msgs.InitConnection;
import com.amtrak.njt2msgs.InitConnection.Intlg;
import com.amtrak.njt2msgs.impl.InitConnectionImpl;
import com.amtrak.njt2msgs.impl.RegistrationImpl;
import com.amtrak.util.JAXBXMLSource;
import com.amtrak.util.TimeoutHandler;
import com.amtrak.util.Timer;

/**
 * @author John Hoffmann, Ron Ploeg
 * 
 * Copyright (c) 2004, 2009 Amtrak
 * 
 * Reads and writes messages to and from the NJT interface.
 * Intended to be used to receive messages from NJT (inbound)
 * 
 *  04/24/2017 BB SPR-U565 Minor changes for JAXB 2.0
 *  08/22/2017 BB/RP SPR-U598 Modifications for unit testing receiving data from NJT
 *  12/20/2017 BB/RP SPR-U592 Add an Idle timer that will reconnect to NJT if no 
 *                   incoming XML for a configurable amount of time.
 *  12/20/2017 BB/RP SPR-U198 Fix DecimalFormat to be thread safe.
 *  12/20/2017 BB/RP SPR-U592 Change Idle timer timeout to just send an 
 *                            InitConnection message.
 *  02/21/2018 BB    SPR-U671 Add a 2nd timer and make them optional to handle problems
 *                            with SHORE interlocking and improve NJT timeout issues.
 * 
 * */
public class NJT2InStreamFormatter extends AbstractNJTStreamFormatter {
    
	private final static transient java.lang.String NUMBER_FORMAT_MASK = "00000000";
	// SPR-U198 Use ThreadLocal to create a thread safe formatter.
	private final static transient ThreadLocal<DecimalFormat> NUMBER_FORMAT =
			new ThreadLocal<DecimalFormat> () {
				@Override
				protected DecimalFormat initialValue() {
					return new DecimalFormat(NUMBER_FORMAT_MASK);
				}
		};

	private boolean includeLength = false;
	public PropertyChangeListener myPropertyChangeListener;
	private Timer msgTimer = null;
	public boolean messageReceived;
	private boolean useNJTInitTimer = true;
	public int connTimeout;
	
	public int getConnTimeout() {
		return connTimeout;
	}

	public void setConnTimeout(int connTimeout) {
		this.connTimeout = connTimeout;
	}

	public boolean aMessageWasReceived() {
		return messageReceived;
	}

	public void setMessageReceived(boolean messageReceived) {
		this.messageReceived = messageReceived;
	}

	private class NJTMessageTimer implements TimeoutHandler {
		public NJTMessageTimer() {
		}
		
		public void processTimeout() {
			doProcessTimeout();
		}
	}

	private NJTMessageTimer njtTimeoutHandler = new NJTMessageTimer();
	
	private NJT2Config njt2config;

    public NJT2Config getNjt2config() {
		return njt2config;
	}

	public void setNjt2config(NJT2Config njt2config) {
		this.njt2config = njt2config;
	}

	/**
     * Default constructor.
     */
    public NJT2InStreamFormatter() {
        super();
        setOrigin("NJTransit");
    }
    
    public NJT2InStreamFormatter(PropertyChangeListener propertyChangeListener, NJT2Config inNJT2Config) {
        super();
        setOrigin("Amtrak");
        myPropertyChangeListener = propertyChangeListener;
        setNjt2config(inNJT2Config);
        if( inNJT2Config.getNJTInitTimeout() == null ) {
        	useNJTInitTimer = false;
        } else {
        	if( inNJT2Config.getNJTConnTimeout() != null ) {
        		setConnTimeout(inNJT2Config.getNJTConnTimeout());
        	}
        }
        setMessageReceived(false);
     }

    public boolean isIncludeLength() {
		return includeLength;
	}

    /* (non-Javadoc)
     * @see com.amtrak.messagebean.InputStreamFormatter#readStream()
     * 
     * readStream handles 3 types of messages - DeviceStatus, TrainStatus, and InitConnection.
     * DeviceStatus and TrainStatus are just forwarded.  InitConnection is intercepted and used
     * to set the allowed interlockings and to generate the initial set of active trains and status values.
     * 
     */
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
   public boolean readStream() throws IOException {
        
		InputStream is = null;
		
		boolean debug = getLogger().isDebugEnabled();
				
		try {
			if (debug)
				getLogger().debug("readStream() MessageEnvelope.unmarshall start");

			if (isIncludeLength()) {
				return readByLength();  // Is this ever used?
			} else {
				if (debug)
					getLogger().debug("readStream() ... reading with no length");
				is = this.getNextXmlStream();
				if (is == null) {
					getLogger().debug("readStream(): normal end of file reached");
					return false;
				}
			}

			JAXBXMLSource xmls = new JAXBXMLSource(com.amtrak.njt2msgs.TestDataFile.class, is);
			getLogger().debug("readStream() unmarshall done");
			DataMessageEvent message = new DataMessageEvent(getSource(), getMessageSource(), xmls);
			fireMessage(message);
		
    		// Cancel and reset a timer here. If the timer expires we need to send an
    		// init message. SPR-U592
			// If no timeout is configured then skip it, it's optional. SPR-U673
			if ( useNJTInitTimer ) { // uses both timers.
				if( msgTimer != null ) {
					msgTimer.cancel();
				}

				if( getNjt2config() != null ) {
					msgTimer = new Timer(njtTimeoutHandler, 
							getNjt2config().getNJTInitTimeout() * 60 );	// Timeout in Minutes.
					msgTimer.schedule();
					if (getNjt2config().getNJTConnTimeout() != null) {
						setConnTimeout(getNjt2config().getNJTConnTimeout());
					}
				}
			} else { 
				if (getNjt2config().getNJTConnTimeout() != null) { // uses only connection timer.
					if( msgTimer != null ) {
						msgTimer.cancel();
					}

					if( getNjt2config() != null ) {
						msgTimer = new Timer(njtTimeoutHandler, 
								getNjt2config().getNJTConnTimeout() * 60 );	// Timeout in Minutes.
						msgTimer.schedule();
						setConnTimeout(getNjt2config().getNJTConnTimeout());
					}
				}
			}
    		setMessageReceived(true);
		} catch (IOException ioe) {	
			return false;
		} catch (JAXBException e) {
			getLogger().error(
				getMessageSource() + ": Error occurred while converting message, message will be ignored\n",
				e);
			return true;
		} catch (ClassNotFoundException cnfe) {
			getLogger().error(
				"Unable to load " + MessageEnvelope.class.getName() + " implementation class, message will be ignored",
				cnfe);
			return true;
		}

//		// create the message
//		DataMessageEvent message = new DataMessageEvent(getSource(), getMessageSource(), xmls);
//		if ((me.getMessageHeader().getMessageType().equalsIgnoreCase("UNSOLICITED"))
//			|| (me.getMessageHeader().getMessageType().equalsIgnoreCase("REPLY"))) {
//
//			message = new DataMessageEvent(me.getMessageHeader(), getMessageSource());
//
//		} else if (me.getMessageHeader().getMessageType().equalsIgnoreCase("REQUEST")) {
//			// by convention, we include the header as the source, which should allow us
//			//    to match up to the reply.
//			message = new RequestMessageEvent(me.getMessageHeader(), getMessageSource());
//
//		}

		// build the body (data) - contained in the body of the message.
//		Object data;
//		if (me.getMessageBody().getTrainInfo() != null) {
//			data = convertToRoot(me.getMessageBody().getTrainInfo());
//		} else if (me.getMessageBody().getDeviceStatus() != null) {
//		    data=convertToRoot(me.getMessageBody().getDeviceStatus());
//		} else {
//			throw new IOException("NJTInStreamFormatter: Unknown or no data in body of message");
//		}
//
//		if (data != null) {
//			if (getLogger().isDebugEnabled()) {
//				getLogger().debug("Received data type: " + data.getClass().getName());
//				getLogger().debug(data);
//			}
//			message.setContents(data);
//			message.setContentName(data.getClass().getName());
//			fireMessage(message);
//		} else {
//			getLogger().error(getMessageSource() + ": No data in message");
//		}
		return true;
    }
   
   	private boolean readByLength() throws IOException {
//		InputStream is = null;
		//MessageEnvelope me = null;
		String messageString = null;
		//DeviceStatus ds = null;
		
		boolean debug = getLogger().isDebugEnabled();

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
//		is = new ByteArrayInputStream(message, offset, totalLengthRead - offset);

   		return true;
   	}

	/**
	 * Converts an state message Type object into a root object.
	 * @return com.amtrak.messages.StateMessage
	 * @param type com.amtrak.messages.StateMessageType
	 */
//	private com.amtrak.messages.DeviceStatus convertToRoot(DeviceStatusType type) {
//		if (type instanceof com.amtrak.messages.DeviceStatus) {
//			return (com.amtrak.messages.DeviceStatus) type;
//		}
//
//		try {
//			JAXBXMLSource xml = new JAXBXMLSource(com.amtrak.messages.DeviceStatus.class);
//			com.amtrak.messages.DeviceStatus root =
//				(com.amtrak.messages.DeviceStatus) xml.getXmlBean();
//			
//			root.getStatus().clear();
//			root.getStatus().addAll(type.getStatus());
//			return root;
//		} catch (ClassNotFoundException cnfe) {
//			getLogger().error("Unable to create " + ErrorMessage.class.getName(), cnfe);
//			return null;
//		}
//	}

	/**
	 * Converts a TrainInfoType object to a TrainInfo object
	 * @return com.amtrak.messages.TrainInfo
	 * @param type com.amtrak.messages.TrainInfoType
	 */
//	private TrainInfo convertToRoot(TrainInfoType type) {
//		if (type instanceof TrainInfo) {
//			return (TrainInfo) type;
//		}
//
//		try {
//			JAXBXMLSource xml = new JAXBXMLSource(TrainInfo.class);
//			TrainInfo root = (TrainInfo) xml.getXmlBean();
//
//			root.setConsist(type.getConsist());
//			root.setDeleteTrain(type.isDeleteTrain());
//			root.setTrainID(type.getTrainID());		
//			root.setDirection(type.getDirection());
//			root.setReportTime(type.getReportTime());
//			root.setRRCompany(type.getRRCompany());
//			root.setRunDate(type.getRunDate());
//			root.setTrainName(type.getTrainName());
//			root.setTrainStatus(type.getTrainStatus());
//			root.setEntryTime(type.getEntryTime());
//			root.setExitTime(type.getExitTime());
//
//			root.getCrew().addAll(type.getCrew());
//			root.getOSTime().addAll(type.getOSTime());
//			root.getScheduleTime().addAll(type.getScheduleTime());
//			root.setCircuit(type.getCircuit());
//
//			return root;
//		} catch (ClassNotFoundException cnfe) {
//			getLogger().error("Unable to create " + TrainInfo.class.getName(), cnfe);
//			return null;
//		}
//	}

	/* (non-Javadoc)
     * @see com.amtrak.messagebean.OutputStreamFormatter#writeStream(com.amtrak.messageevent.MessageEvent)
     * 
     * writeStream handles three types of messages - TrainStatus, DeviceStatus, and InitConnection
     * InitConnection messages are sent without further processing.  TrainStatus and DeviceStatus have
     * the message checked for requested interlockings, and only the requested interlockings are sent.
     */
    public synchronized void writeStream(MessageEvent message) throws IOException {
        
    	// RP: 2009-03-09 modified
    	// check building of message 
        byte[] buffer = null;
        try {
            Object o = message.getContents();
            if (o instanceof InitConnectionImpl	) {
                outputPrinter.processMessage(message);
                buffer = message.getXmlSource().getXML();
            }
            else if (o instanceof RegistrationImpl	) {
                outputPrinter.processMessage(message);
                buffer = message.getXmlSource().getXML();
            }
            else {
                getLogger().error(new String("To NJT, skipping unexpected message type: " + o.getClass().getName()).toString());
            	return;
            }
        } catch (Exception e) {
            getLogger().error("Unable to marshal message to NJT, skipping", e);
            return;
        }
       
        getOutputStream().write(buffer);
        getOutputStream().flush();
	}

	protected synchronized void initConnection(InitConnection initConnection) throws IOException {
        
        // first, set the allowed interlockings.
        allowedInterlockings.clear();
        Iterator<Intlg> i = initConnection.getIntlg().iterator();
        while (i.hasNext()) {
            allowedInterlockings.add( ( (InitConnection.Intlg)i.next()).getName() );
        }
   
    }
    
	// If the Idle timer expires reconnect to NJT.
	private void doProcessTimeout() {
	    	
	   	PropertyChangeEvent evt; 

	   	getLogger().info("NJT Inbound Idle timer timed out after " +  getNjt2config().getNJTInitTimeout() +" minutes; Resending InitConnection.");
	   	/* After inactivity timeout trigger a property change so that a new init message will be sent to NJT */
	   	// If both timers are being used just send the init. 
	   	if ( useNJTInitTimer ) {
	   		evt = new PropertyChangeEvent(this, CCTIPConnectionMonitor.CONNECTED_PROPERTY, true, true);
	   	} else {
	   	// If only the connection timer is used drop and reconnect.
	   		evt = new PropertyChangeEvent(this, CCTIPConnectionMonitor.CONNECTED_PROPERTY, true, false);
	   	}
	   	myPropertyChangeListener.propertyChange(evt);
	   	setMessageReceived(false);
	}
 
}
