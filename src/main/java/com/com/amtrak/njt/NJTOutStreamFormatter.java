/**
 *
 * 04/24/2017 BB SPR-U565 Minor changes for JAXB 2.0
 */

package com.amtrak.njt;

import java.io.IOException;
import java.io.InputStream;
import java.util.Calendar;
import java.util.Iterator;

import javax.xml.bind.JAXBException;

import com.amtrak.messageevent.DataMessageEvent;
import com.amtrak.messageevent.MessageEvent;
//import com.amtrak.njtmsgs.DeviceStatus;
import com.amtrak.njtmsgs.DeviceStatus;
import com.amtrak.njtmsgs.InitConnection;
import com.amtrak.njtmsgs.TrainStatus;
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
public class NJTOutStreamFormatter extends AbstractNJTStreamFormatter {
    

    /**
     * Default constructor.
     */
    public NJTOutStreamFormatter() {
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
            InputStream is = getNextXmlStream();
            if (is==null) {
                return false;
            }
            
            JAXBXMLSource xmls = null;
            try {
				xmls = new JAXBXMLSource(InitConnection.class, is);
				Object o = xmls.getXmlBean();
				DataMessageEvent message = new DataMessageEvent(getSource(), getMessageSource(), xmls);
				inputPrinter.processMessage(message);
				if (o instanceof InitConnectionImpl) {
				    initConnection((InitConnection)o);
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
        boolean send;
        try {
            Object o = message.getContents();
            if (o instanceof DeviceStatus	) {
                send = filterInterlockings((DeviceStatus)o);
                if (send) {
                    ((DeviceStatus)o).setSeqNo(deviceStatusCounter++);
                    ((DeviceStatus)o).setOrigin(getOrigin());
                }
            } else if (o instanceof TrainStatus) {
                send = filterInterlockings((TrainStatus)o);
                if (send) {
                    ((TrainStatus)o).setSeqNo(trainStatusCounter++);
                    ((TrainStatus)o).setOrigin(getOrigin());
                    // 2010-11-26 RP Added time, now required in schema
                    ((TrainStatus)o).setTime(Calendar.getInstance());
                }
            } else {
                send = true;
            }
            if (send) {
                outputPrinter.processMessage(message);
                buffer = message.getXmlSource().getXML();
            }
        } catch (Exception e) {
            getLogger().error("Unable to marshal message to NJT, skipping", e);
            return;
        }
        
        if (send) {
	        getOutputStream().write(buffer);
	        getOutputStream().flush();
        }
        
    }

    protected synchronized void initConnection(InitConnection initConnection) throws IOException {
        
        // first, set the allowed interlockings.
        allowedInterlockings.clear();
        Iterator i = initConnection.getIntlg().iterator();
        while (i.hasNext()) {
            allowedInterlockings.add( ( (InitConnection.Intlg)i.next()).getName() );
        }
        
        trainStatusCounter = 1;
        deviceStatusCounter = 1;
        
        // next, get and send the active trains
        MessageEvent event = TrainStatusCache.getInstance().getActiveTrains();
        if (event != null) {
            writeStream(event);
        }
        
        event = DeviceStatusCache.getInstance().getLastStatus();
        if (event != null) {
            // data from getLastStatus is untranslated, so translate it
            event = deviceTranslater.processMessage(event);
            if (event != null) {
                writeStream(event);
            }
        }
        
        
    }
    
 
}
