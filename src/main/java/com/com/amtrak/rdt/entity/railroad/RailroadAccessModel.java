package com.amtrak.rdt.entity.railroad;

/**
 * Provides methods for accessing the RDT Railroad SQL table.
 * Creation date: (12/10/2002 1:11:14 PM)
 * @author: 
 */
public interface RailroadAccessModel extends com.amtrak.accessmodel.AccessModel {
/**
 * Lookup Railroad by abbreviation.
 * Return the railroad data if found,
 * return null if not found.
 * Creation date: (12/10/2002 1:12:46 PM)
 * @return com.amtrak.rdt.entity.railroad.Railroad
 * @param rrAbbrev java.lang.String
 */
Railroad findByAbbrev(String rrAbbrev);

/**
 * Finds the railroad by name.
 * @param rrName - the name to lookup.
 * @return - the railroad data if found, null if not found
 */
Railroad findByName(String rrName);

/**
 * Translates the full rr company name to the abbreviation.
 * @param rrCompany - the name to be translated
 * @return - the abbreviaion.
 */
public String translateRRCompany(String rrCompany);

}
