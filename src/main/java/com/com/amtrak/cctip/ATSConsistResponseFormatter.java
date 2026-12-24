/**
 *
 * 04/24/2017 BB  SPR-U565 Minor changes for JAXB 2.0 and Java 1.8
 * 06/21/2017 BB  SPR-U565 Changes to support new Arrow EBS router
 * 06/27/2017 BB  SPR-U565 fix obsolete imports and references 
 * 06/21/2019 BB  UN-1286 Change to support MARC trains in SED
 */
package com.amtrak.cctip;

import com.amtrak.messageevent.*;
import com.amtrak.util.JAXBXMLSource;
import com.amtrak.messages.*;
/**
 * Insert the type's description here.
 * Creation date: (1/9/2003 11:23:43 AM)
 * @author: 
 */
public class ATSConsistResponseFormatter extends com.amtrak.messagebean.AbstractMessagePipe {
/**
 * ATSConsistResponse constructor comment.
 */
public ATSConsistResponseFormatter() {
   super();
}
/**
 * Perform type specific processing of the message data.
 * Creation date: (1/10/2003 3:10:58 PM)
 * @param messageIn javax.xml.bind.MarshallableRootElement
 */
private Object formatMessage(
    ATSConsistResponse in,
    TrainInfoRequest origRequest) {

   Object returnValue = null;
   if (in.isArrowStatus() || in.isLMSStatus()) {
       ObjectFactory factory = new ObjectFactory();
       TrainInfo out = factory.createTrainInfo();

       out.setRRCompany(origRequest.getRRCompany());
       out.setRunDate(origRequest.getRunDate());
		// In SED territory, MARC Crew and consist are received from LMS via the ESB. 
		// To distinguish MARC trains from Amtrak the number 9 is prepended to the train number.
        // Remove the leading 9 before sending the response back to ctcws
		// UN-1286 BB 06/21/2019
       if(origRequest.getRRCompany().equals("MARC")) {
    	   out.setTrainName(in.getTrainId().substring(1));
       }
       else
    	   out.setTrainName(in.getTrainId());
       
       // build crew
       if (in.getEngineer() != null) {
           out.getCrew().add(in.getEngineer().getCrew());
       }
       if (in.getConductor() != null) {
           out.getCrew().add(in.getConductor().getCrew());
       }
   
       // build consist
       if (in.isArrowStatus()) {

          Consist c = factory.createConsist();
          int numEngines=0;
          for (int i = 0; i < in.getEngine().size(); i++) {
             String engine = (String)in.getEngine().get(i);
             if ( (engine.length()>0) && 
                  (!engine.equalsIgnoreCase("UNKNWN")) ) {
                 if (!c.getEngine().contains(engine)) {
                    numEngines++;
                    c.getEngine().add(engine);
                 }
                    
             } else {
                // treat all unknowns as separate engines.
                numEngines++;
             }
         

          }
          c.setNumCars(in.getCar().size() + in.getCabCar().size());
          c.setNumEngines(numEngines);
          out.setConsist(c);
       }
   
       out.setDeleteTrain(false);
           
       returnValue = out;
   
    }

    
    // create and or send error messages
    if (!in.isLMSStatus()) {
       SendErrorMessage.error("Arrow-Crew", in.getLMSErrorMessage());
    } 
    if (!in.isArrowStatus()) {
       SendErrorMessage.error("Arrow-Consist", in.getArrowErrorMessage());
    }
    return returnValue;
}

/**
 * Perform type specific processing of the message data.
 * Creation date: (1/10/2003 3:10:58 PM)
 * @param messageIn javax.xml.bind.MarshallableRootElement
 */
protected Object formatMessage(MessageEvent message) {

   try {
      ReplyMessageEvent reply = (ReplyMessageEvent) message;
      TrainInfoRequest origRequest = (TrainInfoRequest) reply.getRequestMessage().getOriginalRequest().getXmlBean();
      ATSConsistResponse messageContents = (ATSConsistResponse) message.getContents();
      return formatMessage(messageContents, origRequest);
   } 
   catch (Exception e) {
      getLogger().error("Unexpected message type", e);
      return null;
   }
}
/**
 * Check that the message event is an expected type.
 * Creation date: (1/10/2003 3:10:58 PM)
 * @return boolean
 * @param response com.amtrak.messageevent.MessageEvent
 */
protected boolean isValidMessageType(com.amtrak.messageevent.MessageEvent message) {

   // the message type should be a reply
   // the original request should be a TrainInfoRequest
   // the message contents should be an ATSConsistResponse
   ReplyMessageEvent reply;
   try {
      reply = (ReplyMessageEvent) message;
   } 
   catch (Exception e) {
      getLogger().error("Unexpected message type, expecting ReplyMessageEvent, received: " + message.getClass().getName(), e);
      return false;
   }
   try {
      TrainInfoRequest origRequest = (TrainInfoRequest) reply.getRequestMessage().getOriginalRequest().getXmlBean();
   } 
   catch (Exception e) {
      getLogger().error("Unexpected request type, expected TrainInfoRequest", e);
      return false;
   }
   try {
      ATSConsistResponse contents = (ATSConsistResponse) message.getContents();
      return true;
   } 
   catch (Exception e) {
      getLogger().error("Unexpected message contents, expected ATSConsistResponse, received: " + message.getContentName(), e);
      return false;
   }

}
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public com.amtrak.messageevent.MessageEvent processMessage(com.amtrak.messageevent.MessageEvent message) {

   if (!(isValidMessageType(message))) {
      getLogger().error("Programming error: received unexpected message event: " +
               message.getClass().getName());
      return message;
   }

   Object output = formatMessage(message);
   if (output != null) {
      MessageEvent outMessage = (MessageEvent)message.clone();
      JAXBXMLSource xml = new JAXBXMLSource(output);
      if (xml.validateAndLog(output)) {
         outMessage.setXmlSource(xml);
         fireMessageEvent(outMessage);
      } else {
         getLogger().error("Unable to convert ATSConsistResponse to TrainInfo message\n" + 
                          message.toString());
      }
   }

   return message;
   
}
}
