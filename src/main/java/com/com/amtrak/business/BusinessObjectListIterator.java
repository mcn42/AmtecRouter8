package com.amtrak.business;

import java.util.*;
/**
 * Iterator to go along with the BusinessObjectList.
 * @author: John Hoffmann.
 */
public class BusinessObjectListIterator implements ListIterator {
	private ListIterator myIter = null;
	private BusinessObjectList myList = null;
	private Object currentObject;
/**
 * constructor for the iterator.
 * @param theList com.x.business.BusinessObjectList - the list this iterator is for
 * @param index int - the first object in the list to be iteratored.
 */
protected BusinessObjectListIterator(BusinessObjectList theList, int index) {
	myList = theList;
	myIter = theList.getObjects().listIterator(index);
	currentObject = null;
}
/**
 * Inserts the specified element into the list (optional operation).  The
 * element is inserted immediately before the next element that would be
 * returned by <tt>next</tt>, if any, and after the next element that
 * would be returned by <tt>previous</tt>, if any.  (If the list contains
 * no elements, the new element becomes the sole element on the list.)
 * The new element is inserted before the implicit cursor: a subsequent
 * call to <tt>next</tt> would be unaffected, and a subsequent call to
 * <tt>previous</tt> would return the new element.  (This call increases
 * by one the value that would be returned by a call to <tt>nextIndex</tt>
 * or <tt>previousIndex</tt>.)
 *
 * @exception UnsupportedOperationException if the <tt>add</tt> method is
 * 		  not supported by this list iterator.
 * 
 * @exception ClassCastException if the class of the specified element
 * 		  prevents it from being added to this Set.
 * 
 * @exception IllegalArgumentException if some aspect of this element
 *            prevents it from being added to this Collection.
 */
public void add(Object o) {
	myIter.add(o);
	myList.fireAdded(o);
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
	if (!(obj instanceof BusinessObjectListIterator)) {
		return false;
	}
	return myIter.equals(obj);
}
/**
 * Returns <tt>true</tt> if the iteration has more elements. (In other
 * words, returns <tt>true</tt> if <tt>next</tt> would return an element
 * rather than throwing an exception.)
 *
 * @return <tt>true</tt> if the iterator has more elements.
 */
public boolean hasNext() {
	return myIter.hasNext();
}
/**
 * Returns <tt>true</tt> if this list iterator has more elements when
 * traversing the list in the reverse direction.  (In other words, returns
 * <tt>true</tt> if <tt>previous</tt> would return an element rather than
 * throwing an exception.)
 *
 * @return <tt>true</tt> if the list iterator has more elements when
 *	       traversing the list in the reverse direction.
 */
public boolean hasPrevious() {
	return myIter.hasPrevious();
}
/**
 * Returns the next element in the interation.
 *
 * @returns the next element in the interation.
 * @exception NoSuchElementException iteration has no more elements.
 */
public Object next() {
	currentObject = myIter.next();
	return currentObject;
}
/**
 * Returns the index of the element that would be returned by a subsequent
 * call to <tt>next</tt>. (Returns list size if the list iterator is at the
 * end of the list.)
 *
 * @return the index of the element that would be returned by a subsequent
 * 	       call to <tt>next</tt>, or list size if list iterator is at end
 *	       of list. 
 */
public int nextIndex() {
	return myIter.nextIndex();
}
/**
 * Returns the previous element in the list.  This method may be called
 * repeatedly to iterate through the list backwards, or intermixed with
 * calls to <tt>next</tt> to go back and forth.  (Note that alternating
 * calls to <tt>next</tt> and <tt>previous</tt> will return the same
 * element repeatedly.)
 *
 * @return the previous element in the list.
 * 
 * @exception NoSuchElementException if the iteration has no previous
 *            element.
 */
public Object previous() {
	currentObject = myIter.previous();
	return currentObject;
}
/**
 * Returns the index of the element that would be returned by a subsequent
 * call to <tt>previous</tt>. (Returns -1 if the list iterator is at the
 * beginning of the list.)
 *
 * @return the index of the element that would be returned by a subsequent
 * 	       call to <tt>previous</tt>, or -1 if list iterator is at
 *	       beginning of list.
 */
public int previousIndex() {
	return myIter.previousIndex();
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
	myIter.remove();
	myList.fireDeleted(currentObject);
}
/**
 * Replaces the last element returned by <tt>next</tt> or
 * <tt>previous</tt> with the specified element (optional operation).
 * This call can be made only if neither <tt>ListIterator.remove</tt> nor
 * <tt>ListIterator.add</tt> have been called after the last call to
 * <tt>next</tt> or <tt>previous</tt>.
 *
 * @exception UnsupportedOperationException if the <tt>set</tt> operation
 * 		  is not supported by this list iterator.
 * @exception ClassCastException if the class of the specified element
 * 		  prevents it from being added to this list.
 * @exception IllegalArgumentException if some aspect of the specified
 *		  element prevents it from being added to this list.
 * @exception IllegalStateException if neither <tt>next</tt> nor
 *	          <tt>previous</tt> have been called, or <tt>remove</tt> or
 *		  <tt>add</tt> have been called after the last call to
 * 		  <tt>next</tt> or <tt>previous</tt>.
 */
public void set(Object o) {
	myIter.set(o);
	myList.fireModified(currentObject, o);	
}
}
