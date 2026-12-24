/*
 * Created on Sep 15, 2004
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 *
 * 04/24/2017 BB SPR-U565 Minor changes for JAXB 2.0
 * 09/05/2017 BB/RP SPR-U598 Modifications for unit testing receiving data from NJT
 */
package com.amtrak.njt;

import java.util.Calendar;
import java.util.Iterator;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;

import com.amtrak.messagebean.AbstractMessagePipe;
import com.amtrak.messageevent.DataMessageEvent;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.messages.impl.TrainInfoImpl;
import com.amtrak.njtmsgs.Consist;
import com.amtrak.njtmsgs.Crew;
import com.amtrak.njtmsgs.OSTime;
import com.amtrak.njtmsgs.Train;
import com.amtrak.njtmsgs.TrainStatus;

/**
 * @author John
 *
 * To change the template for this generated type comment go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
public class TrainInfoTranslater extends AbstractMessagePipe {
    
    com.amtrak.njtmsgs.ObjectFactory njtFactory;
    Marshaller njtMarshaller;

    /**
     * Translates a internal train info message to an external train status message.
     */
    public TrainInfoTranslater() {
        super();
        
        try {
            njtFactory  = new com.amtrak.njtmsgs.ObjectFactory();
//            njtMarshaller = njtFactory.createMarshaller();
        	JAXBContext jc = JAXBContext.newInstance(TrainInfoImpl.class); // Just a guess of the type.
        	njtMarshaller = jc.createMarshaller();
        } catch (Exception e) {
            getLogger().error("Unable to create marshaller", e);
        }
    }

    private Object translate(com.amtrak.messages.TrainInfo pscc) {
        
        TrainStatus njt = null;
        
        try {
            njt = njtFactory.createTrainStatus();
            njt.setOrigin("Amtrak");
            njt.setSeqNo(0);
            njt.setTime(Calendar.getInstance());
            
            Train train = njtFactory.createTrain();
            
            train.setId(pscc.getTrainName());
            train.setRR(pscc.getRRCompany());
            train.setDir(pscc.getDirection().value());
            train.setRunDate(pscc.getRunDate());
            train.setStatus(pscc.getTrainStatus().value());
            
            if (pscc.getCircuit() != null) {
                Train.Circuit njtCircuit = njtFactory.createTrainCircuit();
                njtCircuit.setId(pscc.getCircuit().getId());
                train.setCircuit(njtCircuit);
            }
            


            if (pscc.getRRCompany().equalsIgnoreCase("NJT")) {
                if (pscc.getConsist()!=null) {
                    Consist consist = njtFactory.createConsist();
                    consist.setNumCars(pscc.getConsist().getNumCars());
                    consist.setNumEngines(pscc.getConsist().getNumEngines());
                    // JRH/Aarti 2008-05-04
                    // consist.getEngine().addAll(pscc.getConsist().getEngine());
                    Iterator j = pscc.getConsist().getEngine().iterator();
                    while (j.hasNext()) {
                    	String engine = (String)j.next();
                    	com.amtrak.njtmsgs.Consist.Engine njtEngine =
                    		njtFactory.createConsistEngine();
                    	njtEngine.setNum(engine);
                    	consist.getEngine().add(njtEngine);
                    }
                    // JRH/Aarti 2008-05-04 End of Changes
                    train.setConsist(consist);
                }
                
                if (pscc.getReportTime() != null) {
                    OSTime reportTime = njtFactory.createOSTime();
                    reportTime.setLocation(pscc.getReportTime().getLocation());
                    reportTime.setTime(pscc.getReportTime().getTime());
                    reportTime.setTrack(pscc.getReportTime().getTrack()	);
                    train.setReportTime(reportTime);
                }
                
                Iterator i = pscc.getCrew().iterator();
                while (i.hasNext()) {
                    com.amtrak.messages.Crew psccCrew = (com.amtrak.messages.Crew) i.next();
                    Crew njtCrew = njtFactory.createCrew();
                    njtCrew.setCraft(psccCrew.getCraft());
                    njtCrew.setFirstName(psccCrew.getFullName().getFirstName());
                    njtCrew.setLastName(psccCrew.getFullName().getLastName());
                    njtCrew.setMI(psccCrew.getFullName().getMI());
                    njtCrew.setSignupLoc(psccCrew.getDepartureLocation());
                    njtCrew.setSignoffLoc(psccCrew.getArrivalLocation());
                    njtCrew.setSignupTime(psccCrew.getSignupTime());
                    train.getCrew().add(njtCrew);
                }
                train.setEntryTime(pscc.getEntryTime());
                train.setExitTime(pscc.getExitTime());
                
            }
            
            njt.getTrain().add(train);
            
        } catch (Exception e) {
            getLogger().error("Unexpected exception thrown while converting train info message", e);
        }
        
        return njt;
    }
    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public MessageEvent processMessage(MessageEvent message) {
        
        try {
            Object o = message.getContents();
            Object newContents = null;
            if (o instanceof com.amtrak.messages.TrainInfo) {
                newContents = translate((com.amtrak.messages.TrainInfo) o);
            }
            
            if (newContents != null) {
                DataMessageEvent dme = new DataMessageEvent(message);
                dme.setContents(newContents);
                fireMessageEvent(dme);
                return dme;
            } else {
                return message;
            }
        } catch (Exception e) {
            getLogger().error("Unexpected exception thrown formatting TRAININFO message", e);
        }
        return message;
    }

}
