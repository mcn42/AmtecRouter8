/**
 *
 * 06/21/2017 BB  SPR-U565 Changes to support new Arrow EBS router
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.messagebean;

import com.amtrak.messageevent.*;
import com.amtrak.util.*;
import org.apache.logging.log4j.*;

/**
 * Converts ReplyMessageEvents.
 * Creation date: (11/29/2002 1:26:27 PM)
 * 
 * @author:
 */
public abstract class AbstractResponseConverter extends AbstractMessagePipe {
    private com.amtrak.messageevent.ReplyMessageEvent reply;
    private com.amtrak.messageevent.RequestMessageEvent request;

    /**
     * AbstractReplyConverter constructor comment.
     */
    public AbstractResponseConverter() {
        super();
    }

    /**
     * Gets the logger.
     * 
     * @return org.apache.log4j.Logger
     */
    public Logger getLogger() {
        return LogManager.getLogger(this.getClass().getName());
    }

    /**
     * Gets the reply
     * 
     * @return com.amtrak.messageevent.ReplyMessageEvent
     */
    protected com.amtrak.messageevent.ReplyMessageEvent getReply() {
        return reply;
    }

    /**
     * Gets the request.
     * 
     * @return com.amtrak.messageevent.RequestMessageEvent
     */
    protected com.amtrak.messageevent.RequestMessageEvent getRequest() {
        return request;
    }

    /**
     * Check that the request event is an expected type.
     * 
     * @return boolean - true, it passes
     * @param response com.amtrak.messageevent.RequestMessageEvent
     */
    protected abstract boolean isValidRequestType(RequestMessageEvent request);

    /**
     * Check that the response data is an expected type.
     * 
     * @return boolean - true, it passes.
     * @param response com.amtrak.util.XMLSource
     */
    protected abstract boolean isValidResponseType(XMLSource response);

    /**
     * Processes a message event.
     *
     * This function is called by MessageSource classes whenever a message is
     * generated.
     * 
     * @param message com.amtrak.messagebean.MessageEvent - the message to be
     *                processed.
     */
    public com.amtrak.messageevent.MessageEvent processMessage(
            com.amtrak.messageevent.MessageEvent message) {

        request = null;
        reply = null;

        if (!targetExists()) {
            getLogger().error("Proramming error: no target for response data");
            return message;
        }

        if (!(message instanceof ReplyMessageEvent)) {
            getLogger().error(
                    "Programming error: expecting a reply message event, got "
                            + message.getClass().getName());
            return message;
        }

        reply = (ReplyMessageEvent) message;
        request = reply.getRequestMessage();

        if (!isValidRequestType(request)) {
            getLogger().error("Programming error: invalid request type in response received");
            return message;
        }

        XMLSource source = message.getXmlSource();

        // UN-3153 test for NULL XMLSource
        if (source == null) {
            String msg = String.format("Data error: response XML was NULL for message class '%s'",
                    message.getClass().getCanonicalName());
            getLogger().error(msg);
            return message;
        }

        if (!isValidResponseType(source)) {
            // UN-4755 enhanced debugging
            // message, source, request, & reply are tested NOT NULL at this point
            StringBuilder sb = new StringBuilder();
            sb.append("\nUN-4755 Invalid Response Type Error:\n");
            sb.append(String.format("Message class:  %s\n", message.getClass().getCanonicalName()));
            sb.append(String.format("XML Src class:  %s\n", source.getClass().getCanonicalName()));
            sb.append(String.format("Request class:  %s\n", request.getClass().getCanonicalName()));
            sb.append(String.format("Response class: %s\n", reply.getClass().getCanonicalName()));
            sb.append(String.format("Message ID:     %s\n", message.getMessageId()));
            sb.append(String.format("Response XML: \n%s", source.getXMLString()));
            getLogger().error(sb.toString());
            getLogger().error("UN-4755 Stack trace: ", new Exception());
            return message;
        }

        MessageEvent eventToFire = processResponse(reply);
        if (eventToFire != null) {
            fireMessageEvent(message);
        }

        return message;
    }

    /**
     * Perform type specific processinbg of the response data.
     * 
     * @param response com.amtrak.messageevent.ReplyMessageEvent
     */
    protected abstract MessageEvent processResponse(ReplyMessageEvent response);

    /**
     * Check to see if there is supposed to be a target
     * (data sink) for the response data. Return true
     * if the target exists or if there is no target.
     * 
     * @return boolean
     */
    protected abstract boolean targetExists();
}
