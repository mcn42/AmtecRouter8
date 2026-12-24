package com.amtrak.business;

/**
 * Part of the visitor design pattern.
 *
 * Classes that implement this interface can function as visitors - that
 * is, they have a standard method for processing classes. 
 */
public interface Visitor {
/**
 * Processes the business object, in some abstract manner or other.
 * @param obj com.x.business.BusinessObject
 */
public boolean process(Visitable obj) throws VisitException;
}
