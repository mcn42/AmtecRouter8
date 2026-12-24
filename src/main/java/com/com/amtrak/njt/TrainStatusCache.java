/*
 * Created on Sep 14, 2004
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 *
 * 04/24/2017 BB SPR-U565 Changes for JAXB 2.0
 * 09/05/2017 BB/RP SPR-U598 Modifications for unit testing receiving data from NJT
 */
package com.amtrak.njt;

import java.io.ByteArrayOutputStream;
import java.util.Calendar;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;

import com.amtrak.messagebean.AbstractMessagePipe;
import com.amtrak.messageevent.DataMessageEvent;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.njtmsgs.ObjectFactory;
import com.amtrak.njtmsgs.TrainStatus;
import com.amtrak.njtmsgs.impl.TrainImpl;
import com.amtrak.njtmsgs.impl.TrainStatusImpl;
import com.amtrak.njtmsgs.Train;
import com.amtrak.util.CacheMap;

/**
 * @author John
 *
 * To change the template for this generated type comment go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
public class TrainStatusCache extends AbstractMessagePipe {
    
    private static TrainStatusCache instance = new TrainStatusCache();
    
    private CacheMap map = new CacheMap(5000);
    private ObjectFactory factory = new ObjectFactory();
    private static Calendar calendar = Calendar.getInstance();
    private String origin = "Amtrak";

	/**
     * 
     */
    private TrainStatusCache() {
        super();
    }

    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public synchronized MessageEvent processMessage(MessageEvent message) {
        
        try {
            Object contents = message.getContents();
            if (contents instanceof TrainStatus) {
                TrainStatus trainStatus = (TrainStatus) contents;
                Train[] trains = (Train[])trainStatus.getTrain().toArray(new Train[trainStatus.getTrain().size()]);
                for (int i=0;i<trains.length; i++) {
                    // don't send exited trains (allow first message)
                    String key = trains[i].getRR() + "." + trains[i].getId();
                    if (trains[i].getStatus().equalsIgnoreCase("Exited")) {
                        if (map.containsKey(key)) {
                            // let this one pass, but remove it.
                            map.remove(key);
                        } else {
                            // either never passed or already exited.
                            trainStatus.getTrain().remove(trains[i]);
                        }
                    } else {
                        Train t = (Train)map.put(key, trains[i]);
                        // 2010-12-28 RDJP Restore duplicate check that was removed 2010-11-20
                        if (compare(t, trains[i])) {
                            // they are equal, don't send
                            trainStatus.getTrain().remove(trains[i]);
                        }
                    }
                }
                if (trainStatus.getTrain().size()>0) {
                    return fireMessageEvent(message);
                } else {
                    return null;
                }
                
            } else {
                getLogger().error("Invalid message type passed " + contents.getClass().getName());
            }
        } catch (Exception e) {
            getLogger().error("Unexpected exception thrown processing message", e);
        }
        
        return message;
    }
    
    /**
     * Converts a train fragment to a string for comparison.
     * @param t - the train to convert
     * @return - the converted train.
     */
    private String convertToString(Train t) {
        
        try {
            TrainStatus ts = factory.createTrainStatus();
            ts.setOrigin(origin); 	// don't care
            ts.setSeqNo(0);
            ts.setTime(calendar);  // don't care
            ts.getTrain().add(t);
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream(2000);
//            factory.createMarshaller().marshal(ts, baos);
            JAXBContext context = JAXBContext.newInstance(TrainStatusImpl.class);
            Marshaller jaxbMarshaller = context.createMarshaller();
            jaxbMarshaller.marshal(ts, baos);
            return (baos.toString());
        } catch (Exception e) {
            getLogger().error("Unexpected exception thrown", e);
        }
        return null;
        
    }
    
    /**
     * Compares two train messages
     * @param t1 - the first train (can be null)
     * @param t2 - the second train (cannot be null)
     * @return - true, the events match.
     */
    private boolean compare(Train t1, Train t2) {
        if (t1 == null) {
            return false;
        }
        
        String t1s = convertToString(t1);
        String t2s = convertToString(t2);
        if (t1s != null) {
            return t1s.equals(t2s);
        } else {
            return false;
        }
        
    }

    /** 
     * Resets the cache by emptying the map.
     *
     */
    public synchronized void reset() {
        map.clear();
    }
    
    /**
     * Formats a message and sends all of the trains in the cache.
     *
     */
    public synchronized MessageEvent getActiveTrains() {
        
//        try {
            TrainStatus ts = factory.createTrainStatus();
            ts.setOrigin(origin);
            ts.setSeqNo(0);
            ts.getTrain().addAll(map.values());
            DataMessageEvent event = new DataMessageEvent(this, "Gateway", ts);
            return event;
//        } catch (JAXBException e) {
//            getLogger().error("Unexpected exception building all trains message", e);
//        }
//        return null;
        
        
    }

	public void setOrigin(String origin) {
		this.origin = origin;
	}

    public String getOrigin() {
		return origin;
	}

    /**
     * Returns the singleton instance
     * @return - the singleton
     */
    public static synchronized TrainStatusCache getInstance() {
        return instance;
    }
}
