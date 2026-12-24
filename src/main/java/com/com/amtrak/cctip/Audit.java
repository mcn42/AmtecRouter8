/**
 * 
 * 04/24/2017 BB  SPR-U565 Minor changes for JAXB 2.0
 */
package com.amtrak.cctip;

import com.amtrak.util.*;
import com.amtrak.messages.*;
import com.amtrak.messagebean.*;
import com.amtrak.messageevent.*;
/**
 * Singleton class for generating and firing audit messages from anywhere.
 *
 * Note that, because this is a singleton class, it can not be used as a bean.
 *
 * Usage:
 *   Somewhere early on (typically in main), call
 *      Audit.getInstance().setMessageListener(ml)
 *   to set the message listener to receive all generated Audit messages.
 *
 *   Whenever an auditable event occurs, call one of the Audit.audit() static methods
 *   to actually generate and fire a message.
 *
 * @author: John Hoffmann
 */
public class Audit extends AbstractMessageSource {

	static final private Audit instance = new Audit();
	public final static int AUD_ALL_INFO_MESSAGE 			= 32002;

	public final static int AUD_GATE_RTR_ARROW_UPD_SUCCESS 		= 27000;
	public final static int AUD_GATE_RTR_ARROW_UPD_FAILURE 		= 27001;
        public final static int AUD_GATE_ARROW_MESSAGE                  = 27002;
        public final static int AUD_GATE_RTR_ATS_UPD_SUCCESS            = 27003;
        public final static int AUD_GATE_RTR_ATS_UPD_FAILURE            = 27004;
        public final static int AUD_GATE_ATS_MESSAGE                    = 27005;
        public final static int AUD_GATE_RTR_LMS_UPD_SUCCESS            = 27006;
        public final static int AUD_GATE_RTR_LMS_UPD_FAILURE            = 27007;
        public final static int AUD_GATE_LMS_MESSAGE                    = 27008;
        public final static int AUD_GATE_RTR_NJT_UPD_SUCCESS            = 27009;
        public final static int AUD_GATE_RTR_NJT_UPD_FAILURE            = 27010;
        public final static int AUD_GATE_NJT_MESSAGE                    = 27011;
        public final static int AUD_GATE_RTR_RDT_UPD_SUCCESS            = 27012;
        public final static int AUD_GATE_RTR_RDT_UPD_FAILURE            = 27013;
        public final static int AUD_GATE_RDT_MESSAGE                    = 27014;
        public final static int AUD_GATE_GIP_MESSAGE                    = 27015;

	public final static int AUD_GATE_RTR_MESSAGE 			= 27100;
	public final static int AUD_GATE_RTR_GIP_CONNECT 		= 27200;
	public final static int AUD_GATE_RTR_NJT_CONNECT 		= 27300;
	public final static int AUD_GATE_RTR_NJT_INIT_SENT 		= 27301;
	public final static int AUD_GATE_RTR_NJT_DISCONNECT 	        = 27302;
	public final static int AUD_GATE_RTR_COMM_PUBLISH 		= 27400;
	public final static int AUD_GATE_RTR_COMM_CONNECT  		= 27401;
	public final static int AUD_GATE_RTR_COMM_DISCONNECT 	        = 27402;

/*
 * Audit constructor comment.
 */
private Audit() {
	super();
}
/**
 * Fire an audit message, specifying the audit code and subcode as well
 * as the audit text.
 *
 * @param code - the audit code
 * @param subcode - the audit subcode
 * @param message java.lang.String - the audit message.
 */
public static void audit(int code, int subcode, String message) {

	getInstance().generateAndFireAuditMessage(getInstance(), 
											  getInstance().getClass().getName(), 
											  code,
											  subcode,
											  message);	
}
/**
 * Fire an audit message, specifying the audit code and subcode as well
 * as the audit text.
 *
 * @param source - the object generating the message
 * @param messageSource - text describing the object generating the message.
 * @param code - the audit code
 * @param subcode - the audit subcode
 * @param message java.lang.String - the audit message.
 */
public static void audit(Object source, String messageSource, int code, int subcode, String message) {

	getInstance().generateAndFireAuditMessage(source, 
											  messageSource, 
											  code,
											  subcode,
											  message);	
}
/**
 * Fire an audit message.  Result will be an AUD_ALL_INFO_MESSAGE
 * with the text passed.
 * @param message java.lang.String - the audit message.
 */
public static void audit(String message) {

	getInstance().generateAndFireAuditMessage(getInstance(), 
											  getInstance().getClass().getName(), 
											  AUD_ALL_INFO_MESSAGE,
											  0,
											  message);	
}
/**
 * Generates and fires an audit message.
 * @param code int - the audit code to use
 * @param subcode int - the audit subcode
 * @param message java.lang.String - the associated text.
 */
private void generateAndFireAuditMessage(Object source, String messageSource, int code, int subcode, String message) {

//	try {
		ObjectFactory factory = new ObjectFactory();
		AuditMessage am = factory.createAuditMessage();
		am.setAuditCode(code);
		am.setAuditSubCode(subcode);
		am.setAuditText(message);
		JAXBXMLSource xmls = new JAXBXMLSource(am);
		if (xmls.validateAndLog(am)) {

			DataMessageEvent dme = new DataMessageEvent(source, messageSource);
			dme.setXmlSource(xmls);
			fireMessageEvent(dme);
			return;

		} 
//	} catch (javax.xml.bind.JAXBException jbe) {
//		getLogger().error("JAXBException thrown creating an AuditMessage", jbe);
//	}

	getLogger().error("Unable to send audit information: " +
		              "Code: " + code +
		              "; Message: " + message);
}
/**
 * Returns an instance of Audit.
 * @return com.amtrak.cctip.Audit
 */
public static Audit getInstance() {
	return instance;
}
}
