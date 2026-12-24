/*
 * Created on Aug 20, 2003
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package com.amtrak.messagebean;

/**
 * @author jhoffmann
 *
 * Interface that factories to create IOStreamFormatters must implement.  Factories are
 * used, for example, when a single publish port can be connected to multiple times.  In that
 * case, the server manager must know how to create the appropriate connection.
 * 
 * There is only one method that must be created - getInstance(), which returns an instance of 
 * the appropriate stream formatter.
 * 
 */
public interface IOStreamFormatterFactory {
	
	/**
	 * Creates an instance of the appropriate IOStreamFormatter object.
	 * @return - the created instance.
	 */
	public IOStreamFormatter getInstance();
	
}
