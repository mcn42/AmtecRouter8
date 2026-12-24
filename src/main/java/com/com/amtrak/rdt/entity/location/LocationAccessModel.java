package com.amtrak.rdt.entity.location;

/**
 * Insert the type's description here.
 * Creation date: (12/16/2002 8:45:28 AM)
 * @author: 
 */
public interface LocationAccessModel extends com.amtrak.accessmodel.AccessModel {
/**
 * Insert the method's description here.
 * Creation date: (12/16/2002 3:04:29 PM)
 * @return com.amtrak.rdt.entity.location.Location
 * @param territoryId java.lang.Integer
 * @param locationName java.lang.String
 */
Location findByTerritoryAndName(Integer territoryId, String locationName);
}
