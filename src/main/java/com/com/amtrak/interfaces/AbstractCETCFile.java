/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.interfaces;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.*;
import org.apache.logging.log4j.*;
import com.amtrak.util.*;
import com.amtrak.messagebean.*;
import com.amtrak.messageevent.*;
import com.amtrak.config.CETCConfiguration;
/**
 * Includes data and methods common to
 * CETC files (file, fifo, or process).
 * Creation date: (10/22/2002 2:55:08 PM)
 * @author: 
 */
public abstract class AbstractCETCFile implements MessageSource {

	public static final int DEFAULT_FILE_IDENTIFIER = 0;
	public static final int DEFAULT_TX_SUBTYPE = 0;
	public static final byte[] NULL_BYTE_ARRAY = null;

	private int identifier = DEFAULT_FILE_IDENTIFIER;  // file identifier 
	private static final int REC_LEN_LEN = 8;
	private static final int TX_TYPE_LEN = 8;
	private static final int TX_SUBTYPE_LEN = 8;
	private static final int IDENTIFIER_LEN = 8;
	private static final int NAME_LEN = 50;
	private static final int DATA_LEN_LEN = 8;
	private static final int HEADER_LEN = // REC_LEN_LEN +
										  TX_TYPE_LEN
										+ TX_SUBTYPE_LEN
										+ IDENTIFIER_LEN
										+ NAME_LEN
										+ DATA_LEN_LEN;


	private com.amtrak.messagebean.MessageListener messageListener;
	private CETCConfiguration config = null;
	private CETCSocketConnection connection;

	private PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);

	private java.lang.String name = null;
	private boolean open = false;
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 4:56:49 PM)
 */
public AbstractCETCFile() {
}
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 4:56:49 PM)
 */
public AbstractCETCFile(String name, CETCConfiguration config) {
	super();
	setName(name);
	setConfig(config);
}
/**
 * Adds a property change listener.
 * @param l the listeners
 */
public void addPropertyChangeListener(PropertyChangeListener l) {
	propertyChangeSupport.addPropertyChangeListener(l);
}

/**
 * Adds a property change listener, specifying the property to listen for.
 * @param l the property change listeners
 * @param s the name of the property to listen for.
 */
public void addPropertyChangeListener(String s, PropertyChangeListener l) {
	propertyChangeSupport.addPropertyChangeListener(s, l);
}

/**
 * Insert the method's description here.
 * Creation date: (10/21/2002 6:24:01 PM)
 */
public void close() {
	if (isOpen()) {

		// send a close transaction if it exists
		if (getCloseTransaction() != null) {
			try {
				writeTx(getCloseTransaction());
				getLogger().info (getName() + ": close succeeded");
			}
			catch (IOException e) {
				getLogger().error (getName() + ": error on close", e);
			}
		}

		setOpen(false);
	}

	if (connection != null) {
		if (getLogger().isDebugEnabled()) getLogger().debug ("Resetting connection in close");
		connection.close();
		connection = null;
	}
}
/**
 * Fires a message event.
 *
 * fireMessageEvent should be called whenever a message becomes availabe for processing.
 *
 * @param event com.amtrak.messagebean.MessageEvent
 */
private void fireMessageEvent(MessageEvent event) {
	if (getMessageListener()!=null) {
		getMessageListener().processMessage(event);
	}
}
/**
 * Return a formatted close message.
 * Creation date: (10/18/2002 1:01:06 PM)
 * @return byte[]
 */
protected abstract byte[] getCloseTransaction();
/**
 * Insert the method's description here.
 * Creation date: (11/1/2002 7:13:54 AM)
 * @return com.amtrak.config.CETCConfiguration
 */
public com.amtrak.config.CETCConfiguration getConfig() {
	return config;
}
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 4:55:06 PM)
 * @return com.amtrak.interfaces.CETCChannel
 */
public CETCSocketConnection getConnection() throws IOException {
	if (connection == null) {
		if (getLogger().isDebugEnabled()) getLogger().debug("Creating a new connection");
		if (getConfig() == null) {
			getLogger().fatal ("Missing configuration");
			System.exit(1);
		}
		connection = new CETCSocketConnection(getName(), getConfig());
		//connection.open();
	}
	return connection;
}
/**
 * Insert the method's description here.
 * Creation date: (1/14/2003 1:30:40 PM)
 * @return org.apache.log4j.Logger
 */
protected Logger getLogger() {
	return LogManager.getLogger(this.getClass().getName());
}
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 2:58:46 PM)
 * @return com.amtrak.messagebean.MessageListener
 */
public com.amtrak.messagebean.MessageListener getMessageListener() {
	return messageListener;
}
/**
 * Insert the method's description here.
 * Creation date: (10/21/2002 2:45:51 PM)
 * @return java.lang.String
 */
public java.lang.String getName() {
	return name;
}
/**
 * Return a formatted open message.
 * Creation date: (10/18/2002 1:01:06 PM)
 * @return byte[]
 */
protected abstract byte[] getOpenTransaction();
/**
 * Insert the method's description here.
 * Creation date: (11/27/2002 2:38:20 PM)
 */
private void handleIOError() {
	connection = null;
	setOpen(false);
}
/**
 * Insert the method's description here.
 * Creation date: (10/21/2002 6:23:44 PM)
 * @return boolean
 */
public boolean isOpen() {
	return open;
}
/**
 * Insert the method's description here.
 * Creation date: (10/21/2002 6:24:01 PM)
 */
public void open() throws IOException {
	if (!isOpen()) {

		try {
			getConnection().open();
			// send an open transaction if it exists
			byte[] tx = getOpenTransaction();
			if (tx != null) {
				writeTx(tx);
				setOpen(true);
				getLogger().info(getName() + ": open succeeded");
			}
		}
		catch (IOException e) {
			handleIOError();
			throw e;
		}
	}
}
/**
 * Insert the method's description here.
 * Creation date: (12/17/2001 11:11:27 AM)
 */
public byte[] prepareRequestBytes( int txType, int txSubType, int identifier, String name, byte[] data ) {

	int	dataLength = 0;
	
	if (txType <= 0) {
		return null;
	}

	if (data != null) {
		dataLength = data.length;
	}

	int reclen = HEADER_LEN + dataLength;
	StringBuffer sb = new StringBuffer();
	sb.append(StringUtil.zeroPaddedInt( reclen, REC_LEN_LEN ));
	sb.append(StringUtil.zeroPaddedInt( txType, TX_TYPE_LEN ));
	sb.append(StringUtil.zeroPaddedInt( txSubType, TX_SUBTYPE_LEN ));
	sb.append(StringUtil.zeroPaddedInt( identifier, IDENTIFIER_LEN ));
	sb.append(StringUtil.rightPaddedString( name, NAME_LEN ));
	sb.append(StringUtil.zeroPaddedInt( dataLength, DATA_LEN_LEN ));

	ByteArrayOutputStream baos = new ByteArrayOutputStream(reclen);
	
	String header = sb.toString();
	try {
		byte[] lenBytes = Converter.intTo2Bytes(reclen);
		//baos.write (lenBytes);  // prepend length of record to follow
		byte[] headerBytes = header.getBytes();
		String junk = new String(headerBytes);
		baos.write(headerBytes);
		if (dataLength > 0) {
			baos.write(data);
		}
		baos.flush();
	}
	catch (IOException e) {
		getLogger().error (e);
		return null;
	}

	if (getLogger().isDebugEnabled()) getLogger().debug("Computed record length = " + reclen + ", actual length = " + baos.size());

	byte[] bytes = baos.toByteArray();
	
	return bytes;
	
}
/**
 * Insert the method's description here.
 * Creation date: (12/17/2001 11:11:27 AM)
 */
public byte[] prepareRequestBytes( int txType, int txSubType, int identifier, String name, String data ) {
	
	return prepareRequestBytes(txType, txSubType, identifier, name, data.getBytes());
}
/**
 * Insert the method's description here.
 * Creation date: (12/17/2001 11:11:27 AM)
 */
public byte[] prepareRequestBytes( int txType, int txSubType, String name, byte[] data ) {
	return prepareRequestBytes (txType, txSubType, DEFAULT_FILE_IDENTIFIER, name, data);
}
/**
 * Insert the method's description here.
 * Creation date: (12/17/2001 11:11:27 AM)
 */
public byte[] prepareRequestBytes( int txType, int txSubType, String name, String data ) {
	return prepareRequestBytes (txType, txSubType, DEFAULT_FILE_IDENTIFIER, name, data.getBytes());
}
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 3:04:45 PM)
 * @param request java.lang.String
 */
public abstract RequestMessageEvent prepareRequestMessage(String request);
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 3:09:25 PM)
 * @param request java.lang.String
 */
protected void processRequest(String request) {
	RequestMessageEvent msgEvt = prepareRequestMessage(request);
	if (msgEvt != null) {
		fireMessageEvent(msgEvt);
	}
}
/**
 * Removes a property change listener.
 * @param l - the listener to be removed.
 */
public void removePropertyChangeListener(PropertyChangeListener l) {
	propertyChangeSupport.removePropertyChangeListener(l);
}

/**
 * Removes a property change listener.
 * @param l - the listener to be removed.
 */
public void removePropertyChangeListener(String name, PropertyChangeListener l) {
	propertyChangeSupport.removePropertyChangeListener(name, l);
}

/**
 * Insert the method's description here.
 * Creation date: (11/1/2002 7:13:54 AM)
 * @param newConfig com.amtrak.config.CETCConfiguration
 */
public void setConfig(com.amtrak.config.CETCConfiguration newConfig) {
	config = newConfig;
}
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 4:55:06 PM)
 * @param newChannel com.amtrak.interfaces.CETCChannel
 */
public void setConnection(CETCSocketConnection newConnection) {
	connection = newConnection;
}
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 2:58:46 PM)
 * @param newMessageListener com.amtrak.messagebean.MessageListener
 */
public void setMessageListener(com.amtrak.messagebean.MessageListener newMessageListener) {
	messageListener = newMessageListener;
}
/**
 * Insert the method's description here.
 * Creation date: (10/21/2002 2:45:51 PM)
 * @param newName java.lang.String
 */
public void setName(java.lang.String newName) {
	name = newName;
}
/**
 * Insert the method's description here.
 * Creation date: (10/21/2002 6:23:44 PM)
 * @param newOpen boolean
 */
protected synchronized void setOpen(boolean newOpen) {
	
	if (newOpen != open) {
		open = newOpen;
		if (!open) {
			if (getLogger().isDebugEnabled()) getLogger().debug ("Resetting connection in setOpen(false)");
			connection = null;

		}
		propertyChangeSupport.firePropertyChange("open", !newOpen, newOpen);
	}
}
/**
 * Insert the method's description here.
 * Creation date: (10/23/2002 10:35:53 AM)
 * @param txType int
 * @param data byte[]
 */
public void write(int txSubType, byte[] dataBytes) throws IOException {
	byte[] tx = prepareRequestBytes(CETCChannel.TX_TYPE_CHANNEL_WRITE, txSubType, DEFAULT_FILE_IDENTIFIER, getName(), dataBytes);
	writeTx(tx);
}
/**
 * Insert the method's description here.
 * Creation date: (10/23/2002 10:35:53 AM)
 * @param txType int
 * @param data byte[]
 */
public void write(int txSubType, String data) throws IOException {
	byte[] dataBytes = null;
	if (data != null) {
		dataBytes = data.getBytes();
	}
	try {
		write(txSubType, dataBytes);
	}
	catch (IOException e) {
		setOpen(false);
		throw e;
	}
}
/**
 * Writes data bytes to the IO Channel.
 * Creation date: (10/22/2002 10:31:58 AM)
 * @param bytes byte[]
 */
public void writeTx(byte[] tx) throws java.io.IOException {	
	try {
		getConnection().write(tx);
	}
	catch (IOException e) {
		handleIOError();
		throw e;
	}
}
}
