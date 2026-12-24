/**
 *
 * 04/24/2017 BB SPR-U565 Minor changes for JAXB 2.0 and Java 1.8
 */
package com.amtrak.njt;

import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import com.amtrak.config.NJTConfiguration;
import com.amtrak.messagebean.AbstractMessagePipe;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.messages.TrainInfo;

/**
 * @author John
 *
 * Filters out trains.  A train is passed to NJT if either: it is on the territory we are sending or 
 * if it is an NJT train or it was on the territory we are sending.
 */
public abstract class AbstractTrainInfoIntlgFilter extends AbstractMessagePipe {
    
    protected Set allowedInterlockings = null;
    Set passedTrains = new HashSet(2000);

    /**
     * 
     */
    public AbstractTrainInfoIntlgFilter() {
        super();
    }

    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public MessageEvent processMessage(MessageEvent message) {
        
        boolean pass = false;
        String intlg = null;
        try {
	        Object content = message.getContents();
	        if (content instanceof TrainInfo) {
	            TrainInfo ti = (TrainInfo) content;
	            
	            // There are three cases where we pass data:
	            //   1) NJT trains with direction.
	            //   2) Other trains that are on monitored territory (must have a location)
	            //   3) Exited or deleted trains that were sent to NJ already.
	            if ((ti.getDirection()!=null) && (!ti.getDirection().value().equalsIgnoreCase("Unknown")) ) {
		            if (ti.getCircuit() != null) {
		                intlg = ti.getCircuit().getIntlg();
		                if ((allowedInterlockings==null) || (allowedInterlockings.size()==0)) {
	                        pass = true;
		                } else if (allowedInterlockings.contains(ti.getCircuit().getIntlg())) {
	                        pass = true;
		                }
		                // if this train passed, add it to the set of passed trains
		                if (pass) {
		                    passedTrains.add(ti.getRRCompany() + "." + ti.getTrainName());
		                }
		            } else if (ti.getRRCompany().equalsIgnoreCase("NJT")) {
		                pass = true;
		                intlg = InterlockingMap.NEW_TRAIN;
		                passedTrains.add(ti.getRRCompany() + "." + ti.getTrainName());
		            } else if (ti.isDeleteTrain() || ti.getTrainStatus().value().equalsIgnoreCase(("Exited"))) {
		                // remove it from the list if it exists.
		                intlg = InterlockingMap.EXITED_TRAIN;
		                if (passedTrains.remove(ti.getRRCompany() + "." + ti.getTrainName())) {
		                    pass = true;
		                }
		            }
                    
	            }
	            
		        if (pass) {
		            InterlockingMap.getInstance().addTrain(ti.getRRCompany(), ti.getTrainName(), intlg);
		            fireMessageEvent(message);
		   
		        }
	        }
	        
        } catch (Exception e) {
            getLogger().error("Unexpected exception thrown while processing train info message", e);
            pass = false;
        }
        


        return message;
    }
    
    public abstract void setAllowedInterlockings(Collection c);

}
