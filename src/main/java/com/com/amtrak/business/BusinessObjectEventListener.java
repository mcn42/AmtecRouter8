package com.amtrak.business;

/**
 * Interface for implementing listeners that monitor changes to business objects.
 * 
 * @author:  John Hoffmann
 */
public interface BusinessObjectEventListener extends java.util.EventListener {
/**
 * Processes a BusienssObjectEvent.
 *
 * @param event com.amtrak.business.BusinessObjectEvent - the event to be processed.
 */
void businessObjectChanged(BusinessObjectEvent event);
}
