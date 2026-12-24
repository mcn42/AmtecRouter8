package com.amtrak.rdt.db.crewassignment;

import com.amtrak.accessmodel.*;
/**
 * Insert the type's description here.
 * Creation date: (12/13/2002 9:49:53 AM)
 * @author: 
 */
public interface CrewAssignmentAccessModel extends com.amtrak.accessmodel.AccessModel {
/**
 * Delete all references to the given train.
 * Creation date: (12/13/2002 8:47:37 AM)
 * @param trainId java.lang.Integer
 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
 */
void deleteTrain(Integer trainId) throws DataAccessException;
/**
 * Insert the method's description here.
 * Creation date: (12/13/2002 9:51:32 AM)
 * @param crewAssignment com.amtrak.rdt.db.crewassignment.CrewAssignment
 */
void insertCrewAssignment(CrewAssignment crewAssignment) throws DataAccessException;
}
