/**
 * 
 * 04/24/2017 BB SPR-U565 Changes for JAXB 2.0
 *  6/19/2017 PJA SPR-U565 Comment out unused, erroneous code
 *  08/22/2017 BB/RP SPR-U598 Modifications for unit testing receiving data from NJT
 *
 *  Processes TrainStatus messages coming from NJT, which will be then
 *  forwarded to the CCTIP. This allows updates to train on foreign territory
 *  displayed for informational purposes on the local track model.
 *
 */
package com.amtrak.njt2;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.amtrak.messagebean.AbstractMessagePipe;
import com.amtrak.messageevent.DataMessageEvent;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.messages.FullName;
import com.amtrak.messages.TrainInfo;
import com.amtrak.messages.TrainStatus;
import com.amtrak.njt2msgs.Crew;
import com.amtrak.njt2msgs.OSTime;
import com.amtrak.njt2msgs.Train;
import com.amtrak.njt2msgs.TrainConsist.Engine;
import com.amtrak.messages.Direction;

/**
 * @author Ron Ploeg
 *
 */
public class TrainStatusTranslator extends AbstractMessagePipe {

    com.amtrak.messages.ObjectFactory psccFactory;
    public static final String UNKNOWN_INTERLOCKING = "UNK";

    /**
     * Translates a internal train info message to an external train status message.
     */
    public TrainStatusTranslator() {
        super();
        
        try {
            psccFactory  = new com.amtrak.messages.ObjectFactory();
        } catch (Exception e) {
            getLogger().error("Unable to create marshaller", e);
        }
    }

    // The translate method for njtmsgs format trains.
    private List<TrainInfo> translate(com.amtrak.njt2msgs.TrainStatus njt) {
        
    	List<TrainInfo> trainList = null;
     
        try {
        	Iterator<Train> iter = njt.getTrain().iterator();
        	while (iter.hasNext()) {
        		com.amtrak.njt2msgs.Train t = (com.amtrak.njt2msgs.Train) iter.next();
                TrainInfo pscc = psccFactory.createTrainInfo();
                pscc.setDeleteTrain(t.isDelete());
                pscc.setDirection(Direction.fromValue(t.getDir()));
                pscc.setEntryTime(t.getEntryTime());
                pscc.setExitTime(t.getExitTime());
                pscc.setRRCompany(t.getRR());
                pscc.setRunDate(t.getRunDate());
                pscc.setTrainID(t.getId());  // we send name as id to NJT
                pscc.setTrainName(t.getId());  // name same as id
                pscc.setTrainStatus(TrainStatus.fromValue(t.getStatus()));
                // circuit elements
                // 2009-06-22 Conversation with Aarti - an exited train will have no circuit
                if ((t.getCircuit() != null) && (t.getCircuit().getId().length() > 0)) {
	                pscc.setCircuit(psccFactory.createTrainInfoCircuit());
	                // strip off the interlocking at beginning of device id TODO FIX this
	                int ix = t.getCircuit().getId().indexOf("-");
	                String intlg = null;
	                if (ix < 1) {
	                	// unexpected condition
	                	intlg = UNKNOWN_INTERLOCKING;
	                	getLogger().error("Train Status " + t.getId() + ": cannot determine interlocking for track circuit (" + t.getCircuit().getId() + ")");
	                } else {
	                	intlg = new String(t.getCircuit().getId().substring(0, ix));
	                }
	                // String modifiedId = new String(t.getCircuit().getId().substring(ix));
	                pscc.getCircuit().setId(t.getCircuit().getId());
	                pscc.getCircuit().setIntlg(intlg);  // don't know interlocking
                }
                // consist elements
                if (t.getConsist() != null) {
                    com.amtrak.messages.Consist consist = psccFactory.createConsist();
	                consist.setNumCars(t.getConsist().getNumCars());
	                consist.setNumEngines(t.getConsist().getNumEngines());

	                List<Engine> engList = t.getConsist().getEngine();
	                if ((engList != null) && ! engList.isEmpty()) {
	                	com.amtrak.njt2msgs.TrainConsist.Engine engType
	                		= (com.amtrak.njt2msgs.TrainConsist.Engine) engList.get(0);
	                	String engNum = engType.getNum();
	                	consist.getEngine().add(engNum);
	                }

	                //Iterator j = t.getConsist().getEngine().iterator();
	                //while (j.hasNext()) {
	                //	String engine = (String)j.next();
	                //	consist.getEngine().add(engine);
	                //}
	                pscc.setConsist(consist);
               }
                 
                // report time elements
                if (t.getReportTime() != null) {
                    com.amtrak.messages.OSTime reportTime = psccFactory.createOSTime();
	                reportTime.setLocation(t.getReportTime().getLocation());
	                reportTime.setManual(false); // don't know value
	                reportTime.setTime(t.getReportTime().getTime());
	                reportTime.setTrack(t.getReportTime().getTrack());
	                pscc.setReportTime(reportTime);
                }
                
                // crew elements
                if (t.getCrew() != null) {
	                Iterator<Crew> k = t.getCrew().iterator();
	                while (k.hasNext()) {
	                    com.amtrak.messages.Crew crew = psccFactory.createCrew();
	                	com.amtrak.njt2msgs.Crew njtCrew = (com.amtrak.njt2msgs.Crew)k.next();
	                	crew.setArrivalLocation(njtCrew.getSignupLoc());
	                	crew.setDepartureLocation(njtCrew.getSignoffLoc());
	                	FullName fullName = psccFactory.createFullName();
	                	fullName.setFirstName(njtCrew.getFirstName());
	                	fullName.setLastName(njtCrew.getLastName());
	                	fullName.setMI(njtCrew.getMI());
	                	crew.setFullName(fullName);
	                	crew.setCraft(njtCrew.getCraft());
	                	crew.setSignupTime(njtCrew.getSignupTime());
	                	pscc.getCrew().add(crew);
	                }
                }
                // OS time elements
                if (t.getOSTime() != null) {
	                Iterator<OSTime> l = t.getOSTime().iterator();
	                while (l.hasNext()) {
	                    com.amtrak.messages.OSTime osTime = psccFactory.createOSTime();
	                	com.amtrak.njtmsgs.OSTime njtOSTime = (com.amtrak.njtmsgs.OSTime)l.next();
	                	osTime.setLocation(njtOSTime.getLocation());
	                	osTime.setManual(false); // don't know
	                	osTime.setTime(njtOSTime.getTime());
	                	osTime.setTrack(njtOSTime.getTrack());
	                	pscc.getOSTime().add(osTime);
	                }
                }
                
                // schedule time elements
                if (t.getScheduleTime() != null) {
	                Iterator<OSTime> m = t.getScheduleTime().iterator();
	                while (m.hasNext()) {
	                    com.amtrak.messages.OSTime osTime = psccFactory.createOSTime();
	                	com.amtrak.njtmsgs.OSTime njtOSTime = (com.amtrak.njtmsgs.OSTime)m.next();
	                	osTime.setLocation(njtOSTime.getLocation());
	                	osTime.setManual(false); // don't know
	                	osTime.setTime(njtOSTime.getTime());
	                	osTime.setTrack(njtOSTime.getTrack());
	                	pscc.getScheduleTime().add(osTime);
	                }
                }
                if (trainList == null) {
                	trainList = new ArrayList<TrainInfo>();
                }
                trainList.add(pscc);
        	}
        } catch (Exception e) {
            getLogger().error("Unexpected exception thrown while converting TrainStatus message", e);
        }
        return trainList;
    }
    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public MessageEvent processMessage(MessageEvent message) {
        
        try {
            Object o = message.getContents();
            List<TrainInfo> trainInfoList  = null;
           	trainInfoList = translate((com.amtrak.njt2msgs.TrainStatus) o);
            if (trainInfoList != null) {
            	Iterator<TrainInfo> iter = trainInfoList.iterator();
            	while (iter.hasNext()) {
            		TrainInfo ti = (TrainInfo) iter.next();
	                DataMessageEvent dme = new DataMessageEvent(this, "NJT2Router", ti);
	                String tc = new String();
	                if (ti.getCircuit() != null) {
	                	tc = " " + ti.getCircuit().getId();
	                }
	                getLogger().info("Sending TrainInfo to workstation " + ti.getRRCompany() + " " + ti.getTrainID() + ti.getDirection() + " " + tc);
	                fireMessageEvent(dme);
	                //this.getMessageListener().processMessage(dme);
            	}
            }
        } catch (Exception e) {
            getLogger().error("Unexpected exception thrown formatting TrainStatus message", e);
        }
        return message;
    }

}
