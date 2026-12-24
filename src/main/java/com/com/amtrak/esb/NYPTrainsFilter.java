package com.amtrak.esb;

import java.util.HashSet;
import java.util.Set;

import com.amtrak.messagebean.AbstractMessageFilter;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status;

/**
 * @author John Hoffmann
 *
 * Filters out ArrowOS updates at NY Penn Station based upon whether the train
 * originates, terminates, or passes through Penn Station.
 */
public class NYPTrainsFilter extends AbstractMessageFilter {
    
    public static final String NYP_CODE = "NYP";		// arrow code for NY Penn Station
    
    private Set thruTrains = new HashSet(200);
    private Set originatingTrains = new HashSet(200);
    private Set terminatingTrains = new HashSet(200);

    /**
     * 
     */
    public NYPTrainsFilter() {
        super();

    }

    /* (non-Javadoc)
     * @see com.amtrak.messagebean.AbstractMessageFilter#passesFilter(com.amtrak.messageevent.MessageEvent)
     */
    public boolean passesFilter(MessageEvent message) {

    	UpdateTrainStatusRQ os = null;
		try {
			os = (UpdateTrainStatusRQ) message.getContents();
			UpdateTrainStatusRQ.TrainStatusInfo tsi = os.getTrainStatusInfo();
			String train = tsi.getTrainNumber();
			Status status = tsi.getStatus();
			String station = tsi.getStation().getLocationCode();
			getLogger().debug("passesFilter: train = " + train + " station = " + station);
			// we only care about checking NY train times
			if (!station.equalsIgnoreCase(NYP_CODE)) {
			    return true;
			}
			
			synchronized (this) {
				// is this an arrival time? - update arrow for terminating and thru trains only.
				if (status.getArrival() != null) {
				    if (!getTerminatingTrains().contains(train) && !getThruTrains().contains(train)) {
				        status.setArrival(null);
				        getLogger().info("Cancelling Arrow Arrival update for " + train +
				                "at NYP: not a thru or terminating train");
				    }
				}
				
				// is this a departure time - update arrow for ogininating and thru trains only.
				if (status.getDeparture() != null) {
				    if (!getOriginatingTrains().contains(train) && !getThruTrains().contains(train)) {
				        status.setDeparture(null);
				        getLogger().info("Cancelling Arrow Departure update for " + train +
		                " at NYP: not a thru or orginating train");
				    }
				}

            }
			
			boolean  returnValue =  ((status.getDeparture()!=null) || (status.getArrival()!=null));
			return returnValue;

		} catch (Exception ex) {
			getLogger().error("Not an UpdateTrainStatusRQ message", ex);
		}

        return false;
    }

    /**
     * Gets the map of trains that originate at Penn Station.
     * @return Returns the originatingTrains.
     */
    public synchronized Set getOriginatingTrains() {
        return originatingTrains;
    }
    /**
     * sets the map of trains that orginate at Penn station
     * @param originatingTrains The originatingTrains to set.
     */
    public synchronized void setOriginatingTrains(Set originatingTrains) {
        this.originatingTrains = originatingTrains;
    }
    /**
     * Gets the map of trains that terminate at Penn Station
     * @return Returns the terminatingTrains.
     */
    public synchronized Set getTerminatingTrains() {
        return terminatingTrains;
    }
    /**
     * Sets the map of trains that terminate at Penn Station
     * @param terminatingTrains The terminatingTrains to set.
     */
    public synchronized void setTerminatingTrains(Set terminatingTrains) {
        this.terminatingTrains = terminatingTrains;
    }
    /**
     * Gets the thru trains for Penn Station
     * @return Returns the thruTrains.
     */
    public synchronized Set getThruTrains() {
        return thruTrains;
    }
    /**
     * Sets the thru trains for Penn Station
     * @param thruTrains The thruTrains to set.
     */
    public synchronized void setThruTrains(Set thruTrains) {
        this.thruTrains = thruTrains;
    }
}
