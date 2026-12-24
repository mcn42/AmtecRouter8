/*****
 *  01/11/2022 BB  UN-2495 update to log4j2
 ****/
package com.amtrak.accessmodel;

import java.util.*;
import com.amtrak.business.*;
import org.apache.logging.log4j.*;

/**
 * Implementation of the DataAccessIterator for Memory Access Models.
 *
 * The iterator is constructed with a pre-selected collection of primary keys
 * to be (possibly) included.  During the construction, the collection is
 * iterated, the corresponding business object retreived from the memory access
 * model, checked against an optional filter, and, if it is to be included, added
 * to a ArrayList.  The list is then (optionally) sorted, and an iterator of the
 * array list is used to implement the hasNext() and next() methods.
 *
 * The method remove() is not supported and throws an nsupportedOperationException
 * if invoked.
 *
 * @author: Trilobyte Consulting Partners, LLC
 *
 * Copyright (c) 2000, 2001, 2002.
 */
public class MemoryAccessIterator implements DataAccessIterator {

	ArrayList businessObjects;
	Iterator businessObjectsIterator;

	protected static Logger logger = LogManager.getLogger(MemoryAccessIterator.class.getName());
/**
 * MemoryAccessIterator constructor
 *
 * Constructs an iterator for business objects specified by the collection of primary keys
 * passed in pkCollection.  The objects will checked against the passed filter (if not null),
 * and will be included in the iteration if either filter is null or filter returns INCLUDE.
 *
 * The objects are not sorted and remain in primary key order.
 *
 * @param MemoryAccessModel model - the model containing the objects.
 * @param Collection pkCollection - a collection of primary keys for business objects to be included.
 * @param Filter filter - a filter.  If not null, the business objects specified by pkCollection
 *    will be checked against the filter prior to being included.
 */
public MemoryAccessIterator(MemoryAccessModel model, Collection pkCollection, Filter filter) {
	super();
	initialize(model, pkCollection, filter, null);
}
/**
 * Constructs an iterator for business objects specified by the collection of primary keys
 * passed in pkCollection.  The objects will checked against the passed filter (if not null),
 * and will be included in the iteration if either filter is null or filter returns INCLUDE.
 *
 * The objects are sorted based upon the order specified by the Comparator "comp".
 *
 * @param MemoryAccessModel model - the model containing the objects.
 * @param Collection pkCollection - a collection of primary keys for business objects to be included.
 * @param Filter filter - a filter.  If not null, the business objects specified by pkCollection
 *    will be checked against the filter prior to being included.
 * @param Comparator comp - If not null, the business objects will be sorted into the order specified
 *  by the comparator.  If null, the business objects are not sorted.
 */
public MemoryAccessIterator(MemoryAccessModel model, Collection pkCollection, Filter filter,
	                        Comparator comp) {
	super();
	initialize(model, pkCollection, filter, comp);
	
}
/**
 * Returns the number of records int the selection
 * 
 * @return int - number of records in the selection
 */
protected int getCount() {
	return businessObjects.size();
}
/**
 * Returns true if there is more data.
 *
 * Implementation of Iterator.hasNext().
 */
public boolean hasNext() {
	return businessObjectsIterator.hasNext();
}
/**
 * MemoryAccessIterator initialization.
 */
private void initialize(MemoryAccessModel model, Collection pkCollection, Filter filter,
	                        Comparator comp) {

	this.businessObjects = new ArrayList(50);
	Iterator iter = pkCollection.iterator();
	boolean done = false;
	
	while (!done && iter.hasNext()) {
		Comparable priKey = (Comparable) iter.next();		
		BusinessObject b = (BusinessObject)model.map.get(priKey);
		
		// see if we filter this
		if ((b!=null) && filter!=null) {
			int action = filter.include(b);
			switch (action) {
				case Filter.INCLUDE:
					try {
						businessObjects.add(b);
					}
					catch (Exception e) {
						logger.fatal("Software problem:  unable to clone " + b.getClass().getName(), e);
						done = true;
					}
					break;
				case Filter.EXCLUDE:
					break;
				case Filter.EXCLUDE_AND_STOP:
					done = true;
					break;
				default:
					logger.fatal("Software problem: Filter " + filter.getClass().getName() + 
								".include() returned an invalid value " + action);
			}
		} else if (b!=null) {
			try {
				businessObjects.add(b);
			}
			catch (Exception e) {
				logger.fatal("Software problem:  unable to clone " + b.getClass().getName(), e);
				done = true;
			}
		}
	}

	if (comp!=null) {
		Collections.sort(businessObjects, comp);
	}
	
	businessObjectsIterator = businessObjects.iterator();
}
/**
 *Implementation of the Iterator.next() method.
 */
public Object next() {
	BusinessObject b = (BusinessObject) businessObjectsIterator.next();
	return b.cloneNoException();
}
/**
 * Implementation of the Iterator.remove() function.
 *
 * remove() is not supported and will throw an exception.
 */
public void remove() {
	throw new UnsupportedOperationException("MemoryAccessIterator.remove() not supported");
}
}
