/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.messagebean.beans;

import org.apache.logging.log4j.*;

import com.amtrak.messagebean.*;
import com.amtrak.messageevent.*;
/**
 * Writes each message to log4J  
 * 
 * <p>Each message sent through processMessage() will be written to a separate 
 * file.  The filename will have the format 
 *   <b>[directory]/[filePrefix]-YYYYMMDD-HHMMSS-UUUU-[suffix].[extension]</b>
 * where the items in [...] are settable properties.  The UUUU is a uniquifier.
 * 
 * <p>Printing to the files can be enabled and disabled by setting the printingEnabled
 * property appropriately.
 * 
 * @author:
 *   John Hoffmann
 */
public class Log4JPrinter extends AbstractMessagePipe {
	
	private boolean messageHeaderIncluded = false;
	private Level level = Level.DEBUG;
	private String name = this.getClass().getName();
	private Logger logger;

	/**
	 * Log4JPrinter constructor.
	 */
	public Log4JPrinter() {
		super();
		logger = LogManager.getLogger(getName());
	}
	/**
	 * Gets an logger (Log4J variety) for logging messages.
	 * @return org.apache.log4j.Logger
	 */
	protected Logger getLogger() {
		return logger;
	}
	/**
	 * Processes a message event.
	 *
	 * This function is called by MessageSource classes whenever a message is generated.
	 * 
	 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
	 */
	public MessageEvent processMessage(MessageEvent message) {

		if ( getLogger().isEnabled(Level.INFO) ) {

			if (isMessageHeaderIncluded()) {
				getLogger().log(Level.INFO, message.toString());
			} else if (message.getXML() != null) {
				getLogger().log(Level.INFO, new String(message.getXML()));
			} else {
				getLogger().log(Level.INFO, "*** No Data ***");
			}

		}


		return fireMessageEvent(message);
		
	}

	/**
	 * Sets the include message header property.
	 * @return
	 */
	public boolean isMessageHeaderIncluded() {
		return messageHeaderIncluded;
	}

	/**
	 * Returns the include message header property.
	 * @param b
	 */
	public void setMessageHeaderIncluded(boolean b) {
		messageHeaderIncluded = b;
	}


	/**
	 * Returns the bean name (also used as the Log4J category.
	 * @return - the name.
	 */
	public String getName() {
		return name;
	}

	/**
	 * Sets the name.   Also gets the logger associated with the name.
	 * @param string - the name
	 */
	public void setName(String string) {
		name = string;
		logger = LogManager.getLogger(name);
	}

	/**
	 * @return
	 */
	public Level  getLevel() {
		return level;
	}

	/**
	 * @param level
	 */
	public void setLevel(Level level) {
		this.level = level;
	}

}
