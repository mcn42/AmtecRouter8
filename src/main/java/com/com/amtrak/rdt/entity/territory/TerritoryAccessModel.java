package com.amtrak.rdt.entity.territory;

/**
 * Insert the type's description here.
 * Creation date: (12/16/2002 9:07:24 AM)
 * @author: 
 */
public interface TerritoryAccessModel extends com.amtrak.accessmodel.AccessModel {
/**
 * Insert the method's description here.
 * Creation date: (12/16/2002 9:08:21 AM)
 * @return com.amtrak.rdt.entity.territory.Territory
 * @param territoryName java.lang.String
 */
Territory findByName(String territoryName);
}
