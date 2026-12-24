package com.amtrak.esb;
/***
 * 
 * 07/27/2017 BB/Ron P SPR-U589 Enhance error messages.
 *
 * True Info: %W% %G% (%H%) %U%
 ***/


import java.util.Iterator;
import java.util.List;

//import org.opentravel.ota._2003._05.ErrorType;
//import org.opentravel.ota._2003._05.SuccessType;

import com.amtrak.cctip.Audit;
import com.amtrak.cctip.SendErrorMessage;
import com.amtrak.messageevent.*;
import com.amtrak.util.OSUpdateAuditor;
import com.amtrak.UpdateTrainStatus.ErrorType;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Arrival;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Departure;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRS;
/**
 * Formats a reply from the arrow subsystem into
 *
 * a standard format.
 *
 * Note:  Only Arrow responses are processed and propagated.  All others are
 * ignored.
 *
 * @author: John Hoffmann
 */
public class OSResponseConverter extends com.amtrak.messagebean.AbstractResponseConverter {
	private com.amtrak.config.ArrowConfiguration fieldConfiguration; 
	private com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ updateTrainStatusRQ;
	private com.amtrak.UpdateTrainStatus.UpdateTrainStatusRS updateTrainStatusRS;
	private OSUpdateAuditor updateAuditor = null;
	/**
 * ArrowOSReplyFormatter constructor.
 */
public OSResponseConverter() {
	super();
	this.updateAuditor = new OSUpdateAuditor("/usr/home/psccqa/router/OSUpdate.csv");
}

/**
 * Logs an error message & also sends it to CCTIP if Arrow responded
 * with a problem.
 *
 * @param response - the ErrorMessageRS response.
 */
private void convertErrors(UpdateTrainStatusRS response) {
	if (response == null) {
		return;
	}

	if (response.getErrors() == null) {
		return;
	}
	
	List<ErrorType> errorList = response.getErrors().getError();
	Iterator<ErrorType> errorIter = errorList.listIterator();

	StringBuffer b = new StringBuffer();
	
	if (updateTrainStatusRQ != null) {
	   b.append("Train: ");
	   b.append(updateTrainStatusRQ.getTrainStatusInfo().getTrainNumber());
	   b.append(" Location: ");
	   b.append(updateTrainStatusRQ.getTrainStatusInfo().getStation().getLocationCode());
	   b.append(" ");
	   b.append(formatTime(updateTrainStatusRQ.getTrainStatusInfo()));
	   b.append(" ");
	} else {
		getLogger().warn("Corresponding RQ for UpdateTrainStatusRS %s was null", response.getEchoToken());
	}

	if (response.getEchoToken() != null) {
		b.append("Echo token = ");
		b.append(response.getEchoToken());
		b.append(": ");
	}
	int i = 0;
	ErrorType error;
	while (errorIter.hasNext()) {
		if (i > 0) b.append(" | ");
		i++; 
		error = errorIter.next();
		b.append(error.getValue());
	}

	getLogger().error("Arrow error on Update Train Status request" + "\n" +  b.toString());
	
	SendErrorMessage.error("Arrow router Update Train Status Request error received", b.toString());

}
/**
 * Gets the configuration property (com.amtrak.config.ArrowConfiguration) value.
 *
 * THe configuration property must be set prior to messages are processed.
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
protected boolean isValidRequestType(com.amtrak.messageevent.RequestMessageEvent request) {

	updateTrainStatusRQ = null;
	
	if (request != null) {
		try {
			Object el = request.getContents();
			if (el instanceof UpdateTrainStatusRQ) {
				updateTrainStatusRQ = (UpdateTrainStatusRQ) el;
				return true;
			}
		}
		catch (Exception e) {
			getLogger().error(e);
		}
	}
	
	return false;
}
/**
 * Check that the response data is an expected type.
 * Creation date: (12/4/2002 11:49:36 AM)
 * @return boolean
 * @param response com.amtrak.util.XMLSource
 */
protected boolean isValidResponseType(com.amtrak.util.XMLSource response) {
    // initialize instance variables used later
    updateTrainStatusRS = null;
    
    if (response != null) {
        Object xmlBean = response.getXmlBean();
        if (xmlBean instanceof UpdateTrainStatusRS) {
	        updateTrainStatusRS = (UpdateTrainStatusRS) xmlBean;
	        return true;
        }
    }

    // not an expected response type - process it anyway (generating an error message)
    return true;
}
/**
 * Perform type specific processing of the response data.
 * Creation date: (12/4/2002 11:49:36 AM)
 * @param response com.amtrak.messageevent.ReplyMessageEvent
 */
protected MessageEvent processResponse(com.amtrak.messageevent.ReplyMessageEvent response) {
	//  Audit Request/Response
	this.updateAuditor.logOSUpdateResponse(updateTrainStatusRQ, updateTrainStatusRS);

	// test instance variables set in earlier validity test
	if (updateTrainStatusRS != null) {
		
		if (updateTrainStatusRS.getSuccess() == null) {
			convertErrors(updateTrainStatusRS);
		}  else {
			// audit that it was updated
			auditResponse(false, "");
		}
		return null;
	} else {
		convertUnknownResponse(response);
		auditResponse(true, "Unknown or no response received from Arrow");
		return null;
	}

}

/**
 * Called when we get a resposne that either has no data or unknown data.
 * Generates an ErrorMessage for the reply.
 * @param response - the reply
 */
private void convertUnknownResponse(ReplyMessageEvent response) {
	
	
	String message = "Unknown data passed in response from Arrow";
	if ((response.getErrorMessage() != null) && (response.getErrorMessage().length()>0)) {
		message = response.getErrorMessage();
	}
	
	getLogger().error(message);
	if (response.getXmlSource()!=null) {
		getLogger().info("Response from Arrow: \n" + response.getXmlSource().toString());
	}
	StringBuffer b = new StringBuffer();
	
	if (updateTrainStatusRQ != null) {
	   b.append(updateTrainStatusRQ.getTrainStatusInfo().getTrainNumber());
	   b.append(' ');
	}
	SendErrorMessage.error("Arrow Update Train Status Request for Train " + b.toString(), message);
}
/**
 * Generates and fires an AuditMessage based upon the operatalStatusRS.
 * *
 * @param operationalStatusRS - the operational status request.
 */
private void auditResponse(boolean failed, String failText) {

	StringBuffer b = new StringBuffer();
	
	if (updateTrainStatusRQ != null) {
	   b.append(updateTrainStatusRQ.getTrainStatusInfo().getTrainNumber());
	   b.append(' ');
	   b.append(updateTrainStatusRQ.getTrainStatusInfo().getStation().getLocationCode());
	   b.append(' ');
	   b.append(formatTime(updateTrainStatusRQ.getTrainStatusInfo()));
	   if (failed) 
              {
	      b.append(" Arrow update failed");
              Audit.audit(Audit.AUD_GATE_RTR_ARROW_UPD_FAILURE, Audit.AUD_GATE_RTR_ARROW_UPD_FAILURE, b.toString());
	      } 
           else 
              {
	      b.append(" Arrow update succeeded");
              Audit.audit(Audit.AUD_GATE_RTR_ARROW_UPD_SUCCESS, Audit.AUD_GATE_RTR_ARROW_UPD_SUCCESS, b.toString());
	      }
	   } 
       else 
           {
	   b.append(" Arrow update failed: unknown train / location / time");
	   getLogger().error("No request present while auditing outcome");
	}
	
	if (failed && failText.length()>0) {
	   b.setLength(0);
	   if (updateTrainStatusRQ != null) {
	      b.append("Arrow error for train: ");
	      b.append(updateTrainStatusRQ.getTrainStatusInfo().getTrainNumber());	   
		  b.append(", location: ");
	      b.append(updateTrainStatusRQ.getTrainStatusInfo().getStation().getLocationCode());
		  b.append(" ");
		  b.append(formatTime(updateTrainStatusRQ.getTrainStatusInfo()));
	      b.append(": ");
	      
	    } else  {
	      b.append("Arrow error: ");
	    }
	    b.append(failText);
        Audit.audit(Audit.AUD_GATE_ARROW_MESSAGE, Audit.AUD_GATE_ARROW_MESSAGE, b.toString());
	 }

	
}
/**
 * converts an Arrow status to a text string.
 * @param status - Arrow status.
 * @return text suitable for printing.
 */
private String formatTime(TrainStatusInfo status) {

	if (status==null) {
		return null;
	}
	StringBuffer b = new StringBuffer(40);
	String separater = "";
	Arrival arrival = status.getStatus().getArrival();
	if (arrival != null) {
		b.append("Arr: ");
		b.append(arrival.getValue().getHour());
		b.append(":");
		if (arrival.getValue().getMinute()<10) {
			b.append("0");
		}
		b.append(arrival.getValue().getMinute());
		separater="; ";
	}
	
	Departure departure = status.getStatus().getDeparture();
	if (departure != null) {
		b.append(separater);
		b.append(" Dep: ");
		b.append(departure.getValue().getHour());
		b.append(":");
		if (departure.getValue().getMinute()<10) {
			b.append("0");
		}
		b.append(departure.getValue().getMinute());
	}
	
	if ((arrival==null) && (departure==null)) {
		return "No times";
	} else {
		return b.toString();
	}
	
}
/**
 * Sets the configuration property (com.amtrak.config.ArrowConfiguration) value.
 * @param configuration The new value for the property.
 * @see #getConfiguration
 */
public void setConfiguration(com.amtrak.config.ArrowConfiguration configuration) {
	fieldConfiguration = configuration;
}
/**
 * Check to see if there is supposed to be a target
 * (data sink) for the response data.  Return true 
 * if the target exists or if there is no target.
 * Creation date: (12/4/2002 11:49:36 AM)
 * @return boolean
 */
protected boolean targetExists() {
	// no target
	return true;
}
}
