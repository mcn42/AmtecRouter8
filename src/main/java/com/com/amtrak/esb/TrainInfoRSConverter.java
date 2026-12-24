package com.amtrak.esb;
/*
 * 11/03/2017 RP/BB SPR-U618 Add check for empty error response. Caused Uncaught exception.
 */
import java.util.*;

import com.amtrak.config.OriginDestination;
import com.amtrak.messageevent.*;
import com.amtrak.util.*;

import com.amtrak.TrainInfov2.*;
import com.amtrak.TrainInfov2.TrainInfoRS.TrainDetails.TrainDetail;
import com.amtrak.TrainInfov2.TrainInfoRS.TrainDetails.TrainDetail.Consist;
import com.amtrak.TrainInfov2.TrainInfoRS.TrainDetails.TrainDetail.Consist.TrainUnits;
import com.amtrak.TrainInfov2.TrainInfoRS.TrainDetails.TrainDetail.Consist.TrainUnits.TrainUnit;


/**
 * Extracts train consist information (engines and cars) from Arrow TrainInfoRS message
 * and adds it to the combined response to be sent to the workstation.  
 * (Crew information is obtained in a separate transaction, added to the combined response
 * in a separate converter method)
 * @author: Ron Ploeg
 */
public class TrainInfoRSConverter extends com.amtrak.messagebean.AbstractResponseConverter {
	private com.amtrak.config.ArrowConfiguration fieldConfiguration = null;
	private com.amtrak.messages.ATSConsistResponse fieldCombinedResponse = null;
	private com.amtrak.config.OriginDestination locations[] = new OriginDestination[0];
	private final static transient int TYPE_ENGINE = 1;
	private final static transient int TYPE_CAR = 2;
	private final static transient int TYPE_CAB_CAR = 3;
	private final static transient int TYPE_UNKNOWN = -1;
	public final static transient String UNKNOWN_UNIT_NUMBER = "UNKNWN";
	/**
 * ArrowResponseConvert constructor.
 */
public TrainInfoRSConverter() {
	super();

//	try {
		com.amtrak.messages.ObjectFactory mof = new com.amtrak.messages.ObjectFactory();
		fieldCombinedResponse = mof.createATSConsistResponse();
		com.amtrak.config.ObjectFactory cof = new com.amtrak.config.ObjectFactory();
		fieldConfiguration = cof.createArrowConfiguration();
//	} catch (JAXBException jbe) {
//		getLogger().fatal("Unable to create JAXB class", jbe);
//		System.exit(1);
//	}
}
/**
 * Checks to see if the response is an error response.  If it is,
 * converts it into the combined response.  Otherwise, does nothing and
 * returns false.
 * @return boolean - true, message was processed.  False, message
 *   was not an error response.
 *
 * @param source com.amtrak.util.XMLSource - the response.
 * @param request com.amtrak.messages.CetcConsistRequest - the request.
 */

  
  private boolean convertErrorMessageRS(TrainInfoRS response) {
 
	if ( ! response.getErrors().getError().isEmpty() ) {
	    getLogger().warn("TrainInfoRS error on request for consist" + "\n" +
		      "  Type = " + response.getErrors().getError().get(0).getType() + "\n" +
		      "  Error code = " + response.getErrors().getError().get(0).getCode() + "\n" +
		      "  Error Text = " + response.getErrors().getError().get(0).getValue() + "\n" +
		      "  Original Message follows:\n" + new String(getRequest().getXmlSource().getXML()) 
		      );
	} else {
		getLogger().warn("TrainInfoRS error on request for consist, no error details returned\n" +
			"  Original Message follows:\n" + new String(getRequest().getXmlSource().getXML()));
	}
	
	
	//getCombinedResponse().setArrowStatus(false);
	getCombinedResponse().setArrowStatus(false);
	getCombinedResponse().setArrowErrorMessage(response.getErrors().getError().get(0).getValue());
	getCombinedResponse().getCar().clear();
	getCombinedResponse().getEngine().clear();

	return true;
 }
/**
 * Converts a train consist response from Arrow (TrainInfoRS message), merging
 * the fields in the ATSConsistResponse message.
 *
 * @return boolean - true, message was processed
 * @param source com.amtrak.util.XMLSource - the XML Source
 */
private boolean convertTrainConsistRS(TrainInfoRS response) {
 
	getCombinedResponse().setArrowStatus(true);
	getCombinedResponse().setArrowErrorMessage("");

	getCombinedResponse().getCabCar().clear();
	getCombinedResponse().getCar().clear();
	getCombinedResponse().getEngine().clear();
	
	if (getLogger().isDebugEnabled()) {
		getLogger().debug("Converting response for " + getCombinedResponse().getTrainId());
	}
	// load the engines and cars
	/* List consistList = response.getTrainDetails().getTrainDetail().getConsist(); */
	TrainInfoRS.TrainDetails details = response.getTrainDetails();
	List<TrainDetail> detailList = details.getTrainDetail();
	Iterator<TrainDetail> detailIter = detailList.listIterator(); 
	while (detailIter.hasNext()) {
		TrainDetail detail = detailIter.next();
		Consist consist = detail.getConsist();
		TrainUnits units = consist.getTrainUnits();
		List<TrainUnit> unitList = units.getTrainUnit();
		/* sort the unit list ? */
		Iterator<TrainUnit> unitIter = unitList.listIterator();
		int i = 0;
		while (unitIter.hasNext()) {
			i++;
			TrainUnit unit = unitIter.next();
			if (isOnTerritory (unit)){
				String unitNumber = null;
				if (unit.getUnitNumber() != null) {
					unitNumber = unit.getUnitNumber().toString();
				} else {
					unitNumber = UNKNOWN_UNIT_NUMBER;
				}
				switch (findCarType(unit)) {
					case TYPE_CAR:
						getCombinedResponse().getCar().add(unitNumber);
						break;
					case TYPE_ENGINE:
						getCombinedResponse().getEngine().add(unitNumber);
						if (unitNumber==UNKNOWN_UNIT_NUMBER) {
							getLogger().info(getCombinedResponse().getTrainId() + 
	                                         ": no engine number provided for engine #" + i);
						}
						break;
					case TYPE_CAB_CAR:
						getCombinedResponse().getCabCar().add(unitNumber);
					default:
						break;
		
				}
			}
		}
	}
	
	return true;
}
/**
 * Finds the car type (Engine, Car, Other) based upon
 * the equipment code.
 * @return int
 * @param c com.amtrak.TrainInfov2.TrainInfoRS.TrainDetails.TrainDetail.Consist.TrainUnits.TrainUnit
 */
private int findCarType(TrainUnit unit) {
	
	String equipmentType = null;
	if (unit.getActualEquipment() != null) {
		equipmentType = unit.getActualEquipment().getType();
	}
	if (equipmentType == null) {
		getLogger().debug("Actual Equipment type not provided, trying Requested Equipment type");
		if (unit.getRequestedEquipment() != null) {
			equipmentType = unit.getRequestedEquipment().getType();
		}
	}
	if (equipmentType == null) {
		getLogger().debug("Requested equipment type not provided, skipping");
		return TYPE_UNKNOWN;
	}

	String[] engines = getConfiguration().getEngineType();
	if (engines != null) {
		for (int i=0; i<engines.length; i++) {
			if (engines[i].equalsIgnoreCase(equipmentType)) {
				getLogger().debug("  ... equipment type " + equipmentType + 
                                  " matches engine entry #" + i);
				return TYPE_ENGINE;
			}
		}
	}

	String[] cabCars = getConfiguration().getCabCarType();
	if (cabCars!=null) {
		for (int i=0; i<cabCars.length; i++) {
			if (cabCars[i].equalsIgnoreCase(equipmentType)) {
				getLogger().debug("  ... equipment type " + equipmentType + 
								  " matches cabcar entry #" + i);
				return TYPE_CAB_CAR;
			}
		}
	}
		

	// if it isn't an engine, and isn't a cabcar, its a car
	getLogger().debug("  ... equipment type " + equipmentType + 
					  " does not match engines or cab cars, returning TYPE_CAR");

	return TYPE_CAR;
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
 *
 * The configuration is required to properly convert the messages from the Arrow
 * server to the combined format.
 *
 * @return The configuration property value.
 * @see #setConfiguration
 */
public com.amtrak.config.ArrowConfiguration getConfiguration() {
	return fieldConfiguration;
}
/**
 * Check that the request event is an expected type.
 * Creation date: (12/4/2002 11:58:54 AM)
 * @return boolean
 * @param response com.amtrak.messageevent.RequestMessageEvent
 */
protected TrainInfoRQ getTrainInfoRQ(com.amtrak.messageevent.RequestMessageEvent request) {

	if (request != null) {
		try {
			Object el = request.getContents();
			if (el instanceof TrainInfoRQ) {
				return ((TrainInfoRQ) el);
			}
		}
		catch (Exception e) {
			getLogger().error(e);
		}
	}
	
	return null;
}
/**
 * Checks to see if the car is on-territory and should be included
 * the consist.
 * @return boolean - true, it's on territory
 * @param c com.amtrak.TrainInfov2.TrainInfoRS.TrainDetails.TrainDetail.Consist.TrainUnits.TrainUnit
 */
private boolean isOnTerritory(TrainUnit unit) {

    String originCode = "???";
    String destinationCode = "???";

    if (unit.getOriginLocation() != null) {
	    originCode = unit.getOriginLocation().getLocationCode();
    }

    if (unit.getDestinationLocation() != null) {
	    destinationCode = unit.getDestinationLocation().getLocationCode();
    }
     
    for (int i = 0; i < locations.length; i++) {
    	// try one way
        if (originCode.equalsIgnoreCase(locations[i].getOrigin())
            && destinationCode.equalsIgnoreCase(locations[i].getDestination())) {
            getLogger().debug("  ... found origin / destination combo - entry #" +i);
            return true;
        }
        // and now the other
		if (destinationCode.equalsIgnoreCase(locations[i].getOrigin())
		   && originCode.equalsIgnoreCase(locations[i].getDestination())) {
		   getLogger().debug("  ... found destination / origin combo - entry #" +i);
		   return true;
	   }
    }

	getLogger().debug("   ... origin (" + 
                      originCode + 
                      ") destination (" + 
                      destinationCode + ") not found");
                   
    return false;
}
/**
 * Check that the request event is an expected type.
 * Creation date: (12/4/2002 11:58:54 AM)
 * @return boolean
 * @param response com.amtrak.messageevent.RequestMessageEvent
 */
protected boolean isValidRequestType(com.amtrak.messageevent.RequestMessageEvent request) {

	if (getTrainInfoRQ(request) != null) {
		return true;
	}
	else {
		return false;
	}

}
/**
 * Check that the response data is an expected type.
 * Creation date: (12/4/2002 11:47:39 AM)
 * @return boolean
 * @param response com.amtrak.util.XMLSource
 */

protected boolean isValidResponseType(com.amtrak.util.XMLSource response) {

	if (response != null) {
		Object xmlBean = response.getXmlBean();

		if (xmlBean instanceof TrainInfoRS) {
			return true;
		}

		/*
		if (xmlBean instanceof ErrorMessageRS) {
			return true;
		}
		*/
	} 

	// not an expected response type - process it any
	return true;
}
/**
 * Perform type specific processinbg of the response data.
 * Creation date: (12/4/2002 11:47:39 AM)
 * @param response com.amtrak.messageevent.ReplyMessageEvent
 */
protected MessageEvent processResponse(com.amtrak.messageevent.ReplyMessageEvent response) {

	XMLSource source = response.getXmlSource();
	if (source != null) {
		Object xmlBean = source.getXmlBean();
		getLogger().debug(this.getClass().getName() + " response received " + xmlBean.getClass().getName());
		if (xmlBean instanceof TrainInfoRS) {
			TrainInfoRS resp = (TrainInfoRS) xmlBean;
			ErrorsType error = resp.getErrors();
			if (error == null) {
				getLogger().debug(this.getClass().getName() + " converting TrainConsistRS");
				convertTrainConsistRS((TrainInfoRS) xmlBean);
			}
			else {
				getLogger().debug(this.getClass().getName() + " converting Error from TrainConsistRS");
				convertErrorMessageRS((TrainInfoRS) xmlBean);
			}
			return response;
		}

		/*
		if (xmlBean instanceof ErrorMessageRS) {
			convertErrorMessageRS((ErrorMessageRS) xmlBean);
			return response;
		}
		*/
	} else if (source==null) {
		getCombinedResponse().setArrowStatus(false);
		getCombinedResponse().setArrowErrorMessage(response.getErrorMessage());
		getCombinedResponse().getCabCar().clear();
		getCombinedResponse().getEngine().clear();
		getCombinedResponse().getCar().clear();
		return response;
		
	}

	// Unknown response
	String s = "";
	if (source != null && source.getXML() != null) {
		s = new String(source.getXML());
	}
	getLogger().error(getClass().getName() +
		      ":  Unknown data message received from Arrow (text follows) " + s);
	getCombinedResponse().setArrowStatus(false);
	getCombinedResponse().setArrowErrorMessage("Invalid data received from Arrow");
	getCombinedResponse().getCar().clear();
	getCombinedResponse().getEngine().clear();
	return response;
}
	 
/**
 * Sets the combinedResponse property (com.amtrak.messages.ATSConsistResponse) value.
 *
 * The combinedResponse property is where this bean "puts" the data.  It should
 * be set prior to the processMessage() method being invoked, otherwise, the
 * message is ignored.
 *
 * @param combinedResponse The new value for the property.
 * @see #getCombinedResponse
 */
public void setCombinedResponse(com.amtrak.messages.ATSConsistResponse combinedResponse) {
	fieldCombinedResponse = combinedResponse;
}
/**
 * Sets the configuration property (com.amtrak.config.ArrowConfiguration) value.
 *
 * The configuration is required to properly convert the messages from the Arrow
 * server to the combined format.
 *
 * @param configuration The new value for the property.
 * @see #getConfiguration
 */
public void setConfiguration(com.amtrak.config.ArrowConfiguration configuration, String territory) {
	fieldConfiguration = configuration;
	for (int i=0; i<configuration.getTerritoryLength();i++) {
	    if (configuration.getTerritory(i).getName().equalsIgnoreCase(territory)) {
	        locations = configuration.getTerritory(i).getOriginDestination();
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
	}
	else {
		return false;
	}
}
}
