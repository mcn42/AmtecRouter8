package com.amtrak.rdt.entity.track;

/**
 * Insert the type's description here.
 * Creation date: (12/16/2002 9:07:24 AM)
 * @author: 
 */
public interface TrackAccessModel extends com.amtrak.accessmodel.AccessModel {
/**
 * Insert the method's description here.
 * Creation date: (12/16/2002 9:08:21 AM)
 * @return com.amtrak.rdt.entity.track.Track
 * @param locationId java.lang.Integer
 * @param territoryName java.lang.String
 */
Track findByLocationAndName(Integer locationId, String trackName);
}
