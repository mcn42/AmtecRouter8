/**
 *
 * 04/24/2017 BB SPR-U565 Minor changes for JAXB 2.0
 */

package com.amtrak.njt2;

import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;

import javax.xml.bind.JAXBException;

import com.amtrak.messageevent.DataMessageEvent;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.njt.AbstractNJTStreamFormatter;
import com.amtrak.njt2msgs.InitConnection;
import com.amtrak.njtmsgs.impl.InitConnectionImpl;
import com.amtrak.util.JAXBXMLSource;

/**
 * @author John Hoffmann, Ron Ploeg
 * 
 * Copyright (c) 2004, 2009 Amtrak
 * 
 * Reads and writes messages to and from the NJT interface.
 * Intended to be used to send messages to NJT (outbound)
 * 
 * */
public class NJT2OutStreamFormatter extends AbstractNJTStreamFormatter {
    
	private String name = null;

    /**
     * Default constructor.
     */
    public NJT2OutStreamFormatter() {
        super();
        setOrigin("Amtrak");
     }

    /* (non-Javadoc)
     * @see com.amtrak.messagebean.InputStreamFormatter#readStream()
     * 
     * readStream handles 3 types of messages - DeviceStatus, TrainStatus, and InitConnection.
     * DeviceStatus and TrainStatus are just forwarded.  InitConnection is intercepted and used
     * to set the allowed interlockings and to generate the initial set of active trains and status values.
     * 
     */
    public boolean readStream() throws IOException {
        
        while (true) {
            InputStream is = this.getNextXmlStream();
            if (is==null) {
                return false;
            }
            
            JAXBXMLSource xmls = null;
            try {
				xmls = new JAXBXMLSource(com.amtrak.njt2msgs.InitConnection.class, is);
				Object o = xmls.getXmlBean();
				DataMessageEvent message = new DataMessageEvent(getSource(), getMessageSource(), xmls);
				inputPrinter.processMessage(message);
				if (o instanceof InitConnectionImpl) {
				    initConnection((com.amtrak.njtmsgs.InitConnection)o);
				} 
	    		fireMessage(message);
    		} catch (JAXBException e) {
    			getLogger().error(
    				getMessageSource() + ": Error occurred while converting message, message will be ignored\n",
    				e);
    			return true;
    		} catch (ClassNotFoundException cnfe) {
    			getLogger().error(
    				"Unable to load " + InitConnection.class.getName() + " implementation class, message will be ignored",
    				cnfe);
    			return true;
    		}

        }
        // return false;
    }

    /* (non-Javadoc)
     * @see com.amtrak.messagebean.OutputStreamFormatter#writeStream(com.amtrak.messageevent.MessageEvent)
     * 
     * writeStream handles three types of messages - TrainStatus, DeviceStatus, and InitConnection
     * InitConnection messages are sent without further processing.  TrainStatus and DeviceStatus have
     * the message checked for requested interlockings, and only the requested interlockings are sent.
     */
    public synchronized void writeStream(MessageEvent message) throws IOException {
        
        // format the event - everything else is done:
        byte[] buffer = null;
        boolean send = true;
        try {
            if (send) {
                inputPrinter.processMessage(message);
                buffer = message.getXmlSource().getXML();
            }
        } catch (Exception e) {
            getLogger().error("Unable to marshal message to NJT, skipping", e);
            return;
        }
        
        if (send) {
        	getLogger().info(name + " writing buffer length=" + buffer.length);
        	String s = new String(buffer);
        	getLogger().info(s);
	        getOutputStream().write(buffer);
	        getOutputStream().flush();
        }
        
    }

    protected synchronized void initConnection(com.amtrak.njtmsgs.InitConnection initConnection) throws IOException {
        
        // first, set the allowed interlockings.
    	getLogger().info("InitConnection message received");
        allowedInterlockings.clear();
        Iterator i = initConnection.getIntlg().iterator();
        while (i.hasNext()) {
        	String s = ((com.amtrak.njtmsgs.InitConnection.Intlg)i.next()).getName();
            allowedInterlockings.add(s);
        	getLogger().info("InitConnection interlocking: " + s);
        }
        
        trainStatusCounter = 1;
        deviceStatusCounter = 1;
             
    }
    
    public void setName(String aName) {
    	name = aName;
    }
 
}
