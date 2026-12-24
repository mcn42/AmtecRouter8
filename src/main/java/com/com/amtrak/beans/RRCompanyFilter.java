/*
 * Created on Jun 25, 2003
 *
 * Copyright (c) National Passenger Railroad.
 *
 * 04/24/2017 BB  SPR-U565 Minor updates for JAXB 2.0
 * 11/26/2019 BB  UN-1489 Filter non-numeric train IDs except those with
 *                allowed suffixes to support TIMACS.
 */
package com.amtrak.beans;


import java.util.ArrayList;
import java.util.Iterator;

import com.amtrak.messages.OSUpdate;
import com.amtrak.messages.TrainInfoRequest;
import com.amtrak.messages.TrainInfo;
import com.amtrak.messagebean.AbstractMessageFilter;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.util.NoMarshallableAvailable;

/**
 * @author jhoffmann
 *  Modified by Ron Ploeg to allow for trains within railroad companies
 *
 * Message filter implementing filtering based upon the railroad company.  This filter will only pass
 * messages that contain either a TrainInfo, TrainInfoRequest, or OSUpdate meassage and who's train
 * matches one on the list of valid companies.
 * 
 * If the list of valid railroad companies has not be configured, <em>all</em> will pass.
 * Modified by Bill Bock to filter non-numeric train Ids except for those with
 * allowed suffixes. The allowed suffixes support TIMACS for weekend/holiday trains
 * with different schedules than normal.
 */
public class RRCompanyFilter extends AbstractMessageFilter {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 9027082022226548017L;
	ArrayList criteria = new ArrayList();
	
	/**
	 * Creates a filter.
	 */
	public RRCompanyFilter() {
		super();
	}

	/**
	 * Checks the message against the list of allowed railroad companys.
	 * @see com.amtrak.messagebean.AbstractMessageFilter#passesFilter(com.amtrak.messageevent.MessageEvent)
	 */
	public boolean passesFilter(MessageEvent message) {

		if (criteria == null) {
			getLogger().error("RRCompanyFilter.passesFilter() called prior to being configured");
			return true;
		}
		
		// find the rrCompany
		String rrCompanyToCheck = null;
		String trainToCheck = null;
		try {
			if (message.getContents() instanceof TrainInfo) {
				rrCompanyToCheck = ((TrainInfo) message.getContents()).getRRCompany();
				trainToCheck = ((TrainInfo) message.getContents()).getTrainName();
			} else if (message.getContents() instanceof TrainInfoRequest) {
				rrCompanyToCheck = ((TrainInfoRequest) message.getContents()).getRRCompany();
				trainToCheck = ((TrainInfoRequest) message.getContents()).getTrainName();
			} else if (message.getContents() instanceof OSUpdate) {
				rrCompanyToCheck = ((OSUpdate) message.getContents()).getRRCompany();
				trainToCheck = ((OSUpdate) message.getContents()).getTrainName();
			} else {
				getLogger().info("Message received with unknown data type: " +
								  (message.getContents()==null ? "no data" : 
								  		message.getContents().getClass().getName()));
				return false;
			}
			if (rrCompanyToCheck == null) {
				getLogger().info("Message received with no railroad company id : " +
						  	  		message.getContents().getClass().getName());
				return false;
			}
			if (trainToCheck == null) {
				getLogger().info("Message received with no train id : " +
						  	  		message.getContents().getClass().getName());
				return false;
			}
			// UN-1489 cryptic code to insure it's numeric
			if (! trainToCheck.matches("-?\\d+(\\.\\d+)?")) { 
                                // if not numeric....
				int ii = 0;
				StringBuffer digits = new StringBuffer();
				StringBuffer suffix = new StringBuffer();
				boolean match = false;
				// If the trailing chars match any of the allowed suffixes, then let it pass. 
				// Get digits
				for( ii=0; ii<trainToCheck.length(); ii++ ) {
					if ( Character.isDigit(trainToCheck.charAt(ii)) ) {
						digits.append(trainToCheck.charAt(ii));
					} else {
						break;
					}
				}
				// Get suffix
				for (; ii < trainToCheck.length(); ii++) {
					suffix.append(trainToCheck.charAt(ii));
				}
				// No digits, it's an error
				if ( digits.length() == 0) {
					getLogger().info("Message received with non-numeric train id : " +
							trainToCheck + " : " +	message.getContents().getClass().getName());
					return false;
				}
				else {
					if ( digits.length() < trainToCheck.length()) {
						String[] allowedSuffixes = {"SA", "SAT", "SU", "SUN", "SS", "SSH" };
						for (ii = 0; ii<allowedSuffixes.length; ii++) {
							if ( suffix.toString().equals(allowedSuffixes[ii])) {
								match = true;
								break;
							}
						}
						// Sufix is not in the list
						if (! match) {
							getLogger().info("Message received with non-numeric train id : " +
									trainToCheck + " : " +	message.getContents().getClass().getName());
							return false;
						}
					}
				}
			}
		
		} catch (NoMarshallableAvailable nma) {
			getLogger().error("Exception thrown while getting contents", nma);
			return false;
		}
		
		
		// figure out the return value.
		boolean passes = false;
		Iterator iter = criteria.iterator();
		while (iter.hasNext()) {
			RRCompanyTrains rrCoTrains = (RRCompanyTrains)iter.next();
			String rrCompany = rrCoTrains.getRRCo();
			if (rrCompany.equalsIgnoreCase(rrCompanyToCheck)) {
				// if no trains were specified for the rr co, then all trains pass
				if ((rrCoTrains.getTrains() == null) || (rrCoTrains.getTrains().length == 0)) {
					passes = true;
					break;
				} else {
					for (int j = 0; j < rrCoTrains.getTrains().length; j++) {
						if (rrCoTrains.getTrains()[j].equalsIgnoreCase(trainToCheck)) {
							passes = true;
							break;
						}
					}
				}
			}
		}
		
		return passes;
	}

	public void addRRCoTrains (RRCompanyTrains inRRCoTrains) throws IllegalArgumentException {
		if (inRRCoTrains.getRRCo() == null) {
			throw new IllegalArgumentException("Railroad company is null");
		}
		criteria.add(inRRCoTrains);
	}

}
