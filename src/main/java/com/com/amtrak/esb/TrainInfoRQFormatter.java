package com.amtrak.esb;

/**
 *
 * 07/27/2017 BB SPR-U588 Remove debugging print to stdout
 **/

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

import com.amtrak.TrainInfov2.POSType;

import com.amtrak.TrainInfov2.TrainConsistType;
import com.amtrak.TrainInfov2.TrainInfoRQ;
import com.amtrak.TrainInfov2.CompanyNameType;
import com.amtrak.TrainInfov2.SourceType;
import com.amtrak.TrainInfov2.UniqueIDType;
import com.amtrak.util.*;
import com.amtrak.config.ArrowConnection;
import com.amtrak.messageevent.*;
import com.amtrak.messages.*;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;
import java.math.BigDecimal;


/**
 /**
 * Transforms a CetcConsistRequest message from CETC into
 * an TrainInfoRQ to send to Arrow - used to obtain train consist info (engines/cars)
 *
 * @author:
 *  Ron Ploeg
 */
public class TrainInfoRQFormatter extends com.amtrak.messagebean.AbstractMessagePipe {
	private com.amtrak.config.ArrowConfiguration config;
	private static ArrowConnection arrowConnection;
//	private static ArrowSOAPPOSFormatter posFormatter = new ArrowSOAPPOSFormatter();
	private static POSType pos;
	
	// private static int transactionId = 1;
	/**
	 * ArrowRequestFormatter constructor.
	 */
	public TrainInfoRQFormatter() {
		super();
	}
	/**
	 * Getter method for the ArrowConfiguration property.  
	 *
	 * The ArrowConfiguration property must be specified prior to messages
	 * being processed, otherwise, the message will be ignored.
	 *
	 * @return com.amtrak.config.ArrowConfiguration - the configuration.
	 * @see com.amtrak.config.ArrowConfiguration
	 */
	public com.amtrak.config.ArrowConfiguration getConfig() {
		return config;
	}
	/**
	 * Processes a message event.
	 *
	 * This function is called by MessageSource classes whenever a message is generated.
	 *
	 * This implementation transforms a CetcConsistRequest message into the format
	 * expected by the Arrow system to request engines and cars, a TrainInfoRQ request.
	 * If the message event is not a CetcConsistRequest message, the message is not
	 * processed and not propagated.
	 *
	 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
	 */
	public com.amtrak.messageevent.MessageEvent processMessage(
		com.amtrak.messageevent.MessageEvent message) {

		// load the data

		CetcConsistRequest cetcRequest = null;
		try {
			cetcRequest = (CetcConsistRequest) message.getContents();
		} catch (Exception e) {
			getLogger().error("Unexpected request type", e);
			return null;
		}

		// create the objects.
		TrainInfoRQ request = new TrainInfoRQ();
		TrainInfoRQ.TrainInfo trainInfo = new TrainInfoRQ.TrainInfo();
		TrainInfoRQ.TrainInfo.Train train = new TrainInfoRQ.TrainInfo.Train();
		TrainInfoRQ.TrainInfo.Categories cat = new TrainInfoRQ.TrainInfo.Categories();
		TrainInfoRQ.TrainInfo.Categories.ConsistInfo consist = new TrainInfoRQ.TrainInfo.Categories.ConsistInfo();

		request.setPOS(getPos());
		
		consist.setConsist(TrainConsistType.ALL);
		if (cetcRequest.getConsistDate() != null) {
			DatatypeFactory df;
			try {
				df = DatatypeFactory.newInstance();
				Calendar cal = cetcRequest.getConsistDate();
				Date date = cal.getTime();
				SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
				String ds = format.format(date);
				XMLGregorianCalendar gc = df.newXMLGregorianCalendar(ds);
				consist.setScheduledDate(gc);
			} catch (DatatypeConfigurationException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		cat.setConsistInfo(consist);
		trainInfo.setCategories(cat);
		
		// Add the version
		BigDecimal version = new BigDecimal("1.0");
		request.setVersion(version);

		String trainId = cetcRequest.getTrainId().trim();
		trainId = trainId.substring(0, Math.min(4, trainId.length()));
		if ((trainId.length() > 1)
			&& !Character.isDigit(trainId.charAt(trainId.length() - 1))) {
			// last char not a digit, assume this is an extra and strip
			trainId = trainId.substring(0, trainId.length() - 2);
		}
		train.setTrainNumber(trainId);
		/* NOT SURE HOW TO SET TRAIN in TRAININFO TO INCLUDE THE TRAIN TO THE REQUEST, maybe this will work*/
//		List<Train> trainList = request.getTrainInfo().getTrain();
		request.setTrainInfo(trainInfo);
		request.getTrainInfo().getTrain().add(train);

		JAXBXMLSource jaxb = new JAXBXMLSource(request);
		if (!jaxb.validateAndLog(request)) {
			return null;
		}

		// create an event and fire it. 
		MessageEvent e = (MessageEvent) message.clone();
		e.setXmlSource(jaxb);
		fireMessageEvent(e);

		return message;

	}
	/**
	 * Setter method for the ArrowConfiguration property.  
	 *
	 * The ArrowConfiguration property must be specified prior to messages
	 * being processed, otherwise, the message will be ignored.
	 *
	 * @see com.amtrak.config.ArrowConfiguration
	 * @param newConfig com.amtrak.config.ArrowConfiguration - the configuration
	 *   information class.
	 */
	public void setConfig(com.amtrak.config.ArrowConfiguration newConfig) {
		config = newConfig;
	}
	/**
	 * Gets the arrow connection property.
	 * @return - the arrow Connection property
	 */
	public ArrowConnection getArrowConnection() {
		return arrowConnection;
	}

	/**
	 * Sets the arrow connection property.
	 * @param connection
	 */
	public void setArrowConnection(ArrowConnection connection) {
		arrowConnection = connection;
	}

	public static POSType getPos() {
		if (pos == null) {
			pos = new POSType();
			SourceType source = new SourceType();
			UniqueIDType u = new UniqueIDType();
			CompanyNameType co = new CompanyNameType();
			co.setCompanyShortName(arrowConnection.getPartnerName());
			u.setID(arrowConnection.getPartnerId());
			u.setType("WMI");
			u.setCompanyName(co);
			source.setRequestorID(u);
			pos.getSource().add(source);
		}
		return pos;
	}

}
