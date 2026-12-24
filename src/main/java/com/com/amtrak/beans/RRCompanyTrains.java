/**
 * 
 */
package com.amtrak.beans;

/**
 * @author Ron Ploeg
 *
 */
public class RRCompanyTrains {

	private String rrCo = null;
	private String[] trains = null;
	
	public void setRRCo (String inRRCo) {
		rrCo = inRRCo;
	}
	
	public void setTrains (String[] inTrains) {
		trains = inTrains;
	}

	public String getRRCo() {
		return rrCo;
	}

	public String[] getTrains() {
		return trains;
	}

}
