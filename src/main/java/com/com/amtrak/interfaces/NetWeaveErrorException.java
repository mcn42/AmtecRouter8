package com.amtrak.interfaces;

/**
 * Insert the type's description here.
 * Creation date: (12/27/2001 10:59:08 AM)
 * @author: 
 */
public class NetWeaveErrorException extends Exception {
	public int lastError = 0;
public NetWeaveErrorException( int nwdsErrno ) {
	super( NetWeaveError.getNWDSErrnoText( nwdsErrno ) );
	lastError = nwdsErrno;
}
/**
 * Insert the method's description here.
 * Creation date: (12/27/2001 2:29:50 PM)
 * @return int
 */
public int getLastError() {
	return lastError;
}
}
