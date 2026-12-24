package com.amtrak.business;

import java.util.*;
/**
 * Utility class that allows multiple objects implementing the Visitor interface to be
 * ganged together and applied as a group.
 *
 * There are three objects for how many objects in the group will be processed:
 *   - all,
 *   - until one returns false from the process method, or
 *   - until one returns true from the process method.
 *
 * Similarly, how the return value for the process() call is determined has the following
 * options:
 *   - always true.
 *   - always false.
 *   - logical AND of the return values from the individual process() calls.
 *   - logical OR of the return values from process() calls.
 *   - value returned by the last process() method call.
 *   - logical NOT of the value return by the last process() method call.
 * @author: TCP LLC
 */
public class CompositeVisitor implements Visitor {
	private ArrayList visitors = new ArrayList();
	
	public final static transient int PROCESS_UNTIL_TRUE = 0;
	public final static transient int PROCESS_UNTIL_FALSE = 1;
	public final static transient int PROCESS_ALL = 2;
	
	public final static transient int RETURN_ALWAYS_TRUE = 0;
	public final static transient int RETURN_ALWAYS_FALSE = 1;
	public final static transient int RETURN_LOGICAL_AND = 2;
	public final static transient int RETURN_LOGICAL_OR  = 3;
	public final static transient int RETURN_LAST = 4;
	public final static transient int RETURN_INVERSE_OF_LAST = 5;
	
	private int processTermination = PROCESS_ALL;
	public int ReturnProcessing = RETURN_LOGICAL_AND;
/**
 * CompositeCommandObject constructor.
 */
public CompositeVisitor() {
	super();
}
/**
 * Adds a visitor to the list of visitors that will be processed.
 * @param visitor - the visitor to add.
 */
public void addVisitor(Visitor visitor) {
	getVisitors().add(visitor);
}
/**
 * Returns how the processing of command objects by a single business object is terminated.  If
 *  PROCESS_ALL is specified, all command objects will be processed regardless of their return value.
 *  If PROCESS_UNTIL_TRUE, all commands up to the first one that returns true will be processed.  If
 *  PROCESS_UNTIL_FALSE, all commands up to the first one that returns false will be processed.  The
 *  default is "PROCESS_ALL".
 * 
 * @return int one of the CompositeCommandObject.PROCESS_xxx constants.
 */
public int getProcessTermination() {
	return processTermination;
}
/**
 * Returns how the return value is calculated from the returns of the individual command objects:
 *    RETURN_ALWAYS_TRUE - process() returns true;
 *    RETURN_ALWAYS_FALSE - process() returns FALSE;
 *    RETURN_LOGICAL_AND - process() returns the logical and of the return values of the individual command objects.
 *    RETURN_LOGICAL_OR - process() returns the logical or of the return values.
 *    RETURN_LAST - process() returns the value of return from the last command object processed.
 *    RETURN_INVERSE_OF LAST - process() returns the logical negation of the last return value.
 * RETURN_LOGICAL_AND is the default.
 *
 * @return int one of the RETURN_xxx values.
 */
public int getReturnProcessing() {
	return ReturnProcessing;
}
/**
 * Returns the list of visitors that will be processed.
 * 
 * @return java.util.ArrayList - a list of objects implementing the Visitor interface.
 */
public ArrayList getVisitors() {
	return visitors;
}
/**
 * Processes a visitable object (such as a business object).
 *
 * Each visitor in the list is called, until the termination condition is
 * reached.   The return from each process() method of each visitor is inspected
 * and used to keep track of the logical and, or, and last values.  Once
 * the visiting terminates, the appropriate value based upon the returnProcessing
 * field is sent back to the caller.
 *
 * @param b Visitable - a visitable object.
 * @return boolean - true, the visit succeeded, false, the visit failed.
 */
public boolean process(Visitable b) throws VisitException {
	boolean land = true;
	boolean lor = false;
	boolean last = true;
	boolean done = false;

	for (int i=0;i<getVisitors().size() && !done;i++) {
		boolean visitResult = b.visit((Visitor)getVisitors().get(i));
		land &= visitResult;
		lor |= visitResult;
		last = visitResult;

		switch (processTermination) {
			case PROCESS_ALL:
				break;
			case PROCESS_UNTIL_TRUE:
				done = visitResult;
				break;
			case PROCESS_UNTIL_FALSE:
				done = !visitResult;
				break;
			default:
				throw new IllegalArgumentException("Invalid value for processTermination: " + processTermination);
		}
	}

	switch (ReturnProcessing) {
		case RETURN_ALWAYS_FALSE:
			return false;
		case RETURN_ALWAYS_TRUE:
			return true;
		case RETURN_LOGICAL_AND:
			return land;
		case RETURN_LOGICAL_OR:
			return lor;
		case RETURN_LAST:
			return last;
		case RETURN_INVERSE_OF_LAST:
			return !last;
		default:
			throw new IllegalArgumentException("Invalid value of ReturnProcessing: " + ReturnProcessing);
	}
	

}
/**
 * Sets how the processing of command objects by a single business object is terminated.  If
 *  PROCESS_ALL is specified, all command objects will be processed regardless of their return value.
 *  If PROCESS_UNTIL_TRUE, all commands up to the first one that returns true will be processed.  If
 *  PROCESS_UNTIL_FALSE, all commands up to the first one that returns false will be processed.  The
 *  default is "PROCESS_ALL".
 * 
 * @param newProcessTermination int - one of the CompositeCommandObject.PROCESS_xxx constants.
 */
public void setProcessTermination(int newProcessTermination) {
	processTermination = newProcessTermination;
}
/**
 * Sets how the return value is calculated from the returns of the individual command objects:
 *    RETURN_ALWAYS_TRUE - process() returns true;
 *    RETURN_ALWAYS_FALSE - process() returns FALSE;
 *    RETURN_LOGICAL_AND - process() returns the logical and of the return values of the individual command objects.
 *    RETURN_LOGICAL_OR - process() returns the logical or of the return values.
 *    RETURN_LAST - process() returns the value of return from the last command object processed.
 *    RETURN_INVERSE_OF LAST - process() returns the logical negation of the last return value.
 * RETURN_LOGICAL_AND is the default.
 *
 * @param newReturnProcessing int - one of the RETURN_xxx values.
 */
public void setReturnProcessing(int newReturnProcessing) {
	ReturnProcessing = newReturnProcessing;
}
}
