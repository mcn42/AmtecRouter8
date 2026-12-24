package com.amtrak.messagebean.beans;

import java.util.*;
/**
 * Filter that matches XML beans against specific class types.  The
 * filter will pass if the bean in the matches implements one of the
 * specified classes.
 *
 * @author: John Hoffmann
 */
public class ClassFilter extends com.amtrak.messagebean.AbstractMessageFilter {
	private List classes = new ArrayList();
/**
 * ClassFilter constructor comment.
 */
public ClassFilter() {
	super();
}
/**
 * Adds an array of classes to check.
 *
 * @param c java.lang.Class[] - the classes to check
 */
public ClassFilter(Class[] c) {
	super();
	setClasses(c);
}
/**
 * Constructor, specifying a class to check.
 * @param c java.lang.Class - the class to check
 */
public ClassFilter(Class c) {
	super();
	setClass(c);
}
/**
 * Constructor, specifying two class to check.  Note that
 * JAXB typically can be either an xxx interface, or an xxxType interface.
 * @param c1 java.lang.Class - the first class to check
 * @param c2 java.lang.Class - the second class to check.
 */
public ClassFilter(Class c1, Class c2) {
	super();
	setClass(c1);
	addClass(c2);
}
/**
 * Insert the method's description here.
 * Creation date: (4/1/2003 12:55:12 PM)
 * @param c java.lang.Class
 */
public synchronized void addClass(Class c) {
	classes.add(c);
}
/**
 * Append to the list of classes we check
 *
 * @param c java.lang.Class[]
 */
public synchronized void addClasses(Class[] c) {

	classes.add(c);
	
}
/**
 * Get the list of classes we match against.
 * @return java.lang.Class[]
 */
public synchronized java.lang.Class[] getClasses() {

	Class[] c = new Class[classes.size()];
	for (int i=0; i<classes.size(); i++) {
		c[i] = (Class) classes.get(i);
	}
	return c;
}
/**
 * Determines whether the message should be passed on the chain, or skipped.  Derived
 * classes should return true if the message should be passed on (not be filtered), or
 * false if the message should be filtered.
 *
 * @return boolean - if true, the message will be passed on for processing. If false,
 *    the message will be dropped in the bit bucket.
 *
 * @param message com.amtrak.messageevent.MessageEvent - the message under examination.
 */
public boolean passesFilter(com.amtrak.messageevent.MessageEvent message) {

	// first, see if there are contents to check ...
	Object xml = null;
	try {
		xml = message.getContents();
	} catch (Exception e) {};
	if (xml==null) {
		if (getLogger().isDebugEnabled()) {
			getLogger().debug(this.getClass().getName() + ": failed - no data passed");
		}
		return false;
	}

	// next, check against our list of classes	
	Class[] c = getClasses();

	if (c.length==0) {
		if (getLogger().isDebugEnabled()) {
			getLogger().debug(this.getClass().getName() + ": passed - no classes to check");
		}
		return true;
	}

	for (int i=0; i<c.length;i++) {
		if (c[i].isInstance(xml)) {
			if (getLogger().isDebugEnabled()) {
				getLogger().debug(this.getClass().getName() + ": passed - " +
					xml.getClass().getName() + " is instance of " +
					c[i].getName());
			}
			return true;
		}
	}

	if (getLogger().isDebugEnabled()) {
		getLogger().debug(this.getClass().getName() + ": failed - " +
			xml.getClass().getName() + " is not an instance of any checked classes");
	}
	return false;
}
/**
 * Sets the list of classes to check (single class)
 *
 * @param newClass java.lang.Class
 */
public synchronized void setClass(java.lang.Class newClass) {

	classes.clear();
	classes.add(newClass);
	
}
/**
 * Sets the list of classes to check.
 *
 * @param newClasses java.lang.Class[]
 */
public synchronized void setClasses(java.lang.Class[] newClasses) {

	classes.clear();
	classes.add(newClasses);
	
}
}
