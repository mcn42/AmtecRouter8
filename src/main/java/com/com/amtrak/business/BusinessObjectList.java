package com.amtrak.business;

import java.util.*;

import com.amtrak.accessmodel.*;

/**
 * Represents a grouping of business objects by collecting them in
 * a specialized list (implementing java.util.List).  This grouping itself is
 * a business object, and can be used as such in events and the like.
 *
 * This base class extends the functionality of an array list of business objects by
 * providing business object event support, which allows classes to register for
 * changes to the list, a visit function (provided as part of the BusinessObject base
 * functionality), so that all objects in the list can be visited, and the ability
 * track a selected index, usefull in some UI situations.
 *
 * The list can be monitored for changes, using the BusinessObjectMonitor, and the
 * changes can later be applied to a persistant database.
 *
 * Classes extending this abstract class need to implement the checkClass method, which
 * checks to see if the based object is of the right type for storing in the list (note that
 * the list can support multiple types of business objects), and the fillList method for
 * loading the list.
 *
 * @author: John Hoffmann
 */
public abstract class BusinessObjectList extends BusinessObject implements List {
	private java.util.ArrayList zzobjects = null;
	private transient BusinessObjectEventSupport myListeners = new BusinessObjectEventSupport();
	private BusinessObjectChangeMonitor monitor = null;
	private final static long serialVersionUID = -8097919567176191197L;
	private transient int selectedIndex = -1;
/**
 * BusinessObjectGroup constructor comment.
 */
public BusinessObjectList() {
	super();
}
/**
 * Creates a group from an iterator
 * Creation date: (3/13/2001 1:02:14 PM)
 * @param iter java.util.Iterator
 */
public BusinessObjectList(Iterator iter) {

	super();

	zzobjects = new ArrayList();
	while (iter.hasNext()) {
		zzobjects.add(iter.next());
	}	

}
/**
 * Adds a BusinessObject to the list.
 * @param obj Object
 * @see java.util.list
 */
public void add(int index, Object obj) {
	if (!(obj instanceof BusinessObject)) {
		throw new ClassCastException("BusinessObjectList.add() - parameter must be of type BusinessObject");
	}
	checkClass(obj);

	if (getSelectedIndex()>=index) {
		setSelectedIndex(getSelectedIndex()+1);
	}
	getObjects().add(index, obj);
	fireAdded(obj);
}
/**
 * Adds a BusinessObject to the list.
 * @param obj com.x.business.BusinessObject
 */
public boolean add(Object obj) {
	if (!(obj instanceof BusinessObject)) {
		throw new ClassCastException("BusinessObjectList.add() - parameter must be of type BusinessObject");
	}
	checkClass(obj);
	
	boolean added = getObjects().add(obj);
	if (added) {
		fireAdded(obj);
	}
	return added;
}
/**
 * Adds a collection to the list.
 * 
 * @param index index at which to insert first element from the specified
 *	            collection.
 * @param c elements to be inserted into this list.
 * @return <tt>true</tt> if this list changed as a result of the call.
 */
public boolean addAll(int index, Collection c) {

	// make sure these are all business objects
	Iterator iter = c.iterator();
	while (iter.hasNext()) {
		Object obj = iter.next();
		if (!(obj instanceof BusinessObject)) {
			throw new ClassCastException("BusinessObjectList.addAll() - collection must be contain only BusinessObject");
		}
		checkClass(obj);
	}

	// add them
	boolean added = getObjects().addAll(index, c);

	if (getSelectedIndex()>=index) {
		setSelectedIndex(getSelectedIndex()+c.size());
	}

	// notify everyone
	if (added) {
		iter = c.iterator();
		while (iter.hasNext()) {
			fireAdded(iter.next());
		}
	}
	return added;
}
/**
 * Adds a collection to the list.
 * 
 * @param c elements to be inserted into this list.
 * @return <tt>true</tt> if this list changed as a result of the call.
 */
public boolean addAll(Collection c) {

	// make sure these are all business objects
	Iterator iter = c.iterator();
	while (iter.hasNext()) {
		Object obj = iter.next();
		if (!(obj instanceof BusinessObject)) {
			throw new ClassCastException("BusinessObjectList.addAll() - collection must be contain only BusinessObject");
		}
		checkClass(obj);
	}

	// add them
	boolean added = getObjects().addAll(c);

	// notify everyone
	if (added) {
		iter = c.iterator();
		while (iter.hasNext()) {
			fireAdded(iter.next());
		}
	}
	return added;
}
/**
 * Adds a business object event listener.
 * 
 * @param l com.x.business.BusinessObjectEventListener - the listener to add.
 */
public void addListener(BusinessObjectEventListener l) {

	getListeners().addBusinessObjectEventListener(l);	
}
/**
 * Applies the monitored changes to the access model.
 * 
 * @param accessModel com.x.accessmodel.AccessModel - the access model to be used
 * in applying the changes.
 * @param businessObjectClass java.lang.Class - the class of business objects to
 * be updated.
 */
public void applyChanges(AccessModel accessModel, Class businessObjectClass) {
	
	if (monitor!=null) {
		monitor.apply(accessModel, businessObjectClass);
	}	
}
/**
 * Checks the class of the passed object to insure that it is appropriate
 * for adding to the list.  If it is not, throws an ClassCastException.
 * @param obj java.lang.Object - the object to be checked
 * @throws ClassCastException - thrown if the object should not be added to the list.
 */
protected abstract void checkClass(Object obj) throws ClassCastException;
/**
 * Clear the list of elements
 * 
 */
public void clear() {
	for (int i=0; i<getObjects().size(); i++) {
		fireDeleted(getObjects().get(i));
	}
	getObjects().clear();
	setSelectedIndex(-1);

}
/**
 * clone() method for the group - allows the group to be copied.
 * @return java.lang.Object
 * @exception java.lang.CloneNotSupportedException The exception description.
 */
public Object clone() throws java.lang.CloneNotSupportedException {
	BusinessObjectList newGroup = (BusinessObjectList) super.clone();
	if (this.zzobjects == null) {
		newGroup.zzobjects = null;
	}
	else {
		newGroup.zzobjects = new ArrayList(this.zzobjects.size());
		for (int i=0; i<zzobjects.size(); i++) {
			BusinessObject o;
			try {
				o = (BusinessObject)this.zzobjects.get(i);
				newGroup.zzobjects.add(i, o.clone());
			}
			catch (Exception e) {
				// com.x.log.Log.error("Unable to clone " + this.zzobjects.get(i).getClass().getName(), e);
				newGroup.zzobjects.add(i, this.zzobjects.get(i));
			}
		}
	}

	newGroup.setSelectedIndex(getSelectedIndex());
	return newGroup;
}
/**
 * Checks to see if the object is contained in the list
 * 
 * @return boolean - true if it is contained in the list.
 * @param o java.lang.Object - Object to be checked.
 */
public boolean contains(Object o) {
	return getObjects().contains(o);
}
/**
 * Checks to see if the collection of objects are contained in this list
 * 
 * @return boolean - true - the list contains the collection
 * @param c java.util.Collection - the collection to be checked.
 */
public boolean containsAll(Collection c) {
	return getObjects().containsAll(c);
}
/**
 * Checks to see if two lists are equal
 * 
 * @return boolean
 * @param o java.lang.Object
 */
public boolean equals(Object o) {
	return getObjects().equals(o);
}
/**
 * Used to derive a business object from the objects stored in the list.
 *
 * The base implementation returns null if the passed object is null or not a business object.
 * Otherwise, the passed object is returned with the appropriate cast.
 *
 * Derived classes can override this function to allow the list to consist of objects (such as the key
 * to a business object in a persistent database) that is somehow used to generate a business object.
 * 
 * @return com.x.business.BusinessObject - the associated business object, or null if none.
 * @param o - the object to be translated.
 */
protected BusinessObject extractBusinessObject(Object o) {
	if (o==null) {
		return null;
	}
	
	if (BusinessObject.class.isInstance(o)) {
		return (BusinessObject)o;
	} 
	
	return null;
}
/**
 * Fills the passed ArrayList with data.  Derived classes should have a constructor
 * that takes the parameters for filling the list - this function will be called the
 * the first time list is referenced, and the first time after clear() is called.
 * @param theList java.util.ArrayList - the list to be filled.
 */
protected abstract void fillList(ArrayList theList);
/**
 * Fires a business object added event, based upon the object passed.
 * 
 * @param o java.lang.Object
 */
protected void fireAdded(Object o) {
	BusinessObject b = extractBusinessObject(o);
	
	fireEvent(new BusinessObjectEvent(this, null, b));	
}
/**
 * Fires a business object deleted event, based upon the object passed.
 * 
 * @param o java.lang.Object
 */
protected void fireDeleted(Object o) {
	BusinessObject b = extractBusinessObject(o);

	fireEvent(new BusinessObjectEvent(this, b, null));	
}
/**
 * Fires a business object event.
 * 
 * @param e com.x.business.BusinessObjectEvent
 */
protected void fireEvent(BusinessObjectEvent e) {

	getListeners().fireEvent(e);
	
}
/**
 * Fires a business object modified event, based upon the object passed.
 * 
 * @param o java.lang.Object
 */
protected void fireModified(Object oldVersion, Object newVersion) {
	BusinessObject oldVer = extractBusinessObject(oldVersion);

	BusinessObject newVer = extractBusinessObject(newVersion);

	fireEvent(new BusinessObjectEvent(this, oldVer, newVer));	
}
/**
 * Fires a business object selected event, based upon the event passed.
 * 
 * @param o java.lang.Object
 */
protected void fireSelected(Object o) {
	BusinessObject b = extractBusinessObject(o);
	fireEvent(new BusinessObjectEvent(this, b));	
}
/**
 * Gets the object at position i.
 * @return com.x.business.BusinessObject - the object.
 * @param i int - the index.
 */
public Object get(int i) {
	return getObjects().get(i);
}
/**
 * Gets the listener list, creating one if none exists.
 * 
 * @return javax.swing.event.BusinessObjectEventSupport
 */
private BusinessObjectEventSupport getListeners() {
	if (myListeners==null) {
		myListeners = new BusinessObjectEventSupport();
	}
	return myListeners;
}
/**
 * Gets the ArrayList containing the objects.  The first time this is called,
 * the list will be filled by a call to the fillList abstract method.
 * @return java.util.ArrayList
 */
protected ArrayList getObjects() {
	if (zzobjects==null) {
		zzobjects = new ArrayList();
		fillList(zzobjects);
	}
	return zzobjects;
}
/**
 * Gets the selected index, -1 if not selected.
 * @return int - the index of the selected item, -1 if no selection.
 */
public int getSelectedIndex() {
	return selectedIndex;
}
/**
 * Return the hash code.
 * 
 * @return int
 */
public int hashCode() {
	return getObjects().hashCode();
}
/**
 * Returns the index of the passed business object in the group.
 * @return int - the index of the object.  -1 if not found.
 * @param obj Object - the object to be checked
 */
public int indexOf(Object obj) {
	return getObjects().indexOf(obj);
}
/**
 * Returns true if there are no objects in the group.
 * 
 * @return boolean
 */
public boolean isEmpty() {
	return getObjects().isEmpty();
}
/**
 * Returns an iterator over the elements in the list in the proper sequence.
 * @return java.util.Iterator:  the iterator
 */
public Iterator iterator() {
	return new BusinessObjectListIterator(this, 0);
}
/**
 * Returns the index in this list of the last occurrence of the specified element, 
 * or -1 if this list does not contain this element. More formally, 
 * returns the highest index i such that (o==null ? get(i)==null : o.equals(get(i))), 
 * or -1 if there is no such index. 
 * @return int the index of the last occurrence of the element
 * @param o java.lang.Object the element to search for.
 */
public int lastIndexOf(Object o) {
	return getObjects().lastIndexOf(o);
}
/**
 * Returns a list iterator of the elements in this list (in proper sequence). 
 * @return java.util.ListIterator: a list iterator of the elements in this list 
 * (in proper sequence). 
 */
public ListIterator listIterator() {
	return new BusinessObjectListIterator(this, 0);
}
/**
 * Returns a list iterator of the elements in this list (in proper sequence), 
 * starting at the specified position in this list. The specified index 
 * indicates the first element that would be returned by an initial call to the 
 * nextElement method. An initial call to the previousElement method would 
 * return the element with the specified index minus one.
 *
 * @return java.util.ListIterator: a list iterator of the elements in this list 
 * (in proper sequence), starting at the specified position in this list.
 *
 * @param index int: index of first element to be returned from the list iterator 
 * (by a call to the next method).
 *
 * @throws : IndexOutOfBoundsException:
 *  if the index is out of range (index < 0 || index > size()). 
 */
public ListIterator listIterator(int index) {
	return new BusinessObjectListIterator(this, index);
}
/**
 * Monitors changes for later application to permanent storage.
 * 
 */
public void monitorChanges() {
	if (monitor==null) {
		monitor = new BusinessObjectChangeMonitor();
		this.addListener(monitor);
	}
	
}
/**
 * Forces the list to be populated.  The BusinessObjectList uses lazy
 *  instantiation of the list.  If cloning with a populated list is desired,
 *  for example, the application can call populate to insure the entire
 *  list is cloned.
 */
public void populate() {
	getObjects();
}
/**
 * Removes the element at the specified position in this list Shifts any subsequent 
 * elements to the left (subtracts one from their indices). Returns the element that 
 * was removed from the list.
 *
 * @return java.lang.Object: the element previously at the specified position
 * @param index int the index of the element to removed
 * @throws UnsupportedOperationException if the remove method is not supported 
 * by this list
 * @throws IndexOutOfBoundsException if the index is out of range 
 * (index < 0 || index >= size()). 
 */
public Object remove(int index) {
	Object o = getObjects().remove(index);
	if (getSelectedIndex()>=index) {
		setSelectedIndex(getSelectedIndex()-1);
	}
	fireDeleted(o);
	return o;
}
/**
 * Removes the first occurrence in this list of the specified element. If this list \
 * does not contain the element, it is unchanged. 
 * @return boolean true if this list contained the specified element
 * @param o java.lang.Object element to be removed from this list, if present
 */
public boolean remove(Object o) {
	int index = indexOf(o);
	if (index >= 0) {
		remove(index);
		return true;
	} else {
		return false;
	}
}
/**
 * Removes from this list all the elements that are contained in the specified collection
 *
 * @return boolean true if this list changed as a result of the call
 * @param c java.util.Collection collection that defines which elements will be removed from this list. 
 */
public boolean removeAll(Collection c) {

	boolean oneFound = false;
	Iterator iter = c.iterator();
	while (iter.hasNext()) {
		Object o = iter.next();
		int index = getObjects().indexOf(o);
		if (index >= 0) {
			oneFound = true;
			remove(index);
		}
	}
	return oneFound;
}
/**
 * Removes a business object event listener.
 * 
 * @param l com.x.business.BusinessObjectEventListener - the listener to remove.
 */
public void removeListener(BusinessObjectEventListener l) {
	getListeners().removeBusinessObjectEventListener(l);	
}
/**
 * Resets the list, refilling it and clearing any monitored changes.  No change
 * events are generated.
 * 
 */
public void reset() {
	reset(false);	
}
/**
 * Resets the model by re-filling the list of objects and clearing
 * any monitored modifications.
 * 
 * @param fireChanges boolean - if true, the reset will send BusinessObjectEvents
 *   for objects removed and added.  If false, no events are generated.
 */
private void reset(boolean fireChanges) {

	// remove the objects.
	if (fireChanges) {
		clear();   // this will fire the delete events.
	} else {
		getObjects().clear();	// this will not.
	}

	// remove the monitored changes
	if (monitor!=null) {
		monitor.reset();
	}

	// re-fill the list
	fillList(getObjects());

	// and notify, if needed
	if (fireChanges) {
		for (int i=0; i<getObjects().size(); i++) {
			fireAdded(getObjects().get(i));
		}
	}
		
}
/**
 * Resets the list, refilling it and clearing any monitored changes.  BusinessEvents
 * (deleted version) are generated for existing objects in the list that are removed, and
 * BusinessEvents (insert version) are generated for objects added to the list.
 * 
 */
public void resetAndNotify() {
	reset(true);	
}
/**
 * Not supported at this time.
 * @return boolean
 * @param c java.util.Collection
 */
public boolean retainAll(Collection c) {
	throw new UnsupportedOperationException("BusinessObjectList.retainAll() is not supported");
}
/**
 * Selects the business object at index and fires a selection
 * event.
 * @return com.x.business.BusinessObject - the selected object.
 * @param index int - the index to select.
 */
public BusinessObject select(int index) {
	setSelectedIndex(index);
	BusinessObject obj = (BusinessObject)getObjects().get(index);
	fireSelected(obj);
	return obj;
}
/**
 * Selects the passed object, firing a selection event.
 * @return com.x.business.BusinessObject - the selected obj (null if passed object
 *                                  is not in the group)
 * @param obj com.x.business.BusinessObject - the object to select.
 */
public BusinessObject select(BusinessObject obj) {
	int index = indexOf(obj);
	if (index >= 0) {
		return select(index);
	} else {
		fireSelected(null);
		return null;
	}
}
/**
 * Replaces the element at the specified position in this list with the 
 * specified element 
 * @return java.lang.Object the element previously at the specified position
 * @param index int - index of element to replace
 * @param element java.lang.Object - element to be stored at the specified position
 * @throws ClassCastException if the class of the specified element prevents 
 *    it from being added to this list. 
 * @throws IllegalArgumentException if some aspect of the specified element 
 *    prevents it from being added to this list. 
 * @throws IndexOutOfBoundsException if the index is out of range 
 */
public Object set(int index, Object element) {
	// check the elements class
	if (!(element instanceof BusinessObject)) {
		throw new ClassCastException("BusinessObjectList.set() - parameter must be of type BusinessObject");
	}
	checkClass(element);

	Object oldElement = getObjects().set(index, element);
	fireModified(oldElement, element);
	return oldElement;
}
/**
 * Sets the selected index.
 * @param newSelectedIndex int - the selected index.
 */
public void setSelectedIndex(int newSelectedIndex) {
	selectedIndex = newSelectedIndex;
}
/**
 * Return the size of the list
 * @return int the size.
 */
public int size() {
	return getObjects().size();
}
/**
 *
 * Returns a view of the portion of this list between the specified
 * <tt>fromIndex</tt>, inclusive, and <tt>toIndex</tt>, exclusive.  (If
 * <tt>fromIndex</tt> and <tt>toIndex</tt> are equal, the returned list is
 * empty.)  The returned list is backed by this list, so changes in the
 * returned list are reflected in this list, and vice-versa.  The returned
 * list supports all of the optional list operations supported by this
 * list.<p>
 *
 * This method eliminates the need for explicit range operations (of
 * the sort that commonly exist for arrays).   Any operation that expects
 * a list can be used as a range operation by passing a subList view
 * instead of a whole list.  For example, the following idiom
 * removes a range of elements from a list:
 * <pre>
 *	    list.subList(from, to).clear();
 * </pre>
 * 
 * Similar idioms may be constructed for <tt>indexOf</tt> and
 * <tt>lastIndexOf</tt>, and all of the algorithms in the
 * <tt>Collections</tt> class can be applied to a subList.<p>
 *
 * The semantics of this list returned by this method become undefined if
 * the backing list (i.e., this list) is <i>structurally modified</i> in
 * any way other than via the returned list.  (Structural modifications are
 * those that change the size of this list, or otherwise perturb it in such
 * a fashion that iterations in progress may yield incorrect results.)
 *
 * @param fromIndex low endpoint (inclusive) of the subList.
 * @param toKey high endpoint (exclusive) of the subList.
 * @return a view of the specified range within this list.
 * 
 * @throws IndexOutOfBoundsException for an illegal endpoint index value
 *     (fromIndex &lt; 0 || toIndex &gt; size || fromIndex &gt; toIndex).
 */
public List subList(int fromIndex, int toIndex) {
	return getObjects().subList(fromIndex, toIndex);
}
/**
 * Returns an array containing all of the elements in this list in proper
 * sequence.  Obeys the general contract of the
 * <tt>Collection.toArray</tt> method.
 *
 * @return an array containing all of the elements in this list in proper
 *	       sequence.
 * @see Arrays#asList(Object[])
 */
public Object[] toArray() {
	return getObjects().toArray();
}
/**
 * Returns an array containing all of the elements in this list in proper
 * sequence; the runtime type of the returned array is that of the
 * specified array.  Obeys the general contract of the
 * <tt>Collection.toArray(Object[])</tt> method.
 *
 * @param a the array into which the elements of this list are to
 *		be stored, if it is big enough; otherwise, a new array of the
 * 		same runtime type is allocated for this purpose.
 * @return  an array containing the elements of this list.
 * 
 * @throws ArrayStoreException if the runtime type of the specified array
 * 		  is not a supertype of the runtime type of every element in
 * 		  this list.
 */
public Object[] toArray(Object[] a) {
	return getObjects().toArray();
}
/**
 * Visits all of the objects in the group.
 * @param v com.x.business.Visitor - the visitor.
 */
public void visitAll(Visitor v) throws VisitException{

	for (int i=0; i<getObjects().size(); i++) {
		((BusinessObject)getObjects().get(i)).visit(v);
	}
}
}
