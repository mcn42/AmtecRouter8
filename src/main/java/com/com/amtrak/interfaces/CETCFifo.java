package com.amtrak.interfaces;

import java.io.*;
/**
 * Provides the interface to a CETC FIFO file.
 * Creation date: (10/21/2002 2:32:23 PM)
 * @author: 
 */
public abstract class CETCFifo extends AbstractCETCInputFile {

	public static transient final int TX_TYPE_FIFO_FILE_OPEN = 100;
	public static transient final int TX_TYPE_FIFO_FILE_CLOSE = 101;
	public static transient final int TX_TYPE_FIFO_FILE_REGISTER = 102;
	public static transient final int TX_TYPE_FIFO_FILE_READ = 103;
	public static transient final int TX_TYPE_FIFO_FILE_WRITE = 104;
	public static transient final int TX_TYPE_FIFO_FILE_POSITION = 105;

	// FIFO_FILE_POSITION options
	public static final int FIFO_START_OF_FILE = -1;
	
	// FIFO_FILE_READ options
	public static transient final int FIFO_EOF_ALLOW = 1;
	public static transient final int FIFO_EOF_DISALLOW = 2;
	

/**
 * Create a FIFO.
 * Creation date: (10/21/2002 4:29:40 PM)
 */
public CETCFifo() {
	super();
}
/**
 * Create a FIFO.
 * Creation date: (10/21/2002 4:29:40 PM)
 * @param name java.lang.String Name of the FIFO file as it is known on the host.
 * @param channel CETCChannel An open channel to access the FIFO file on the host.
 */
public CETCFifo(String filename, com.amtrak.config.CETCConfiguration config) {
	super(filename, config);
}
/**
 * Return a formatted close message.
 * Creation date: (10/21/2002 2:32:23 PM)
 * @return byte[]
 */
protected byte[] getCloseTransaction() {
	return (prepareRequestBytes(TX_TYPE_FIFO_FILE_CLOSE, DEFAULT_TX_SUBTYPE, getName(), NULL_BYTE_ARRAY));
}
/**
 * Return a formatted open message.
 * Creation date: (10/21/2002 2:32:23 PM)
 * @return byte[]
 */
protected byte[] getOpenTransaction() {
	return (prepareRequestBytes(TX_TYPE_FIFO_FILE_OPEN, DEFAULT_TX_SUBTYPE, getName(), NULL_BYTE_ARRAY));
}
/**
 * Return a formatted read message.
 * Creation date: (10/21/2002 2:32:23 PM)
 * @return byte[]
 */
protected byte[] getPositionTransaction(int positionMode) {
	return (prepareRequestBytes(TX_TYPE_FIFO_FILE_POSITION, positionMode, DEFAULT_FILE_IDENTIFIER, getName(), NULL_BYTE_ARRAY));
}
/**
 * Return a formatted read message.
 * Creation date: (10/21/2002 2:32:23 PM)
 * @return byte[]
 */
protected byte[] getReadTransaction(int eofHandling) {
	return (prepareRequestBytes(TX_TYPE_FIFO_FILE_READ, eofHandling, getName(), NULL_BYTE_ARRAY));
}
/**
 * Return a formatted read message.
 * Creation date: (10/21/2002 2:32:23 PM)
 * @return byte[]
 */
protected byte[] getRegisterTransaction() {
	return (prepareRequestBytes(TX_TYPE_FIFO_FILE_REGISTER, DEFAULT_TX_SUBTYPE, getName(), NULL_BYTE_ARRAY));
}
/**
 * Return a formatted read message.
 * Creation date: (10/21/2002 2:32:23 PM)
 * @return byte[]
 */
protected byte[] getWriteTransaction(byte[] dataBytes) {
	return (prepareRequestBytes(TX_TYPE_FIFO_FILE_WRITE, DEFAULT_TX_SUBTYPE, getName(), dataBytes));
}
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 4:53:29 PM)
 * @param seek int
 * @exception java.io.IOException The exception description.
 */
public void positionToStartOfFile() throws java.io.IOException {
	byte[] tx = getPositionTransaction(FIFO_START_OF_FILE);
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
 * Creation date: (10/22/2002 2:12:54 PM)
 * @exception java.io.IOException The exception description.
 */
public String read(int eofHandling) throws java.io.IOException {
	byte[] tx = getReadTransaction(eofHandling);
	try {
		getConnection().write(tx);
		return getConnection().getResponse().getData();
	}
	catch (IOException e) {
		setOpen(false);
		throw e;
	}
}
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 2:12:54 PM)
 * @exception java.io.IOException The exception description.
 */
public void register() throws java.io.IOException {
	byte[] tx = getRegisterTransaction();
	try {
		getConnection().write(tx);
	}
	catch (IOException e) {
		setOpen(false);
		throw e;
	}
}
}
