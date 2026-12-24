package com.amtrak.business;

/**
 * Interface used for any class that can audit a business object event.
 *
 * @author: Trilobyte Consulting Partners, LCC.
 */
public interface BusinessObjectEventAuditor {
/**
 * This method should log the details of the business object
 * event to the audit trail.
 *
 * Note that the event includes the type (UPDATE, DELETE, and INSERT),
 * as well as before and after versions of the business object being
 * changed.
 *
 * @param e com.amtrak.business.BusinessObjectEvent
 */
void audit(BusinessObjectEvent e);
}
