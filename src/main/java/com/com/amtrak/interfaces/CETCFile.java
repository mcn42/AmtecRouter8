package com.amtrak.interfaces;

import java.io.*;
/**
 * Provides the interface to a CETC file.  
 * Creation date: (10/21/2002 2:32:04 PM)
 * @author: 
 */
public abstract class CETCFile extends AbstractCETCInputFile {

	public static transient final int TX_TYPE_FILE_OPEN = 300;
	public static transient final int TX_TYPE_FILE_CLOSE = 301;
	public static transient final int TX_TYPE_FILE_READ = 302;
	public static transient final int TX_TYPE_FILE_WRITE = 303;
	public static transient final int TX_TYPE_FILE_UPDATE = 304;
	public static transient final int TX_TYPE_FILE_DELETE = 305;
	public static transient final int TX_TYPE_FILE_POSITION = 307;
	
	// FIFO_FILE_POSITION options
	public static final int FILE_START_OF_FILE = 0;
	private boolean registered = false;
	private CETCFileRegister fileRegister = null;

/**
 * Insert the method's description here.
 * Creation date: (10/21/2002 4:52:30 PM)
 */
public CETCFile() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (10/21/2002 4:52:30 PM)
 * @param filename java.lang.String Name of file as it is known on the host.
 * @param channel com.amtrak.interfaces.CETCChannel An open CETC Channel.
 */
public CETCFile(String filename, com.amtrak.config.CETCConfiguration config) {
	super(filename, config);
}
/**
 * Perform type specific close logic after close transaction is sent.
 * Creation date: (10/22/2002 10:31:58 AM)
 */
public void close() {
	super.close();
	if (fileRegister != null) {
		fileRegister.close();
	}
	setRegistered(false);
}
/**
 * Insert the method's description here.
 * Creation date: (10/23/2002 9:01:33 AM)
 * @param request java.lang.String
 * @exception java.io.IOException The exception description.
 */
public void delete(String request) throws java.io.IOException {
	byte[] tx = getDeleteTransaction(request.getBytes());
	try {
		getConnection().write(tx);
	}
	catch (IOException e) {
		setOpen(false);
		throw e;
	}
}
/**
 * Return a formatted close message.
 * Creation date: (10/21/2002 2:32:04 PM)
 * @return byte[]
 */
protected byte[] getCloseTransaction() {
	return (prepareRequestBytes(TX_TYPE_FILE_CLOSE, DEFAULT_TX_SUBTYPE, getName(), NULL_BYTE_ARRAY));
}
/**
 * Return a formatted open message.
 * Creation date: (10/21/2002 2:32:04 PM)
 * @return byte[]
 */
protected byte[] getDeleteTransaction(byte[] dataBytes) {
	return (prepareRequestBytes(TX_TYPE_FILE_DELETE, DEFAULT_TX_SUBTYPE, getName(), dataBytes));
}
/**
 * Insert the method's description here.
 * Creation date: (10/31/2002 5:06:02 PM)
 * @return com.amtrak.interfaces.CETCFileRegister
 */
private CETCFileRegister getFileRegister() throws IOException {
	if (fileRegister == null) {
		fileRegister = new CETCFileRegister(getName(), getConnection().getConfig());
		fileRegister.open();
	}
	return fileRegister;
}
/**
 * Return a formatted open message.
 * Creation date: (10/21/2002 2:32:04 PM)
 * @return byte[]
 */
protected byte[] getOpenTransaction() {
	return (prepareRequestBytes(TX_TYPE_FILE_OPEN, DEFAULT_TX_SUBTYPE, getName(), NULL_BYTE_ARRAY));
}
/**
 * Return a formatted read message.
 * Creation date: (10/21/2002 2:32:23 PM)
 * @return byte[]
 */
protected byte[] getPositionTransaction(int positionMode) {
	return (prepareRequestBytes(TX_TYPE_FILE_POSITION, positionMode, getName(), NULL_BYTE_ARRAY));
}
/**
 * Return a formatted read message.
 * Creation date: (10/21/2002 2:32:04 PM)
 * @return byte[]
 */
protected byte[] getReadTransaction() {
	return (prepareRequestBytes(TX_TYPE_FILE_READ, DEFAULT_TX_SUBTYPE, getName(), NULL_BYTE_ARRAY));
}
/**
 * Return a formatted read message.
 * Creation date: (10/21/2002 2:32:23 PM)
 * @return byte[]
 */
protected byte[] getUpdateTransaction(byte[] dataBytes) {
	return (prepareRequestBytes(TX_TYPE_FILE_UPDATE, DEFAULT_TX_SUBTYPE, getName(), dataBytes));
}
/**
 * Return a formatted read message.
 * Creation date: (10/21/2002 2:32:23 PM)
 * @return byte[]
 */
protected byte[] getWriteTransaction(byte[] dataBytes) {
	return (prepareRequestBytes(TX_TYPE_FILE_WRITE, DEFAULT_TX_SUBTYPE, getName(), dataBytes));
}
/**
 * Insert the method's description here.
 * Creation date: (10/23/2002 9:44:53 AM)
 * @return boolean
 */
protected boolean isRegistered() {
	return registered;
}
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 4:53:29 PM)
 * @param seek int
 * @exception java.io.IOException The exception description.
 */
public void positionToStartOfFile() throws java.io.IOException {
	byte[] tx = getPositionTransaction(FILE_START_OF_FILE);
	try {
		getConnection().write(tx);
	}
	catch (IOException e) {
		setOpen(false);
		throw e;
	}
}
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 4:53:29 PM)
 * @param seek int
 * @exception java.io.IOException The exception description.
 */
public CETCResponse read() throws java.io.IOException {
	byte[] tx = getReadTransaction();
	try {
		getConnection().write(tx);
		return getConnection().getResponse();
	}
	catch (IOException e) {
		setOpen(false);
		throw e;
	}
}
/**
 * Insert the method's description here.
 * Creation date: (10/23/2002 9:44:53 AM)
 * @param newRegistered boolean
 */
protected void setRegistered(boolean newRegistered) {
	registered = newRegistered;
}
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 4:53:29 PM)
 * @param seek int
 * @exception java.io.IOException The exception description.
 */
public void update(byte[] dataBytes) throws java.io.IOException {
	byte[] tx = getUpdateTransaction(dataBytes);
	try {
		getConnection().write(tx);
	}
	catch (IOException e) {
		setOpen(false);
		throw e;
	}
}
/**
 * Insert the method's description here.
 * Creation date: (1/31/2002 9:45:49 AM)
 */
protected boolean waitForRegister() {

	if (getLogger().isDebugEnabled()) getLogger().debug ("waitForRegister(): entry");

	try {
		if (!isRegistered()) {
			if (getLogger().isDebugEnabled()) getLogger().debug("waitForRegister(): calling register()");
			getFileRegister().register(CETCFileRegister.NWDS_TRIGGER_WRITE);
			if (getLogger().isDebugEnabled()) getLogger().debug("waitForRegister(): returned from register()");
			setRegistered(true);
		} else {
			if (getLogger().isDebugEnabled()) getLogger().debug("waitForRegister(): calling getNextRegister()");
			getFileRegister().getNextRegister();
			if (getLogger().isDebugEnabled()) getLogger().debug("waitForRegister(): returned from getNextRegister()");
		}
		return true;
	}
	catch (IOException e) {
		getLogger().error(e.getMessage());
		return false;
	}

}
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 4:53:29 PM)
 * @param seek int
 * @exception java.io.IOException The exception description.
 */
public void write(byte[] dataBytes) throws java.io.IOException {
	byte[] tx = getWriteTransaction(dataBytes);
	try {
		getConnection().write(tx);
	}
	catch (IOException e) {
		setOpen(false);
		throw e;
	}
}
}
