package com.amtrak.accessmodel;

import java.util.*;
import com.amtrak.business.BusinessObject;
import com.amtrak.business.Visitor;
import com.amtrak.business.VisitException;
/**
 * This interface defines the standard methods implemented by all AccessModels, both SQL and
 * memory resident.
 * @author: TCP LLC
 */
public interface AccessModel {
	public static final int MEMORY_READ_ONLY = 1;
	public static final int MEMORY_UPDATE = 2;
	public static final int READ_ONLY = 3;
	public static final int UPDATE = 4;
	public static final int PERSISTENT = 5;
	public static final int MEMORY_ONLY = 6;
/**
 * Adds a single object to the collection.
 * @param b com.amtrak.business.BusinessObject - the object to be added.
 */
public void add(BusinessObject b) throws DataAccessException;
/**
 * Adds a list of objects to collection.
 *
 * Note:  the business objects in the list should be of the same type and
 * compatible with the access model.
 *
 * @param businessObjects java.util.List - the objects to be added.
 * @exception com.amtrak.business.DataAccessException - Error occurred while adding
 * the objects to the collection.
 */
public void add(ArrayList businessObjects) throws DataAccessException;
/**
 * Deletes an object from the collection.
 * @param b com.amtrak.business.BusinessObject - the object to be deleted.
 * @exception DataAccessException - thrown if an error occurs during the deletion.
 */
public void delete(BusinessObject b) throws DataAccessException;
/**
 * Deletes the previous selected objects from the collection.
 *
 * @exception DataAccessException - thrown if an error occurs during the deletion.
 */
public void deleteSelected() throws DataAccessException;
/**
 * Returns the count of objects that were visited and returned false from the visit method.
 *
 * @return int - the count of "failed" visitors.
 */
 public abstract int getCountFailed();
/**
 * Returns the count of objects that were visited and returned true from the visit method.
 *
 * @return int - the count of "successfully" visited objects.
 */
 public abstract int getCountSucceeded();
/**
 * Returns the count of objects that were visited. and returned false from the visit method.
 *
 * Note: getCountVisited()==getCountFailed() + getCountSucceeded();
 *
 * @return int - the count of visited objects.
 */
 public abstract int getCountVisited();
/**
 * Gets an iterator to access the previously selected group of objects in the
 * the collection.
 * @return com.amtrak.business.DataAccessIterator - an iterator to loop through the group
 * of selected items.
 * @exception DataAccessException - thrown if an error occurs during the selection of items.
 */
DataAccessIterator getSelected() throws DataAccessException;
/**
 * Imports a collection from data from another access model to fill this model.
 *
 * Note: this function is normally used to load a reference SQL database into memory.
 *
 * @param importAM com.amtrak.accessmodel.AccessModel - the access model used to get the data.
 * @exception com.amtrak.accessmodel.DataAccessException - thrown if either the import operation
 * is not supported or an error occurred during the import.
 */
void importPersistentData(AccessModel importAM) throws DataAccessException;
/**
 * Returns true if a selection has been set but the getSelected() method has not be called.
 * 
 * @return boolean - true if selection set, false otherwise.
 */
boolean isSelected();
/**
 * Returns true if the primary key of the two business objects are identical.
 * 
 * @return boolean - true:  keys match.  false:  keys don't match or don't know.
 * @param obj1 com.amtrak.business.BusinessObject - first object to compare.
 * @param obj2 com.amtrak.business.BusinessObject - second object to compare.
 */
public boolean samePrimaryKey(BusinessObject obj1, BusinessObject obj2);
/**
 * Selects all the objects in the collection.
 * @exception com.amtrak.business.DataAccessException Thrown if an error occurs during the selection.
 */
void selectAll() throws DataAccessException;
/**
 * Updates the specified business object.
 * @param b com.amtrak.business.BusinessObject - the new version.
 */
public void update(BusinessObject b) throws DataAccessException;
/**
 * Visits every object in the collection with the passed visitor.
 *
 * @param Visitor theVistor - the vistor to be applied to each object.
 * @exception DataAccessException - thrown if an error occurs while accessing the objects.
 * @exception VisitException - thrown if an error occurs while visiting the object.
 */
public void visitSelected(Visitor c) throws DataAccessException, VisitException;
}
