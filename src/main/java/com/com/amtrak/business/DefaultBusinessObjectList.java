package com.amtrak.business;


import java.util.*;
/**
 * Default implementation of the BusinessObjectList.  Usuable by
 *   all classes, since the list of classes supported by the list
 *   (and the data in the list) is specified when the list is constructed.
 * @author: John Hoffmann
 */
public class DefaultBusinessObjectList extends BusinessObjectList {
	private java.lang.Class[] classes = null;
	private java.util.Iterator[] iters = null;
/**
 * Creates and fills a list, using the passed iterator.
 *
 * @param Iterator[] theIters - iterators allowing the list to be filled.
 */
public DefaultBusinessObjectList(Iterator theIters[]) {
	super();
	init(theIters, null);
}
/**
 * Creates and fills a list, using the passed iterator.
 *
 * @param Iterator theIters - an iterators allowing the list to be filled.
 * @param Class theClasses - the classes that are allowed in this list.
 */
public DefaultBusinessObjectList(Iterator theIters[], Class theClasses[]) {
	super();
	init(theIters, theClasses);
}
/**
 * Creates and fills a list, using the passed iterator.
 *
 * @param Iterator theIter - an iterator allowing the list to be filled.
 */
public DefaultBusinessObjectList(Iterator theIter) {
	super();
	Iterator[] iters = new Iterator[1];
	iters[0] = theIter;
	init(iters, null);
}
/**
 * Creates and fills a list, using the passed iterator.
 *
 * @param Iterator theIter - an iterator allowing the list to be filled.
 * @param Class[] theClasses - the class that are allowed in this list.
 */
public DefaultBusinessObjectList(Iterator theIter, Class[] theClasses) {
	super();
	Iterator[] iters = new Iterator[1];
	iters[0] = theIter;
	init(iters, theClasses);
}
/**
 * Creates and fills a list, using the passed iterator.
 *
 * @param Iterator theIter - an iterator allowing the list to be filled.
 * @param Class theClass - the class that is allowed in this list.
 */
public DefaultBusinessObjectList(Iterator theIter, Class theClass) {
	super();
	Iterator[] iters = new Iterator[1];
	iters[0] = theIter;
	Class classes[] = new Class[1];
	classes[0] = theClass;
	init(iters, classes);
}
/**
 * Checks the class of the passed object to insure that it is appropriate
 * for adding to the list.  If it is not, throws an ClassCastException.
 * @param obj java.lang.Object - the object to be checked
 * @throws ClassCastException - thrown if the object should not be added to the list.
 */
protected void checkClass(Object obj) throws ClassCastException {
	if (classes!=null) {
		for (int i=0; i<classes.length; i++) {
			if (classes[i].isInstance(obj)) {
				return;
			}
		}
		// if we got this far, we didn't find it
		throw new ClassCastException("Invalid class " + obj.getClass().getName());
	}
	return;
}
/**
 * Fills the passed ArrayList with data.  Derived classes should have a constructor
 * that takes the parameters for filling the list - this function will be called the
 * the first time list is referenced, and the first time after clear() is called.
 * @param theList java.util.ArrayList - the list to be filled.
 */
protected void fillList(java.util.ArrayList theList) {

	// second call, no iters associated.  
	if (iters==null) {
		throw new UnsupportedOperationException(this.getClass().getName() +
			                                    ".fillList() called twice");
	}

	// load all the objects that match the classes specified.
	for (int i=0; i<iters.length; i++) {
		while (iters[i].hasNext()) {
			Object o = iters[i].next();
			if (o instanceof BusinessObject) {
				try {
					checkClass(o);
					theList.add(o);
				}
				
				// just eat exceptions while loading.
				catch (ClassCastException e) {};
			}
		}
	}

	// flag that we have loaded the data
	iters = null;
}
/**
 * Initializes the classes
 * 
 * @param iter java.util.Iterator[]
 * @param classes java.lang.Class[]
 */
protected void init(Iterator iter[], Class[] classes) {
	this.iters = iter;
	this.classes = classes;
}
}
