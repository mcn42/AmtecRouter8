/*****
 *  01/11/2022 BB  UN-2495 update to log4j2
 ****/
package com.amtrak.accessmodel;

import com.amtrak.business.*;
import org.apache.logging.log4j.*;
/**
 * Implementation of the DataAccessIterator interface.
 *
 * Iterator for SQLAccessModels to allow access to selected objects.  The
 * iterator essentially reads and converts each record in the result set
 * from a previous SQL query, optionally checks it against a filter to see
 * if it should be included, and returns it to the application in the next()
 * method call.
 *
 * @see java.util.Iterator
 *
 * @author: John Hoffmann
 */
public class SQLDataAccessIterator implements DataAccessIterator {
	private SQLAccessModel SQLAccessModel = null;
	private BusinessObject nextBusinessObject = null;
	private Filter filter = null;
	private boolean endOfData = false;

	protected static Logger logger = LogManager.getLogger(SQLDataAccessIterator.class.getName());
/**
 * Constructor specifying only an SQL Model, which will have a result set
 * associated with it.
 *
 * No post-filtering is done.
 */
protected SQLDataAccessIterator(SQLAccessModel SQLAccessModel) {
	super();
	this.SQLAccessModel = SQLAccessModel;

}
/**
 * Constructor specifying both the model and a filter.
 *
 * Each record in the result set associated with the model will be converted to
 * a business object  and checked against the passed filter to see if it should
 * be included.
 */
protected SQLDataAccessIterator(SQLAccessModel theSQLAccessModel, Filter theFilter) {
	super();
	this.SQLAccessModel = theSQLAccessModel;
	this.filter = theFilter;

}
/**
 * Reads the next applicable record, returning true if one exists, false otherwise
 */
private boolean getNext() {

	// if one has already been gotten, then return true.
	if (nextBusinessObject!=null)
		return true;
	else {
		// read until we reach the end of the dataset.
		while (!endOfData) {				
			try {
				if (SQLAccessModel.getResultSet().next()) {
					BusinessObject b = SQLAccessModel.convertCurrentRecord(SQLAccessModel.getResultSet());
					if (b!=null) {
						// got something - run it pass the filter
						int result = Filter.INCLUDE;
						if (filter != null) {
							result = filter.include(b);
						}
						switch (result) {
							case Filter.INCLUDE:
								nextBusinessObject = b;
								return true;
							case Filter.EXCLUDE:
								break;
							case Filter.EXCLUDE_AND_STOP:
								endOfData=true;
								break;
							default:
								endOfData=true;
								throw new IllegalArgumentException("Return value " 
									                               + result
									 							   +  " is invalid for Filter.include() from "
									                               + filter.getClass().getName());
						}
					}
				} else {
					// no more SQL data.
					endOfData = true;
				}
			}	// try
			
			catch (java.sql.SQLException e) {
				logger.error("Software error:  unable to read next item due to database access error", e);
				endOfData = true;
			}
		}
	}

	return false;

}
/**
 * iterator.hasNext() implementation - returns true if there is at least one more
 * record in the iteration.
 *
 * @return boolean - true - there is a record.
 *                   false - there is no record.
 */
public boolean hasNext() {

	return getNext();

}
/**
 * Implentation of Iterator.next() function - get the next element
 *
 * @return Object - the next object.
 */
public Object next() {
	// get the next record
	if (getNext()) {
		BusinessObject myBusinessObject = nextBusinessObject;
		nextBusinessObject = null;
		return myBusinessObject;
	} else {
		return null;
	}

}
/**
 * Implementation of the remove function.
 *
 * Not supported - throws an UnsupportedOperationException
 */
public void remove() {
	throw new UnsupportedOperationException("SQLDataAccessIterator.remove() not supported");
}
}
