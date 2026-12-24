package com.amtrak.esb;

/**
 * 
 * 07/27/2017 BB SPR-U588 Remove debugging print to stdout
 **/


import javax.xml.datatype.XMLGregorianCalendar;

import com.amtrak.config.ArrowConnection;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.messages.*;

import com.amtrak.TrainManifest.CompanyNameType;
import com.amtrak.TrainManifest.SourceType;
import com.amtrak.TrainManifest.UniqueIDType;
import com.amtrak.TrainManifest.*;
import com.amtrak.TrainManifest.POSType;
import com.amtrak.TrainManifest.ObjectFactory;
import com.amtrak.TrainManifest.TrainManifestRQ.CrewManifest;
import com.amtrak.esb.DateTimeFormatter.TimeConvertType;
import com.amtrak.util.JAXBXMLSource;

import java.math.BigDecimal;
import java.util.*;

/**
 * Transforms a CetcConsistRequest message from CETC into
 * an TrainManifestRQ to send to Arrow - used to obtain crew information
 *
 * @author:
 *  Ron Ploeg
 */
public class TrainManifestRQFormatter extends com.amtrak.messagebean.AbstractMessagePipe {
	private com.amtrak.config.ArrowConfiguration config;
	private ArrowConnection arrowConnection;
	private static DateTimeFormatter dtFormatter = new DateTimeFormatter();

	private static class POSFormatter {
		
		private static ArrowConnection connectParams;
		private static POSType pos;

		public POSFormatter() {
			super();
		}

		public POSFormatter(ArrowConnection connectParams) {
			super();
			this.setConnectParams(connectParams);
		}

		public static ArrowConnection getConnectParams() {
			return connectParams;
		}

		public void setConnectParams(ArrowConnection connectParams) {
			POSFormatter.connectParams = connectParams;
		}

		private POSType getPos() {
			if (pos == null) {
				pos = new POSType();
				SourceType source = new SourceType();
				UniqueIDType u = new UniqueIDType();
				CompanyNameType co = new CompanyNameType();
				co.setCompanyShortName(getConnectParams().getPartnerName());
				u.setID(getConnectParams().getPartnerId());
				u.setType("PID");
				u.setCompanyName(co);
				source.setRequestorID(u);
				pos.getSource().add(source);
			}
			return pos;
		}
	}
/**
	 * ArrowRequestFormatter constructor.
	 */
	public TrainManifestRQFormatter() {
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
	 * expected by the Arrow server to request engines and cars, a TrainConsistRQ request.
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
		ObjectFactory f = new com.amtrak.TrainManifest.ObjectFactory();
		TrainManifestRQ request = f.createTrainManifestRQ();
		CrewManifest crewManifest = new CrewManifest();
		POSFormatter posf = new POSFormatter(getArrowConnection());
		request.setPOS(posf.getPos());

		crewManifest.setCrewType(TrainCrewType.TNE);  /* request only Train data */
		// Add the version
		BigDecimal version = new BigDecimal("0.0");
		request.setVersion(version);
		Calendar cal = cetcRequest.getConsistDate();
		XMLGregorianCalendar xgcDate = dtFormatter.convertDate(cal, TimeConvertType.DATE);
		crewManifest.setScheduleDate(xgcDate);
		String trainId = cetcRequest.getTrainId().trim();
		trainId = trainId.substring(0, Math.min(4, trainId.length()));
		if ((trainId.length() > 1)
			&& !Character.isDigit(trainId.charAt(trainId.length() - 1))) {
			// last char not a digit, assume this is an extra and strip
			trainId = trainId.substring(0, trainId.length() - 2);
		}
		crewManifest.setTrainNumber(trainId);
		request.setCrewManifest(crewManifest);

		JAXBXMLSource jaxb = new JAXBXMLSource(request);
		if (!jaxb.validateAndLog()) {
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

}
