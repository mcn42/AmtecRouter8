package com.amtrak.rdt.db.consist;

/**
 * Insert the type's description here.
 * Creation date: (12/13/2002 8:47:02 AM)
 * @author: 
 */
public interface ConsistAccessModel extends com.amtrak.accessmodel.AccessModel {
/**
 * Delete all references to the given train.
 * Creation date: (12/13/2002 8:47:37 AM)
 * @param trainId java.lang.Integer
 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
 */
void deleteTrain(Integer trainId) throws com.amtrak.accessmodel.DataAccessException;
/**
 * Insert the method's description here.
 * Creation date: (12/13/2002 8:48:42 AM)
 * @param consist com.amtrak.rdt.db.consist.Consist
 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
 */
void insertConsist(Consist consist) throws com.amtrak.accessmodel.DataAccessException;
}
