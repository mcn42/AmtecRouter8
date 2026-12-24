package com.amtrak.business;

/**
 * The Filter interface provides a mechanism for including / excluding records in a object set.  It
 * consists of one function, include, which returns an int specifying whether the object should be included
 * (Filter.INCLUDE), excluded (Filter.EXCLUDE), or excluded with no further object checking required 
 * (Filter.EXCLUDE_AND_STOP).
 * @author: John Hoffmann
 */
public interface Filter {
	int INCLUDE = 1;
	int EXCLUDE = 2;
	int EXCLUDE_AND_STOP = 3;

/**
 * Check the object to see if it should be included. 
 * @return int
 *    Filter.INCLUDE - include the record
 *    Filter.EXCLUDE - exclude the record
 *    Filter.EXCLUDE_AND_STOP - exclude the record and stop searching
 * @param b com.amtrak.business.BusinessObject - Object to be checked.
 */
int include(BusinessObject b);
}
