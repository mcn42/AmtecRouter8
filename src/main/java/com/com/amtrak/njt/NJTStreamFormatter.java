/**
 *
 * 04/24/2017 BB SPR-U565 Minor changes for JAXB 2.0
 */

package com.amtrak.njt;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

import javax.xml.bind.JAXBException;

import com.amtrak.messagebean.AbstractXMLStreamFormatter;
import com.amtrak.messagebean.beans.Log4JPrinter;
import com.amtrak.messageevent.DataMessageEvent;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.njtmsgs.DeviceStatus;
import com.amtrak.njtmsgs.InitConnection;
import com.amtrak.njtmsgs.Status;
import com.amtrak.njtmsgs.Train;
import com.amtrak.njtmsgs.TrainStatus;
import com.amtrak.util.JAXBXMLSource;

/**
 * @author John Hoffmann
 *
 * Copyright (c) 2004 Amtrak
 * 
 * Reads and writes messages to and from the NJT interface.
 * 
 * */
public class NJTStreamFormatter extends AbstractXMLStreamFormatter {
    
    public static final String[] TAGS = {"DeviceStatus", "TrainStatus", "InitConnection"};
    

    HashSet allowedInterlockings = new HashSet();
    long deviceStatusCounter=1;
    long trainStatusCounter=1;
    
    Log4JPrinter inputPrinter = new Log4JPrinter();
    Log4JPrinter outputPrinter = new Log4JPrinter();
    
    DeviceStatusTranslater deviceTranslater = new DeviceStatusTranslater();
    
    String origin = "Amtrak";


    /**
     * Default constructor.
     */
    public NJTStreamFormatter() {
        super();
        setEnclosingTagArray(TAGS);
        inputPrinter.setName(Log4JPrinter.class.getName() + ".FromNJT");
        outputPrinter.setName(Log4JPrinter.class.getName() + ".ToNJT");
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
				if (o instanceof InitConnection) {
				    initConnection((InitConnection)o);
				} else {
		    		fireMessage(message);
				}
    		} catch (JAXBException e) {
    			getLogger().error(
    				getMessageSource() + ": Error occurred while converting message, message will be ignored\n",
    				e);
    			return true;
    		} catch (ClassNotFoundException cnfe) {
    			getLogger().error(
    				"Unable to load " + DeviceStatus.class.getName() + " implementation class, message will be ignored",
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


    private synchronized void initConnection(InitConnection initConnection) throws IOException {
        
        // first, set the allowed interlockings.
        allowedInterlockings.clear();
        Iterator i = initConnection.getIntlg().iterator();
        while (i.hasNext()) {
            allowedInterlockings.add( ( (InitConnection.Intlg)i.next()).getName() );
        }
        
        trainStatusCounter = 1;
        deviceStatusCounter = 1;
        
        // next, get and send the active trains
        MessageEvent event = TrainInfoCache.getInstance().getActiveTrains();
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
    
    /**
     * Filter out trains that are not in the requested interlocking
     * @param trains - the trains to filter
     * @return - true, the message should be sent.
     */
    private boolean filterInterlockings(TrainStatus trains) {
        
        boolean pass = false;
        
        // if we haven't be initialized, don't send the train:
        if (allowedInterlockings.size()==0) {
            return false;
        }
        
        // if the train is active, see if it is at an interlocking we are interested in
        Iterator iter = trains.getTrain().iterator();
        while (iter.hasNext())  {
            pass = false;
            Train train = (Train)iter.next();
            if (train.getStatus().equalsIgnoreCase("Active")) {
                String intlg = (String) InterlockingMap.getInstance().getTrainIntlg(train.getRR(), train.getId());
                pass = (intlg != null) && allowedInterlockings.contains(intlg);
                
            } else {
                pass = true;
            }
            
            if (!pass) {
                iter.remove();
            }
        }

        return trains.getTrain().size() >0;

	            
    }
    
    
    /**
     * Filter out devices that are not in the requested interlocking list
     * @param devices - the devices to filter
     * @return - true, the message should be sent.
     */
    private boolean filterInterlockings(DeviceStatus devices) {
        
        boolean pass = false;
        
        // if we haven't be initialized, don't send the train:
        if (allowedInterlockings.size()==0) {
            return false;
        }
        
        pass |= filterStatuses(devices.getBridge());
        pass |= filterStatuses(devices.getCircuit());
        pass |= filterStatuses(devices.getExitBlock());
        pass |= filterStatuses(devices.getSignal());
        pass |= filterStatuses(devices.getSwitch());
        pass |= filterStatuses(devices.getTrackBlock());
	pass |= filterStatuses(devices.getInterlockingTrackBlock());
        pass |= filterStatuses(devices.getTraffic());
        return pass;
        


	            
    }

    private boolean filterStatuses(List list) {
        Iterator i = list.iterator();
        while (i.hasNext()) {
            Status status = (Status) i.next();
            String intlg = InterlockingMap.getInstance().getDeviceIntlg(status.getId());
            boolean pass = (intlg != null) && (allowedInterlockings.contains(intlg));
            if (!pass) {
                i.remove();
            }
        }
        return list.size() > 0;
    }

    /** 
     * Gets the value to be used as the originator of the message
     * @return - the originator
     */
    public String getOrigin() {
        return origin;
    }
    
    /** 
     * Sets the value to be used as the originator of the message
     */
    public void setOrigin(String origin) {
        this.origin = origin;
    }

}
