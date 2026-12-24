package com.amtrak.esb;
/*
 * 11/03/2017 RP/BB SPR-U618 Add check for empty error response. Caused Uncaught exception.
 */
import java.util.Iterator;
import java.util.List;


//import org.opentravel.ota._2003._05.ErrorType;

import com.amtrak.TrainManifest.TrainManifestRS;
import com.amtrak.TrainManifest.TrainManifestRS.CrewManifest.CrewMember;
import com.amtrak.TrainManifest.ErrorType;
import com.amtrak.TrainManifest.TrainManifestRQ;
import com.amtrak.util.*;
import com.amtrak.config.ArrowConfiguration;
import com.amtrak.config.OriginDestination;
import com.amtrak.messageevent.*;
import com.amtrak.messages.*;
/**
 * Extracts train crew information from Arrow TrainManifestRS message
 * and adds it to the combined response to be sent to the workstation.  
 * (Consist information is obtained in a separate transaction, added to the combined response
 * in a separate converter method)
 */
public class TrainManifestRSConverter extends com.amtrak.messagebean.AbstractResponseConverter {
	private com.amtrak.messages.ATSConsistResponse fieldCombinedResponse = null;
	private com.amtrak.config.ArrowConfiguration fieldConfiguration = null;
	public static final String NOT_SATISFIED_MESSAGE =
		"No data available from LMS - link is down or request timed out";
//	private com.amtrak.messages.LMSCrewResponse LMSCrewResponse = null;
//	private com.amtrak.messages.CetcConsistRequest cetcConsistRequest = null;
	private com.amtrak.config.OriginDestination[] locations = new OriginDestination[0];
	
	/**
	 * ConvertLMSResponse constructor comment
	 */
	public TrainManifestRSConverter() {
		super();
	}
	/**
	 * Copy the data from the LMS response to appropriate fields in the
	 * combined response fields.
	 *
	 * @param combined com.amtrak.messages.ATSConsistResponse
	 */
	private void convertTrainManifestRS(TrainManifestRS response) {

		getCombinedResponse().setLMSStatus(true);
		getCombinedResponse().setLMSErrorMessage("");
		String msg = new String("");
		if (response.getErrors() != null) {
			List <ErrorType> errorList = response.getErrors().getError();
			Iterator<ErrorType> errorIter = errorList.listIterator();
			int i = 0;
			ErrorType error;
			while (errorIter.hasNext()) {
				if (i > 0) msg.concat(" | ");
				i++; 
				error = errorIter.next();
				msg.concat(error.getValue());
			}
			getCombinedResponse().setLMSErrorMessage(msg);
			if ( ! response.getErrors().getError().isEmpty() ) {
			    getLogger().error( "TrainManifestRS error on request for crew :" + response.getErrors().getError().get(0).getValue()
						+ "\n   Error type: " + response.getErrors().getError().get(0).getType()
						+ "\n   Error code: " + response.getErrors().getError().get(0).getCode()
						+ "\n  Original Message follows:\n" + new String(getRequest().getXmlSource().getXML()));
			} else {
				getLogger().warn("TrainManifestRS error on request for crew, no error details returned\n" +
						"  Original Message follows:\n" + new String(getRequest().getXmlSource().getXML()));
			}
			return;
		}
			
		// status was ok, now get the engineer & crew.
		com.amtrak.messages.ObjectFactory f = new com.amtrak.messages.ObjectFactory();
		
		List<CrewMember> crewList = response.getCrewManifest().getCrewMember();
		/* java.util.List crewList = response.getCrew(); */
		CrewMember crew = findCrew(crewList, "E");
		if (crew != null) {
			Engineer engineer = f.createEngineer();
			Crew c = f.createCrew();
			FullName name = f.createFullName();
			name.setFirstName("");
			name.setMI("");
			c.setCraft("E");
			c.setArrivalLocation(crew.getLocation().getSignOffLocation().getLocationCode());
			c.setDepartureLocation(crew.getLocation().getSignUpLocation().getLocationCode());
			c.setSignupTime(crew.getLocation().getSignUpDateTime().toGregorianCalendar());
			if (crew.getMemberName() != null) {
				name.setLastName(crew.getMemberName().getSurname());
				name.setFirstName(crew.getMemberName().getGivenName().get(0));
				name.setMI(crew.getMemberName().getMiddleName().get(0));
				c.setFullName(name);
			} else {
				name.setLastName("UnKnown");
			}
			c.setFullName(name);
	
			engineer.setCrew(c);
			getCombinedResponse().setEngineer(engineer);
			getLogger().debug ("Engineer: " + c.getFullName());
		}
		crew = findCrew(crewList, "C");
		if (crew != null) {
			Conductor conductor = f.createConductor();
			Crew c = f.createCrew();
			FullName name = f.createFullName();
			name.setFirstName("");
			name.setMI("");
			c.setCraft("C");
			c.setArrivalLocation(crew.getLocation().getSignOffLocation().getLocationCode());
			c.setDepartureLocation(crew.getLocation().getSignUpLocation().getLocationCode());
			c.setSignupTime(crew.getLocation().getSignUpDateTime().toGregorianCalendar());
			if (crew.getMemberName() != null) {
				name.setLastName(crew.getMemberName().getSurname());
				name.setFirstName(crew.getMemberName().getGivenName().get(0));
				name.setMI(crew.getMemberName().getMiddleName().get(0));
				c.setFullName(name);
			} else {
				name.setLastName("UnKnown");
			}
			c.setFullName(name);
			conductor.setCrew(c);
			getCombinedResponse().setConductor(conductor);
			getLogger().debug ("Conductor: " + c.getFullName());
		}

	}
	/**
	 * Finds the appropriate crew member based upon location
	 * @return com.amtrak.messages.Crew
	 * @param l java.util.List
	 * @param craft java.lang.String
	 */
	private CrewMember findCrew(List<CrewMember> l, String craft) {
		if (l == null) {
			return null;
		}

		CrewMember crew;
		Iterator<CrewMember> crewIter = l.listIterator();
		while (crewIter.hasNext()) {
			crew = crewIter.next();
			if (crew.getCraftCode().equalsIgnoreCase(craft)) {
				// see if it is a valid signup location
				for (int j = 0; j < locations.length; j++) {
					if (crew.getLocation() != null && crew.getLocation().getSignOffLocation() != null & crew.getLocation().getSignUpLocation() != null) {
						// look in one direction
						if (locations[j].getOrigin().equalsIgnoreCase(crew.getLocation().getSignUpLocation().getLocationCode()) 
						    && locations[j].getDestination().equalsIgnoreCase(crew.getLocation().getSignOffLocation().getLocationCode())) {
							return crew;
						}
						// and the other
						if (locations[j].getDestination().equalsIgnoreCase(crew.getLocation().getSignUpLocation().getLocationCode()) 
							&& locations[j].getOrigin().equalsIgnoreCase(crew.getLocation().getSignOffLocation().getLocationCode())) {
							return crew;
						}
					}
				}
			}
		}

		return null;
	}
	/**
	 * Gets the combinedResponse property (com.amtrak.messages.ATSConsistResponse) value.
	 * @return The combinedResponse property value.
	 * @see #setCombinedResponse
	 */
	public com.amtrak.messages.ATSConsistResponse getCombinedResponse() {
		return fieldCombinedResponse;
	}
	/**
	 * Gets the configuration property (com.amtrak.config.ArrowConfiguration) value.
	 * @return The configuration property value.
	 * @see #setConfiguration
	 */
	public com.amtrak.config.ArrowConfiguration getConfiguration() {
		return fieldConfiguration;
	}
	/**
	 * Check that the request event is an expected type.
	 * Creation date: (12/4/2002 2:23:11 PM)
	 * @return boolean
	 * @param response com.amtrak.messageevent.RequestMessageEvent
	 */
	protected boolean isValidRequestType(com.amtrak.messageevent.RequestMessageEvent request) {
		//initialize the instance varaibles used later

		if (request != null) {
			try {
				Object el = request.getContents();
				getLogger().debug("Request type associated with response: " + el.getClass().getName());
				if (el instanceof TrainManifestRQ) {
					return true;
				}
			} catch (Exception e) {
				getLogger().error(e);
			}
		}

		return false;
	}
	/**
	 * Check that the response data is an expected type.
	 * Creation date: (12/4/2002 2:23:11 PM)
	 * @return boolean
	 * @param response com.amtrak.util.XMLSource
	 */
	protected boolean isValidResponseType(com.amtrak.util.XMLSource response) {

		if ((response!=null) && (response.getXmlBean() instanceof TrainManifestRS)) {
			return true; 
		}
		return false;
	}
	/**
	 * Perform type specific processinbg of the response data.
	 * Creation date: (12/4/2002 2:23:11 PM)
	 * @param response com.amtrak.messageevent.ReplyMessageEvent
	 */
	protected MessageEvent processResponse(com.amtrak.messageevent.ReplyMessageEvent response) {

		XMLSource source = response.getXmlSource();
		if (source != null) {
			Object xmlBean = source.getXmlBean();

			if (xmlBean instanceof TrainManifestRS) {
				convertTrainManifestRS((TrainManifestRS) xmlBean);
				return response;
			}
		}
		
		// Unknown response
		String s = "";
		if (source != null && source.getXML() != null) {
			s = new String(source.getXML());
		}
		getLogger().error(
			getClass().getName() + ":  Unknown data message received from Arrow (text follows) " + s);
		getCombinedResponse().setLMSStatus(false);
		getCombinedResponse().setLMSErrorMessage(": data received from Arrow");
		return response;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (12/4/2002 2:25:07 PM)
	 * @param newCetcConsistRequest com.amtrak.messages.CetcConsistRequest
	 */
//	void setCetcConsistRequest(com.amtrak.messages.CetcConsistRequest newCetcConsistRequest) {
//		cetcConsistRequest = newCetcConsistRequest;
//	}
	/**
	 * Sets the combinedResponse property (com.amtrak.messages.ATSConsistResponse) value.
	 * @param combinedResponse The new value for the property.
	 * @see #getCombinedResponse
	 */
	public void setCombinedResponse(com.amtrak.messages.ATSConsistResponse combinedResponse) {
		fieldCombinedResponse = combinedResponse;
	}
	/**
	 * Sets the configuration property (com.amtrak.config.ArrowConfiguration) value.
	 * @param arrowConfiguration The new value for the property.
	 * @see #getConfiguration
	 */
	public void setConfiguration(ArrowConfiguration arrowConfiguration,
	        String territory) {
		fieldConfiguration = arrowConfiguration;
		for (int i=0; i<arrowConfiguration.getTerritoryLength(); i++) {
		    if (arrowConfiguration.getTerritory(i).getName().equalsIgnoreCase(territory)){
		        locations = arrowConfiguration.getTerritory(i).getOriginDestination();
		    }
		}
	}
	/**
	 * Check to see if there is supposed to be a target
	 * (data sink) for the response data.  Return true 
	 * if the target exists or if there is no target.
	 * Creation date: (12/4/2002 11:47:39 AM)
	 * @return boolean
	 */
	protected boolean targetExists() {
		if (getCombinedResponse() != null) {
			return true;
		} else {
			return false;
		}
	}
	/**
	 * Finds the appropriate crew member based upon location
	 * @return com.amtrak.messages.Crew
	 * @param l java.util.List
	 * @param craft java.lang.String
	 */
/* 	private Crew findCrewOrig(java.util.List l, String craft, String direction) {
		if (l == null) {
			return null;
		}
	
		Crew crew;
	
		for (int i = 0; i < l.size(); i++) {
			crew = (Crew) l.get(i);
			if (crew.getCraft().equalsIgnoreCase(craft)) {
				// see if it is a valid signup location
				for (int j = 0; j < locations.length; j++) {
					// look in one direction
					if (locations[j].getOrigin().equalsIgnoreCase(crew.getDepartureLocation()) 
					    && locations[j].getDestination().equalsIgnoreCase(crew.getArrivalLocation()) ) {
						return crew;
					}
					// and the other
					if (locations[j].getDestination().equalsIgnoreCase(crew.getDepartureLocation()) 
						&& locations[j].getOrigin().equalsIgnoreCase(crew.getArrivalLocation()) ) {
						return crew;
					}
				}
			}
		}
	
		return null;
	}
	*/
}
