/*****
 *  01/11/2022 BB  UN-2495 update to log4j2
 ****/
package com.amtrak.accessmodel;

import java.util.*;
import com.amtrak.business.*;
import org.apache.logging.log4j.*;
/**
 * The base abstract class used to derive MemoryAccessModels for collections of
 * objects being maintained in memory.  MemoryAccessModels are most usefull for
 * either batch processing, or read only data that is accessed frequently.
 *
 * @author: Trilobyte Consulting Partners, LLC
 *
 * Copyright (c) 2000, 2001, 2002.
 **/
public abstract class MemoryAccessModel implements AccessModel {
	protected SortedMap map=null;
	
	private TreeMap cacheDeleted=null;
	private TreeMap cacheNew=null;
	private TreeMap cacheUpdated=null;
	private boolean useCache = true;

	private final static int DELETE=1;
	private final static int UPDATE=2;
	private final static int ADD=3;


	
	private SortedMap[] altKeys;

	private boolean selectionSet = false;
	private MemoryAccessIterator iter=null;

	private boolean selectionVisited = false;
	private int countVisited = 0;
	private int countFailed = 0;

	protected static Logger logger = LogManager.getLogger(MemoryAccessModel.class.getName());


	/**
	 * AltKey
	 * The AltKey class implements a comparable object based upon a comparable AltKey object and
	 * a comparable primary key object.  This class is used 
	 * Creation date: (11/3/2000 2:21:44 PM)
	 * @author: John Hoffmann
	 */
	protected class AltKey implements Comparable {
		public Comparable altKeyValue;
		public Comparable priKeyValue;
		public AltKey () {
			super();
		};
		public int compareTo(Object o) {
			AltKey ak = (AltKey) o;
			int returnValue;

			returnValue = nullCompareTo(this.altKeyValue, ak.altKeyValue);
			if (returnValue==0) {
				returnValue =  nullCompareTo(this.priKeyValue, ak.priKeyValue);
			}
			return returnValue;
		};
	};

/**
 * MemoryAccessModel constructor.
 */
public MemoryAccessModel() {
	
	super();

	this.map = (SortedMap)MemoryManager.getMemoryObject(this.getClass().getName()+".map");
	if (this.map == null) {
		this.map = Collections.synchronizedSortedMap(new TreeMap());
		MemoryManager.putMemoryObject(this.getClass().getName()+".map", this.map);
	}

	this.altKeys = (SortedMap[]) MemoryManager.getMemoryObject(this.getClass().getName()+".altkeys");
	if (this.altKeys == null) {
		if (getNumAltKeys() > 0) {
			altKeys = new SortedMap[getNumAltKeys()];
			for (int i=0; i<getNumAltKeys(); i++) {
				altKeys[i] = Collections.synchronizedSortedMap(new TreeMap());
			}
		} else {
			altKeys = null;
		}

		MemoryManager.putMemoryObject(this.getClass().getName()+".altkeys", this.altKeys);
	}

}
/**
 * Adds an object to the data set.  The object must not already exist in the data set (eg,
 * the primary key must not be present).
 * @param b com.amtrak.business.BusinessObject Object to be added
 */
public void add(BusinessObject b) throws DataAccessException {

	if (!isReadWrite()) {
		throw new DataAccessException(this.getClass().getName() + ": add() called for read only access model", DataAccessException.OPERATION_NOT_SUPPORTED);
	}

	addToMaps(b, 0);
	cacheChange(ADD, null, b);

}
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
public void add(java.util.ArrayList businessObjects) throws DataAccessException {
	
	if (!isReadWrite()) {
		throw new DataAccessException(this.getClass().getName() + ": add() called for read only access model", DataAccessException.OPERATION_NOT_SUPPORTED);
	}
	for (int i=0; i<businessObjects.size(); i++ ) {
		add((BusinessObject)businessObjects.get(i));
	}	
}
/**
 * Helper method to add the alternate key values for a business object to the
 * alternate key maps.
 * @param businessObject com.x.business.BusinessObject - the business object being added.
 * @exception com.amtrak.business.DataAccessException Thrown if the object exists.
 */
private void addAltKeys(BusinessObject businessObject) throws DataAccessException {
	
	if (altKeys != null){
		Comparable priKeyValue = getPrimaryKey(businessObject);
		for (int i=0; i<altKeys.length; i++) {
			AltKey altkey = new AltKey();
			altkey.priKeyValue = priKeyValue;
			altkey.altKeyValue = getKey(businessObject, i+1);
			if (altKeys[i].get(altkey)!=null) {
				throw new DataAccessException(businessObject.toString() + ":  alternate key already exists", DataAccessException.DUPLICATE_KEY);
			}
			altKeys[i].put(altkey, altkey.priKeyValue);
		}
	}
}
/**
 * Internal function - adds an object, setting the version number to the number pssed.
 * @param busObj com.amtrak.business.BusinessObject - object to be added.
 * @param version - version number to be set
 */
private void addToMaps(BusinessObject busObj, int version) throws DataAccessException {
	if (null != this.map.get(getPrimaryKey(busObj))) {
		throw new DataAccessException(busObj.toString() + ": object already exists");
	}


	BusinessObject newObject;
	try {	
		newObject = (BusinessObject) busObj.clone();
	}
	catch (Exception e) {
		logger.fatal("Software error: unable to clone BusinessObject " + busObj.getClass().getName(), e);
		return;
	}
	
	newObject.setVersion(version);
	busObj.setVersion(version);
	this.map.put(getPrimaryKey(busObj), newObject);
	addAltKeys(busObj);
}
/**
 * Caches changes to records so that the persistent data can be updated
 * at a later date.
 * 
 * @param changeType int
 * @param originalVersion com.amtrak.business.BusinessObject
 * @param newVersion com.amtrak.business.BusinessObject
 */
protected void cacheChange(int changeType, BusinessObject originalVersion, BusinessObject newVersion) {

	// nothing to do if we aren't tracking changes.
	if (!useCache) {
		return;
	}

	// lazy initializations
	if (this.cacheNew == null) {
		this.cacheNew = new TreeMap();
		this.cacheDeleted = new TreeMap();
		this.cacheUpdated = new TreeMap();
	}

	BusinessObject bothVersions[] = new BusinessObject[2];
	bothVersions[0] = originalVersion;
	bothVersions[1] = newVersion;
	
	Comparable pk;
	if (originalVersion != null) {
		pk = getPrimaryKey(originalVersion);
	} else {
		pk = getPrimaryKey(newVersion);
	}

	// delete all previous references
	BusinessObject cachedNew[] = (BusinessObject[]) this.cacheNew.remove(pk);
	BusinessObject cachedDelete[] = (BusinessObject[]) this.cacheDeleted.remove(pk);
	BusinessObject cachedUpdate[] = (BusinessObject[]) this.cacheUpdated.remove(pk);


	switch (changeType) {
		case ADD:
			// adding a deleted record - turns into an update
			// adding an updated record - error!
			// adding an already added record - error!
			// adding a new record - ok.
			if (cachedDelete!=null) {
				bothVersions[0]=cachedDelete[0];
				this.cacheUpdated.put(pk, bothVersions);
			} else if ((cachedUpdate!=null) || (cachedNew != null)) {
				throw new IllegalArgumentException(this.getClass().getName() + 
										".add() done on record already in cache");
			} else {
				this.cacheNew.put(pk, bothVersions);
			}
			break;

			
		case  UPDATE:
			// updating an added record - turns into an add
			// updating an deleted record - error!
			// updating an updated record - ok, preserve the original original version.
			if (cachedNew!=null) {
				bothVersions[0] = null;		// no previous version
				this.cacheNew.put(pk, bothVersions);
			} else if (cachedDelete!=null) {
				throw new IllegalArgumentException(this.getClass().getName() + 
										".update() done on deleted record");
			} else {
				if (cachedUpdate != null) {
					bothVersions[0] = cachedUpdate[0];
				}
				this.cacheUpdated.put(pk, bothVersions);
			}	
			break;
			
		case DELETE:
			// deleting an added record - turns into nothing.
			// deleting a deleted record - error!
			// deleting an updated record - ok, preserve the original original version
			if (cachedNew!=null) {
				break;		// nothing to do
			} else if (cachedDelete != null) {
				throw new IllegalArgumentException(this.getClass().getName() + 
										".delete() done on deleted record");
			}
			else if (cachedUpdate != null) {
				bothVersions[0] = cachedUpdate[0];
			}
			this.cacheDeleted.put(pk, bothVersions);
			break;
			
		default:
			throw new IllegalArgumentException(this.getClass().getName() +
				                               ": Illegal change type " + String.valueOf(changeType) + " passed");
	}
}
/**
 * Deletes an object from the collection.
 * @param b com.amtrak.business.BusinessObject - the object to be deleted.
 * @exception DataAccessException - thrown if an error occurs during the deletion.
 */
public void delete(BusinessObject b) throws DataAccessException {

	if (!isReadWrite()) {
		throw new DataAccessException(this.getClass().getName() + ": delete() called for read only access model", 
																		DataAccessException.OPERATION_NOT_SUPPORTED);
	}
	
	BusinessObject originalObject = (BusinessObject) this.map.get(getPrimaryKey(b));
	if (originalObject == null) {
		throw new DataAccessException(b.toString() + ": does not exist", DataAccessException.OBJECT_NOT_FOUND);
	}
	if (originalObject.getVersion()!=b.getVersion()) {
		throw new DataAccessException(b.toString() + ": may have been modified", DataAccessException.OBJECT_MODIFIED);
	}

	deleteFromMaps(originalObject);
	b.setVersion(0);
	cacheChange(DELETE, originalObject, null);
}
/**
 * Helper method to delete the alternate key values for a business object to the
 * alternate key maps.
 * @param businessObject com.amtrak.business.BusinessObject - the business object being deleted.
 */
private void deleteAltKeys(BusinessObject businessObject) {
	if (altKeys != null) {
		MemoryAccessModel.AltKey altkey = new MemoryAccessModel.AltKey();
		altkey.priKeyValue = getPrimaryKey(businessObject);
		for (int i=0; i<altKeys.length; i++) {
			altkey.altKeyValue = getKey(businessObject, i+1);	// altkeys start at 1.
			altKeys[i].remove(altkey);
		}
	}
}
			
/**
 * Deletes a business object from all of the internal tables.
 * @param b com.amtrak.business.BusinessObject
 */
protected void deleteFromMaps(BusinessObject b) throws DataAccessException {

	this.map.remove(getPrimaryKey(b));

	deleteAltKeys(b);

}
/**
 * Deletes the previous selected objects from the collection.
 *
 * @exception DataAccessException - thrown if an error occurs during the deletion.
 */
public void deleteSelected() throws DataAccessException {

	if (!isReadWrite()) {
		throw new DataAccessException(this.getClass().getName() + ": deleteSelect() called for read only access model", 
																		DataAccessException.OPERATION_NOT_SUPPORTED);
	}
	
	DataAccessIterator iterator = getSelected();
	while (iterator.hasNext()) {
		delete((BusinessObject) iterator.next());
	}
	
}
/**
 * Exports modified data from the in memory table to storage
 *
 * @param AccessModel persistentAccessModel - the access model for storing records
 *   in the persistent database.
 * @exception com.amtrak.accessmodel.DataAccessException Thrown if an error occurs during the
 *   export.  Note:  all changes will attempt to be done before the exception is thrown.
 */
public void exportModifiedData(AccessModel persistentAccessModel) throws DataAccessException {

	int numDeleteFailures = 0;
	int numUpdateFailures = 0;
	int numInsertFailures = 0;

	if (persistentAccessModel == null) {
		throw new DataAccessException(this.getClass().getName() + ".exportModifiedData() not supported",
			                 DataAccessException.OPERATION_NOT_SUPPORTED);
	}

	BusinessObject bothVersions[];
	Iterator iterator;
	
	// delete the deleted objects
	iterator = cacheDeleted.values().iterator();
	while (iterator.hasNext()) {
		bothVersions = (BusinessObject[]) iterator.next();
		try {
			persistentAccessModel.delete(bothVersions[0]);
		}
		catch (DataAccessException e) {
			numDeleteFailures++;
		}
	}

	// add the added objects
	iterator = cacheNew.values().iterator();
	while (iterator.hasNext()) {
		bothVersions = (BusinessObject[]) iterator.next();
		bothVersions[1].setVersion(0);
		try {
			persistentAccessModel.add(bothVersions[1]);
		}
		catch (DataAccessException e) {
			numInsertFailures++;
		}
	}

	// update the updated objects
	iterator = cacheUpdated.values().iterator();
	while (iterator.hasNext()) {
		bothVersions = (BusinessObject[]) iterator.next();
		bothVersions[1].setVersion(bothVersions[0].getVersion());
		try {
			persistentAccessModel.update(bothVersions[1]);
		}
		catch (DataAccessException e) {
			numUpdateFailures++;
		}
	}

	// throw an exception for any errors
	if ((numUpdateFailures != 0) || (numDeleteFailures != 0) || (numInsertFailures != 0)) {
		throw new DataAccessException(this.getClass().getName() + ".exportModifiedData() failed: " +
			String.valueOf(numUpdateFailures) + " update failures; " +
			String.valueOf(numDeleteFailures) + " delete failures; " +
			String.valueOf(numInsertFailures) + " insert failures",
			DataAccessException.BATCH_OPERATION_FAILED);
	}
	
}
/**
 * gets the number of data objects visited in the last visitSelected that failed (return false)
 * 
 * @return int - number of objects visited that returned false.  -1 if no visit was performed.
 */
public int getCountFailed() {
	if (selectionVisited) {
		return countFailed;
	} else {
		return -1;
	}
}
/**
 * Returns the number of selected items.
 * 
 * @return int
 */
public int getCountSelected() {

	if (iter!=null) {
		return iter.getCount();
	}

	return -1;
}
/**
 * Returns the number of data objects visited in the last visitSelected that succeeded (returned true)
 * 
 * @return int - number of objects visited that returned true.  -1 if no visit was performed.
 */
public int getCountSucceeded() {
	if (selectionVisited) {
		return countVisited - countFailed;
	} else {
		return -1;
	}
}
/**
 * Returns the number of data objects visited in the last visitSelected
 * 
 * @return int - number of objects visited.  -1 if no visit was performed.
 */
public int getCountVisited() {
	if (selectionVisited) {
		return countVisited;
	} else {
		return -1;
	}
}
/**
 * Abstract function that returns a comparable object to be used as
 * the primary or alternate key specified.
 *
 * This typically returns a GenericKey which is an extract of compariable
 * fields from the business object.
 *
 * @return java.lang.Comparable - the key.
 * @param b com.amtrak.business.BusinessObject. - the object to derive the key from.
 * @param keyNumber int - the number of the key.
 */
protected abstract Comparable getKey(BusinessObject b, int keyNumber);
/**
 * Abstract function returning the number of supported alternate keys.
 * @return int
 */
protected abstract int getNumAltKeys();
/**
 * Abstract function to get the primary key.
 * @return java.util.Comparator
 * @param o com.amtrak.business.BusinessObject
 */
public Comparable getPrimaryKey(BusinessObject o) {
	return getKey(o, 0);
}
/**
 * Gets an iterator for looping throw the selection of objects.
 * @return com.amtrak.business.DataAccessIterator
 * @exception DataAccessException - thrown if nothing has been previously selected.
 */
public DataAccessIterator getSelected() throws DataAccessException {


	if ((!this.selectionSet) || (this.iter==null)) {
		throw new DataAccessException(this.toString() + ": Nothing selected", DataAccessException.PARAMETER_ERROR);
	}

	selectionSet = false;
	return iter;
	
}
/**
 * Imports data into the collection from a persistent model.
 * 
 * @param am com.amtrak.accessmodel.AccessModel
 */
public void importPersistentData(AccessModel am) throws DataAccessException {

    if (isAlreadyImported()) {
        return;
    }

    long start = System.currentTimeMillis();
    int numLoaded = 0;

    setImported();

    if (!am.isSelected()) {
        am.selectAll();
    }

    DataAccessIterator iterator = am.getSelected();
    int numFailures = 0;
    BusinessObject b = null;
    while (iterator.hasNext()) {
        b = (BusinessObject) iterator.next();
        try {
            this.addToMaps(b, b.getVersion());
            numLoaded++;
        } catch (DataAccessException e) {
            numFailures++;
        }
    }

    if (numFailures != 0) {
        throw new DataAccessException(
            this.getClass().getName()
                + ".import() failed - "
                + String.valueOf(numFailures)
                + "objects not imported",
            DataAccessException.BATCH_OPERATION_FAILED);
    }

    if (numLoaded > 0) {
        String name = com.amtrak.util.StringUtil.shortClassName(b);
        if (logger.isInfoEnabled()) {
	        logger.info(
	            Integer.toString(numLoaded)
	                + " "
	                + name
	                + " records loaded into memory in "
	                + Long.toString(System.currentTimeMillis() - start)
	                + " milleseconds");
        }
    }

}
/**
 * Checks to see if a full data import has been done via the importPersistent() function.
 * 
 * @return boolean:  
 *    true - import completed
 *   false = import not done
 *       
 */
private synchronized boolean isAlreadyImported() {
	Boolean imported = (Boolean) MemoryManager.getMemoryObject(this.getClass().getName()+".flags");
	return (imported==null) ? false : imported.booleanValue();
}
/**
 * Abstract function specifying whether updating of records is allowed.
 * 
 * @return boolean - true, updating is allowed.
 */
public abstract boolean isReadWrite();
/**
 * Indicates whether a selection has been set & done.
 * 
 * @return boolean
 *    true - selection set
 *   false - selection is not set
 */
public boolean isSelected() {
	return (this.selectionSet);
}
/**
 * Compare two compariable objects, taking into acount that one or both may be null.
 * If both fields are null, returns equal.
 * If one object is null and the other is non-null, the null object is considered to be
 *  less than the non-null object (eg, nulls come first).
 * If both are not null, returns the result of a comparison.
 * Creation date: (11/6/2000 11:26:15 AM)
 * @return int - the results of the comparison.
 * @param c1 java.lang.Comparable first object to be compared
 * @param c2 java.lang.Comparable second object to be compared
 */
public static int nullCompareTo(Comparable c1, Comparable c2) {

	if ((c1==null) && (c2==null)) {
		return 0;
	} else if (c1==null) {
		return -1;
	} else if (c2==null) {
		return 1;
	} else {
		return c1.compareTo(c2);
	}
}
/**
 * Compares two values, ignoring nulls.
 *
 * If the text value is equal, it returns INCLUDE.  If the test
 * value is greater than the value being compared, it returns EXCLUDE.
 * If the test value is less than the value being compared, it returns
 * EXCLUDE_AND_STOP.
 *
 * @return int - whether or not to include the item.
 * @param testValue java.lang.Comparable - the test value.
 * @param value java.lang.Comparable - the item being checked.
 */
public static int nullFieldMatch(Comparable testValue, Comparable value) {
	if (testValue == null) {
		return Filter.INCLUDE;
	} else {
		int result = testValue.compareTo(value);
		if (result > 0) {
			return Filter.EXCLUDE;
		} else if (result < 0) {
			return Filter.EXCLUDE_AND_STOP;
		} else {
			return Filter.INCLUDE;
		}
	}

}
/**
 * Returns true if the primary key of the two business objects are identical.
 * 
 * @return boolean - true:  keys match.  false:  keys don't match or don't know.
 * @param obj1 com.amtrak.business.BusinessObject - first object to compare.
 * @param obj2 com.amtrak.business.BusinessObject - second object to compare.s
 */
public boolean samePrimaryKey(BusinessObject obj1, BusinessObject obj2) {
	Comparable key1 = getKey(obj1, 0);
	Comparable key2 = getKey(obj2, 0);

	if ((key1==null) || (key2==null)) {
		return false;
	}

	return key1.compareTo(key2)==0 ? true : false;
}
/**
 * Selects all of the records.
 * 
 */
public void selectAll() {
	setSelection(null, 0, null);
}
/**
 * Flags that the data has been imported.
 */
private synchronized void setImported() {
	MemoryManager.putMemoryObject(this.getClass().getName()+".flags", Boolean.TRUE);
}
/**
 * Insert the method's description here.
 * Creation date: (11/3/2000 5:18:56 PM)
 * @param start java.lang.Comparable
 * @param end java.lang.Comparable
 * @param key int
 * @param filter com.amtrak.business.Filter
 */
protected void setSelection(Comparable start,int key, Filter filter) {

	setSelection(start, key, filter, null);
	
}
/**
 * Insert the method's description here.
 * Creation date: (11/3/2000 5:18:56 PM)
 * @param start java.lang.Comparable
 * @param end java.lang.Comparable
 * @param key int
 * @param filter com.amtrak.business.Filter
 */
protected void setSelection(Comparable start,int key, Filter filter, Comparator comp) {

	selectionVisited = false;
	boolean altKeySelection = false;
	Map selection;
		
	if (key == 0) {
		// via primary key, start and end have primary key values
		altKeySelection = false;
		if (start!=null) {
			selection = this.map.tailMap(start);
		} else {
			selection = this.map;
		}
	} else {
		// via alternate key
		if (key > altKeys.length) {
			throw new IllegalArgumentException(this.getClass().getName() + ": Invalid alternate key value " + key);
		}

		altKeySelection = true;
		AltKey altKeyStart = new AltKey();
		altKeyStart.altKeyValue = start;
		altKeyStart.priKeyValue = null;

		
		if (start != null) {
			selection=altKeys[key-1].tailMap(altKeyStart);
		} else {
			selection=altKeys[key-1];
		}
			
	}

	if (!altKeySelection) {
		iter = new MemoryAccessIterator(this, selection.keySet(), filter, comp);
	} else  {
		iter = new MemoryAccessIterator(this, selection.values(), filter, comp);
	}

	selectionSet = true;


}
/**
 * Insert the method's description here.
 * Creation date: (11/03/2000 9:54:32 AM)
 * @param b com.amtrak.business.BusinessObject
 */
public synchronized void update(BusinessObject b) throws DataAccessException {

	if (!isReadWrite()) {
		throw new DataAccessException(this.getClass().getName() + ": update() called for read only access model",
																		 DataAccessException.OPERATION_NOT_SUPPORTED);
	}
	
	
	BusinessObject originalObject = (BusinessObject) this.map.get(getPrimaryKey(b));
	if (originalObject == null) {
		throw new DataAccessException(b.toString() + ": does not exist",
																		 DataAccessException.OBJECT_NOT_FOUND);
	}
	if (originalObject.getVersion()!=b.getVersion()) {
		throw new DataAccessException(b.toString() + ": may have been modified",
			                                                             DataAccessException.OBJECT_MODIFIED);
	}

	BusinessObject newObject;
	try {
		newObject = (BusinessObject)b.clone();
	}
	catch (Exception e) {
		logger.fatal("Software problem: Unable to clone " + b.getClass().getName(), e);
		System.exit(1);
		return;
	}
	
	b.setVersion(b.getVersion()+1);
	newObject.setVersion(b.getVersion());
	deleteFromMaps(originalObject);
	addToMaps(newObject, newObject.getVersion());

	cacheChange(UPDATE, originalObject, newObject);

}
/**
 * Method to be overriden by the specific data access model if the use of caching is to be disabled.
 * 
 * @return boolean
 *    true - caching should be used
 *   false - caching should be disabled
 */
protected boolean useCache() {
	return true;
}
/**
 * Visits every object in the collection with the passed visitor.
 *
 * @param Visitor theVistor - the vistor to be applied to each object.
 * @exception DataAccessException - thrown if an error occurs while accessing the objects.
 * @exception VisitException - thrown if an error occurs while visiting the object.
 */
public void visitSelected(Visitor c) throws DataAccessException,VisitException {
	countVisited = 0;
	countFailed = 0;
	selectionVisited = true;
	DataAccessIterator iterator = getSelected();
	while (iterator.hasNext()) {
		BusinessObject b = (BusinessObject) iterator.next();
		countVisited++;
		if (!b.visit(c)) {
			countFailed++;
		}
	}
}
}
