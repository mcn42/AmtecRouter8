/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.business;


import java.util.*;

import com.amtrak.accessmodel.*;
import org.apache.logging.log4j.*;

/**
 * Monitors a source of business object events for changes to business objects.  These
 * changes can be later automatically applyed to permanent storage.
 *
 * Implements the BusinessObjectEventListener interface.  To monitor change events on classses
 * that support business object listeners, register an implementation of this class on the
 * class (typically a BusinessObjectList) to be monitored.  When all changes to the list
 * have been applied, call the apply() method to update the appropriate access models.
 *
 * @author: John Hoffmann
 */
public class BusinessObjectChangeMonitor implements BusinessObjectEventListener {
	private ArrayList events = new ArrayList();
	private BusinessObjectEventAuditor auditor = null;
	private static Logger logger = LogManager.getLogger(BusinessObjectChangeMonitor.class.getName());
/**
 * BusinessObjectChangeMonitor constructor.
 */
public BusinessObjectChangeMonitor() {
	super();
}
/**
 * Applies the queued events to the access model for permanent storage.  Events
 * for business objects of type businessObjectClass will be applied.
 * 
 * @param accessModel com.amtrak.accessmodel.AccessModel
 * @param businessObjectClass java.lang.Class
 */
public boolean apply(AccessModel accessModel, Class businessObjectClass) {

	// loop through the queued events, looking for events for objects matching
	// the class parameter
	Iterator i = getEvents().iterator();
	while (i.hasNext()) {
		BusinessObjectEvent e = (BusinessObjectEvent) i.next();
		try {
			switch (e.getType()) {
				case BusinessObjectEvent.DELETE:
					// original version contains the object to be deleted
					if (businessObjectClass.isInstance(e.getOriginalVersion())) {
						accessModel.delete(e.getOriginalVersion());
						if (getAuditor() != null) {
							getAuditor().audit(e);
						}
					}
					break;
					
				case BusinessObjectEvent.UPDATE:
					// new version contains the object to be updated
					if (businessObjectClass.isInstance(e.getNewVersion())) {
						// check to see if this is a true update
						if (accessModel.samePrimaryKey(e.getNewVersion(), e.getOriginalVersion())) {
							accessModel.update(e.getNewVersion());
						} else {
							// not the same primary key, treat as a delete and an add
							accessModel.delete(e.getOriginalVersion());
							accessModel.add(e.getNewVersion());
						}
						if (getAuditor() != null) {
							getAuditor().audit(e);
						}
					}
					break;
					
				case BusinessObjectEvent.INSERT:
					if (businessObjectClass.isInstance(e.getNewVersion())) {
						accessModel.add(e.getNewVersion());
						getAuditor().audit(e);
					}
					break;
					
				default:
					break;
			}
		}
		catch (Exception exception) {
			switch (e.getType()) {
				case BusinessObjectEvent.DELETE:
					logger.error("Delete of " + e.getOriginalVersion().toString() + " failed", exception);
					break;
					
				case BusinessObjectEvent.UPDATE:
					logger.error("Update of " + e.getNewVersion().toString() + " failed: Original version " +
									e.getOriginalVersion().toString());
					break;
					
				case BusinessObjectEvent.INSERT:
					logger.error("Insert of " + e.getNewVersion().toString() + " failed", exception);
					break;
					
				default:
					break;
			}
			return false;
		}
	}
	return true;
}
/**
 * Processes a BusienssObjectEvent.
 *
 * This function just adds the event to the list of events to be processed.
 *
 * @param event com.amtrak.business.BusinessObjectEvent - the event to be processed.
 */
public void businessObjectChanged(BusinessObjectEvent event) {
	switch (event.getType()) {
		case BusinessObjectEvent.INSERT:
		case BusinessObjectEvent.DELETE:
		case BusinessObjectEvent.UPDATE:
			getEvents().add(event);
			break;
		default:
	}
}
/**
 * Gets the auditor for the changes.
 *
 * The auditor will write change information to the audit trail, allowing post-hoc analysis
 * of the changes.
 *
 * @return com.amtrak.business.BusinessObjectEventAuditor
 */
public BusinessObjectEventAuditor getAuditor() {
	return auditor;
}
/**
 * Get the list of events.
 * 
 * @return - the list of the events.
 */
protected ArrayList getEvents() {
	return events;
}
/**
 * Resets the monitored changes back to square one, essentially resetting
 * the lists of changes back to empty.
 * 
 */
public void reset() {
	getEvents().clear();	
}
/**
 * Sets the auditor.
 *
 * Sets an auditor for recording audit events for each update of the table
 * as it occurs.  If setAuditor() is not called, no auditing is done.
 *
 * @param newAuditor - the auditor.
 */
public void setAuditor(BusinessObjectEventAuditor newAuditor) {
	auditor = newAuditor;
}
}
