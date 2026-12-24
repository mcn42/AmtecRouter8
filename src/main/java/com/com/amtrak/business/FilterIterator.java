package com.amtrak.business;

import java.util.*;
/**
 * An implementation of an iterator that allows an existing iterator to be
 * combined with a filter to only access records from the iterator that
 * pass the filter.
 *
 * @author: John Hoffmann
 */
public class FilterIterator implements Iterator {
	private Filter filter;
	private java.util.Iterator iterator;
	private java.lang.Object nextObject = null;
	private boolean allDone = false;
/**
 * FilterIterator constructor comment.
 */
private FilterIterator() {
	super();
}
/**
 * Constructor - takes an iterator and filter.  The resulting iterator (this)
 * will only return items from the iterator that the filter passes.
 *
 * @param theIterator java.util.Iterator - the iterator to use.
 * @param theFilter com.amtrak.business.Filter - the filter to use.
 */
public FilterIterator(Iterator theIterator, Filter theFilter) {
	super();
	filter = theFilter;
	iterator = theIterator;
}
/**
 * Gets the next object in the sequence.
 * @return java.lang.Object
 */
private Object getNextObject() {

	// if we don't have an existing next - get one.
	while ((nextObject==null) && !allDone) {
		if (!iterator.hasNext()) {
			allDone = true; 		// nothing left to get
		} else {
			BusinessObject b = (BusinessObject) iterator.next();
			switch (filter.include(b) ) {
				case Filter.INCLUDE:
					nextObject = b;
					break;
				case Filter.EXCLUDE:
					break;
				case Filter.EXCLUDE_AND_STOP:
					allDone = true;
					break;
				default:
					throw new IllegalArgumentException("Filter.include() returned an illegal value for " +
									filter.getClass().getName());
					
			}
		}
	}
			
			
	return nextObject;
}
	/**
	 * Returns <tt>true</tt> if the iteration has more elements. (In other
	 * words, returns <tt>true</tt> if <tt>next</tt> would return an element
	 * rather than throwing an exception.)
	 *
	 * @return <tt>true</tt> if the iterator has more elements.
	 */
public boolean hasNext() {
	return (getNextObject()!=null) && !allDone;
}
/**
 * Returns the next element in the interation.
 *
 * @returns the next element in the interation.
 * @exception NoSuchElementException iteration has no more elements.
 */
public Object next() {
	Object next = getNextObject();
	nextObject = null;
	return next;
}
	/**
	 * 
	 * Removes from the underlying collection the last element returned by the
	 * iterator (optional operation).  This method can be called only once per
	 * call to <tt>next</tt>.  The behavior of an iterator is unspecified if
	 * the underlying collection is modified while the iteration is in
	 * progress in any way other than by calling this method.
	 *
	 * @exception UnsupportedOperationException if the <tt>remove</tt>
	 *		  operation is not supported by this Iterator.
	 
	 * @exception IllegalStateException if the <tt>next</tt> method has not
	 *		  yet been called, or the <tt>remove</tt> method has already
	 *		  been called after the last call to the <tt>next</tt>
	 *		  method.
	 */
public void remove() {
	throw new UnsupportedOperationException();
}
}
