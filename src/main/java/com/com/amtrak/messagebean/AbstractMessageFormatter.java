/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.messagebean;

import com.amtrak.messageevent.*;
import org.apache.logging.log4j.*;
/**
 * Converts MessageEvents.
 * Creation date: (11/29/2002 1:26:27 PM)
 * @author: 
 */
public abstract class AbstractMessageFormatter extends AbstractMessagePipe {


/**
 * AbstractReplyConverter constructor comment.
 */
public AbstractMessageFormatter() {
	super();
}
/**
 * Perform type specific processing of the message data.
 * Creation date: (12/4/2002 11:31:15 AM)
 * @param messageIn javax.xml.bind.MarshallableRootElement
 */
protected abstract Object formatMessage(MessageEvent message);

/**
 * Insert the method's description here.
 * Creation date: (1/9/2003 3:01:53 PM)
 * @return org.apache.log4j.Logger
 */
public Logger getLogger() {
	return LogManager.getLogger(this.getClass().getName());
}
/**
 * Check that the message event is an expected type.
 * Creation date: (12/4/2002 11:30:07 AM)
 * @return boolean
 * @param response com.amtrak.messageevent.MessageEvent
 */
protected abstract boolean isValidMessageType(MessageEvent message);

}
