package com.amtrak.business;

/**
 * Indicates that object can be visited by Visitors.  Visitable classes
 * must implement one method:  visit.
 *
 * @author: Trilobyte Consulting Partners, Inc.
 */
public interface Visitable {
/**
 * Part of the vistor design pattern - this method is called on the visitee to allow the
 * visitor to do it's work.  This method, in turn, should invoke the
 * visitor's "process()" method.
 * The typical inplementation of this function is:
 *    boolean vist(Visitor v) ... { return v.process(this));
 * @return boolean - true if the processing was successful, false otherwise.
 * @param command - the vistor.
 * @exception com.amtrak.business.VisitException The exception description - thrown if the visitor
 *   encounters a fatal error.
 */
boolean visit(Visitor command) throws VisitException;
}
