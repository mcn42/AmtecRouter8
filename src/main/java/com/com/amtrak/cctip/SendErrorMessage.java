/*
 * Created on Jun 25, 2003
 *
 * Copyright (c) 2003 Amtrak.
 *
 * 04/24/2017 BB  SPR-U565 Minor changes for JAXB 2.0
 */
package com.amtrak.cctip;

import javax.xml.bind.JAXBException;

import com.amtrak.messages.ErrorMessage;
import com.amtrak.messages.ObjectFactory;
import com.amtrak.messagebean.AbstractMessageSource;
import com.amtrak.messagebean.MessageListener;
import com.amtrak.messageevent.DataMessageEvent;
import com.amtrak.util.JAXBXMLSource;

/**
 * @author jhoffmann
 *
 * Singleton class for sending error messages in the com.amtrak.messages.ErrorMessage format.
 */
public class SendErrorMessage extends AbstractMessageSource {
	
	static final private SendErrorMessage instance = new SendErrorMessage();
	static private final ObjectFactory factory = new ObjectFactory();

	/**
	 * Private constructor (singleton class)
	 */
	private SendErrorMessage() {
		super();
	}
	
	/**
	 * Sets the global message listener
	 * @param l - the message listeners
	 */
	static public void setListener(MessageListener l) {
		instance.setMessageListener(l);
	}
	
	/**
	 * Gets the global message listener
	 * @return - the global message listener
	 */
	static public MessageListener getListener() {
		return instance.getMessageListener();
	}
	
	/**
	 * Sends an error message.
	 * @param source - the message source, required, non-null.
	 * @param message - the message, required, no-null.
	 * @param detail - more detail, optional.
	 */
	static public void error(String source, String message, String detail) {
		
//		try {
			ErrorMessage e = factory.createErrorMessage();
			e.setErrorSource(source);
			e.setErrorText(message);
			if (detail != null) {
				e.setErrorDetail(detail);
			}
			
			JAXBXMLSource xml = new JAXBXMLSource(e);
			if (xml.validateAndLog(e)) {
				DataMessageEvent event = new DataMessageEvent(instance, source);
				event.setXmlSource(xml);
				instance.fireMessageEvent(event);
			}
			
			
//		} catch (JAXBException e) {
//			instance.getLogger().error("Unexpected exception thrown creating an error message", e);
//			return;
//		}
		
	}
	
	/**
	 * Sends an error message.
	 * @param source - the message source, required, non-null.
	 * @param message - the message, required, no-null.
	 */
	static public void error(String source, String message) {
		error(source, message, null);		
	}
	
		

}
