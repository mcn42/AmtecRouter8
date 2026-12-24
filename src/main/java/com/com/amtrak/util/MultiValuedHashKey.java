package com.amtrak.util;

import java.util.*;
/**
 * Creates a key suitable for use in hash tables from multiple
 * fields.
 *
 * @author: John Hoffmann
 */
public class MultiValuedHashKey {
	
	private java.util.List list = null;
/**
 * Creates a hash key value from 2 fields or objects.
 * @param key1 java.lang.Object - first field
 * @param key2 java.lang.Object - second field
 */
public MultiValuedHashKey(Object key1, Object key2) {

	list = new ArrayList(3);
	list.add(key1);
	list.add(key2);
		
}
/**
 * Creates a hash key value from 3 fields or objects.
 * @param key1 java.lang.Object - first field
 * @param key2 java.lang.Object - second field
 * @param key3 java.lang.Object - third field
 */
public MultiValuedHashKey(Object key1, Object key2, Object key3) {

	list = new ArrayList(3);
	list.add(key1);
	list.add(key2);
	list.add(key3);

		
}
/**
 * Creates a hash key value from 4 fields or objects.
 * @param key1 java.lang.Object - first field
 * @param key2 java.lang.Object - second field
 * @param key3 java.lang.Object - third field
 * @param key4 java.lang.Object - fourth field
 */
public MultiValuedHashKey(Object key1, Object key2, Object key3, Object key4) {

	list = new ArrayList(4);
	list.add(key1);
	list.add(key2);
	list.add(key3);
	list.add(key4);
		
}
/**
 * Creates a hash key value from a collection.
 * @param c - the collection of key values
 */
public MultiValuedHashKey(Collection c) {

	list = new ArrayList(Math.min(c.size(),1));
	list.addAll(c);
		
}
/**
 * Compares two objects for equality. Returns a boolean that indicates
 * whether this object is equivalent to the specified object. This method
 * is used when an object is stored in a hashtable.
 * @param obj the Object to compare with
 * @return true if these Objects are equal; false otherwise.
 * @see java.util.Hashtable
 */
public boolean equals(Object obj) {
	// Insert code to compare the receiver and obj here.
	// This implementation forwards the message to super.  You may replace or supplement this.
	// NOTE: obj might be an instance of any class
	if (!(obj instanceof MultiValuedHashKey)) {
		return false;
	}

	MultiValuedHashKey notThis = (MultiValuedHashKey)obj;
	if (notThis.getList().size()!=getList().size()) {
		return false;
	}
	
	Iterator thisIter = getList().iterator();
	Iterator notThisIter = notThis.getList().iterator();
	while (thisIter.hasNext()) {
		if (!thisIter.next().equals(notThisIter.next())) {
			return false;
		}
	}
	return true;
}
/**
 * Gets the list of involved fields
 * @return java.util.List
 */
private java.util.List getList() {
	return list;
}
/**
 * Generates a hash code for the receiver.
 * This method is supported primarily for
 * hash tables, such as those provided in java.util.
 * @return an integer hash code for the receiver
 * @see java.util.Hashtable
 */
public int hashCode() {
	// Insert code to generate a hash code for the receiver here.
	// This implementation forwards the message to super.  You may replace or supplement this.
	// NOTE: if two objects are equal (equals(Object) returns true) they must have the same hash code
	Iterator i = getList().iterator();
	int hashCode = 0;
	while (i.hasNext()) {
		hashCode += i.next().hashCode();
	}
		
	return hashCode;
}
/**
 * Insert the method's description here.
 * Creation date: (2/22/2002 8:06:02 AM)
 * @param newList java.util.List
 */
private void setList(java.util.List newList) {
	list = newList;
}
/**
 * Returns a String that represents the value of this object.
 * @return a string representation of the receiver
 */
public String toString() {
	// Insert code to print the receiver here.
	// This implementation forwards the message to super. You may replace or supplement this.
	return super.toString();
}
}
