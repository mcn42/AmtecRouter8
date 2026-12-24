package com.amtrak.rdt.db.ostimesched;

import com.amtrak.accessmodel.*;
/**
 * Insert the type's description here.
 * Creation date: (12/13/2002 11:24:31 AM)
 * @author: 
 */
public interface OsTimeSchedAccessModel extends com.amtrak.accessmodel.AccessModel {
/**
 * Delete all references to the given train.
 * Creation date: (12/13/2002 8:47:37 AM)
 * @param trainId java.lang.Integer
 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
 */
void deleteTrain(Integer trainId, Integer territoryId) throws DataAccessException;
/**
 * Insert the method's description here.
 * Creation date: (12/13/2002 11:33:21 AM)
 * @param schedule com.amtrak.rdt.db.ostime.OSTime
 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
 */
void insertOsTimeSched(OsTimeSched osTime) throws DataAccessException;
}
