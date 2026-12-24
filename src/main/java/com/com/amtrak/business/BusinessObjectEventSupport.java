package com.amtrak.business;

import java.util.*;
import java.io.*;
import javax.swing.event.*;
/**
 * Maintains a list of business object event listeners.
 *
 * BusinessObjectEventSupport has methods for adding, removing, and finding business object event listeners;
 * as well as methods for clearing the entire list and sending an event to all listeners on the list.
 *
 * Typically, an instance of this class would be added as a private method to a class that needs to generate
 * business object events.  The containing class would then define public methods for adding, removing, and finding
 * listeners which delegate the functionality to the BusinessObjectEventSupport class.
 *
 */ 
public class BusinessObjectEventSupport implements Serializable {
	private EventListenerList listeners = new EventListenerList();
/**
 * Standard constructor
 */
public BusinessObjectEventSupport() {
	super();
}
/**
 * Add a class (implementing the BusinessObjectListener interface) to the list that
 * will be notified of events.
 *
 * @param l - the event listener.
 * @see com.amtrak.business.BusinessObjectListener
 */
public synchronized void addBusinessObjectEventListener(BusinessObjectEventListener l) {
	if (!findListener(l)) {
		listeners.add(BusinessObjectEventListener.class, l);
	}
}
/**
 * Clears all the listeners from the list.
 */
public void clear() {

	// loop until there is no more (in case we get some added while we are whacking others
	while (listeners.getListenerCount()>0) {
		Object[] list = listeners.getListenerList();
		for (int i=0;  i<list.length/2; i++) {
			listeners.remove((Class)list[i*2], (EventListener)list[(i*2)+1]);
		}
	}
}
/**
/**
 * Find a class (implementing the BusinessObjectListener interface) in the list that
 * will be notified of events.
 *
 * @param l - the event listener.
 * @see com.amtrak.business.BusinessObjectListener
 * @return boolean - true, the listener was found. 
 */
private boolean findListener(BusinessObjectEventListener l) {
	Object listenerArray[] = listeners.getListenerList();
	
	// each listener takes up 2 entries in the list - the first is the class, the second is the listener itself.
	for (int i=(listenerArray.length/2)-1; i>=0; i--) {
		if (listenerArray[i*2+1]==l) {
			return true;
		}
	}
	return false;
}
/**
 * Fire a BusinessObjectEvent to every listener on the list tath implements
 * the event listener interface.
 *
 * @param event - the event to be fired
 * @see com.amtrak.business.BusinessObjectEvent
 * @see com.amtrak.business.BusinessObjectEventListener
 */
public void fireEvent(BusinessObjectEvent event) {

	Object listenerArray[] = listeners.getListenerList();
	
	// each listener takes up 2 entries in the list - the first is the class, the second is the listener itself.
	for (int i=(listenerArray.length/2)-1; i>=0; i--) {
		if (listenerArray[i*2]==BusinessObjectEventListener.class) {
			((BusinessObjectEventListener)listenerArray[i*2+1]).businessObjectChanged(event);
		}
	}
		
}
/**
 * Remove a class (implementing the BusinessObjectListener interface) from the list that
 * will be notified of events.
 *
 * @param l - the event listener.
 * @see com.amtrak.business.BusinessObjectListener
 */
public synchronized void removeBusinessObjectEventListener(BusinessObjectEventListener l) {
	listeners.remove(BusinessObjectEventListener.class, l);
}
}
