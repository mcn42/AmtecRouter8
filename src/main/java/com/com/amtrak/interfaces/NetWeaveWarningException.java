package com.amtrak.interfaces;

/**
 * Insert the type's description here.
 * Creation date: (12/27/2001 10:59:08 AM)
 * @author: 
 */
public class NetWeaveWarningException extends Exception {
	public int lastError = 0;
/**
 * Insert the method's description here.
 * Creation date: (12/27/2001 2:40:00 PM)
 * @param nwdsErrno int
 */
public NetWeaveWarningException(int nwdsErrno) {
	super( NetWeaveError.getNWDSErrnoText( nwdsErrno ) );
	lastError = nwdsErrno;
}
/**
 * Insert the method's description here.
 * Creation date: (12/27/2001 2:41:37 PM)
 */
public int getLastError() {
	return lastError;
}
}
