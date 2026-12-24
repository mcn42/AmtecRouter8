/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.interfaces;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.config.CETCConfiguration;

/**
 * Use this class to create a socket connection to CETC, 
 * and read and/or write data across the connection.
 * Creation date: (10/16/2002 3:24:16 PM)
 * @author: 
 */
public class CETCSocketConnection extends Object {
	
	private static final int DATA_LEN_LEN = 8;
	private static final int IDENTIFIER_LEN = 8;
	private static final int NAME_LEN = 50;
	private static final int REC_LEN_LEN = 8;
	private static final int TX_SUBTYPE_LEN = 8;
	private static final int TX_TYPE_LEN = 8;
	
	public static final int DEFAULT_FILE_IDENTIFIER = 0;
	
	private static final int HEADER_LEN = // REC_LEN_LEN +
		TX_TYPE_LEN + TX_SUBTYPE_LEN + IDENTIFIER_LEN + NAME_LEN + DATA_LEN_LEN;

	public static final byte[] NULL_BYTE_ARRAY = null;
	
	private transient BufferedOutputStream bufferedOutputStream = null;
	private transient BufferedReader bufferedReader = null;

	private CETCConfiguration config;

	private transient Socket connection = null;

	private int identifier = DEFAULT_FILE_IDENTIFIER; // file identifier 
	private transient InputStream inputStream = null;
	private java.lang.String name = "UNKNOWN";

	private transient boolean open = false;
	private transient OutputStream outputStream = null;

	private transient PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);
	private CETCResponse response;
	private transient long writeCount = 0;

	/**
	 * AbstractIO constructor comment.
	 */
	public CETCSocketConnection(CETCConfiguration config) throws IllegalArgumentException {
		super();

		if (config == null) {
			throw new IllegalArgumentException(
				this.getClass().getName() + ": configuration is null");
		}

		setConfig(config);
	}
	/**
	 * AbstractIO constructor comment.
	 */
	public CETCSocketConnection(String name, CETCConfiguration config)
		throws IllegalArgumentException {
		super();

		if (config == null) {
			throw new IllegalArgumentException(
				this.getClass().getName() + ": configuration is null");
		}

		setConfig(config);
		setName(name);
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
	 * Perform type specific close logic.
	 * Creation date: (10/21/2002 6:27:38 PM)
	 */
	public void close() {

		if (connection != null) {
			// close the channel
			if (getLogger().isDebugEnabled())
				getLogger().debug("<<<<<<< Closing connection");
			try {
				connection.close();
			} catch (IOException e) {
			} finally {
				connection = null;
			}
		}

	}
	/**
	 * Insert the method's description here.
	 * Creation date: (10/16/2002 3:56:36 PM)
	 * @return java.io.BufferedOutputStream
	 */
	public java.io.BufferedOutputStream getBufferedOutputStream() {
		if (bufferedOutputStream == null) {
			bufferedOutputStream = new BufferedOutputStream(getOutputStream());
		}
		return bufferedOutputStream;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (10/17/2002 7:51:29 AM)
	 * @return java.io.BufferedReader
	 */
	public java.io.BufferedReader getBufferedReader() {
		if (bufferedReader == null) {
			bufferedReader = new BufferedReader(new InputStreamReader(getInputStream()));
		}
		return bufferedReader;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (10/16/2002 3:27:06 PM)
	 * @return javax.xml.bind.MarshallableRootElement
	 */
	public CETCConfiguration getConfig() {
		return config;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (10/16/2002 3:52:17 PM)
	 * @return java.io.InputStream
	 */
	public java.io.InputStream getInputStream() {
		return inputStream;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (1/14/2003 1:34:36 PM)
	 * @return org.apache.log4j.Logger
	 */
	protected Logger getLogger() {
		return LogManager.getLogger(this.getClass().getName());
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (10/25/2002 3:17:55 PM)
	 * @return java.lang.String
	 */
	public java.lang.String getName() {
		return name;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (10/16/2002 3:51:57 PM)
	 * @return java.io.OutputStream
	 */
	public java.io.OutputStream getOutputStream() {
		return outputStream;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (10/22/2002 1:55:51 PM)
	 * @return com.amtrak.interfaces.CETCResponse
	 */
	public CETCResponse getResponse() {
		return response;
	}
	/**
	 * Type specific logic to be performed as part of "open" processing.
	 * Check the configuration object type and throw an 
	 * IllegalArgumentException if is the wrong type.
	 * Creation date: (10/16/2002 3:47:47 PM)
	 * @exception java.io.IOException Error opening.
	 */
	public void open() throws java.io.IOException {

		if (getConfig() == null) {
			throw new IOException(this.getClass().getName() + ": missing configuration");
		}

		if (getLogger().isDebugEnabled())
			getLogger().debug(getName() + ": opening connection");
		// Need to create a TCP/IP connection to the interface
		connection = new Socket(getConfig().getHostAddress(), getConfig().getPort());
		outputStream = connection.getOutputStream();
		inputStream = connection.getInputStream();
		if (getLogger().isInfoEnabled())
			getLogger().info(getName() + ": socket is open");

	}
	/**
	 * Insert the method's description here.
	 * Creation date: (12/17/2001 11:11:47 AM)
	 */
	public void processResponse() throws IOException {

		char[] charPacketLength = new char[8];
		char[] charTxType = new char[8];
		char[] charTxSubType = new char[8];
		char[] charIdentifier = new char[8];
		char[] charReturnCode = new char[8];
		char[] charDataLength = new char[8];
		String packetLength;
		String txType;
		String txSubType;
		String identifier;
		String returnCode;
		String dataLength;
		String data;
		int thePacketLength;

		try {
			getBufferedReader().read(charPacketLength, 0, 8);
			packetLength = new String(charPacketLength);
			thePacketLength = Integer.parseInt(packetLength);
			if (thePacketLength < 40) {
				throw new IOException(
					"Data sent less then minimum required received "
						+ thePacketLength
						+ " expected 40");
			}
			getBufferedReader().read(charTxType, 0, 8);
			setResponse(new CETCResponse());
			txType = new String(charTxType);
			getResponse().setTxType(txType);
			getBufferedReader().read(charTxSubType, 0, 8);
			txSubType = new String(charTxSubType);
			getResponse().setTxSubType(txSubType);
			getBufferedReader().read(charIdentifier, 0, 8);
			identifier = new String(charIdentifier);
			getResponse().setIdentifier(identifier);
			getBufferedReader().read(charReturnCode, 0, 8);
			returnCode = new String(charReturnCode);
			getResponse().setResult(returnCode);
			if (getLogger().isDebugEnabled())
				getLogger().debug("Response txCode: " + txType + ", return Code = " + returnCode);
			getBufferedReader().read(charDataLength, 0, 8);
			dataLength = new String(charDataLength);
			if (thePacketLength > 40) {
				char[] charData = new char[(thePacketLength - 40)];
				getBufferedReader().read(charData, 0, (thePacketLength - 40));
				data = new String(charData);
				getResponse().setData(data);
				//System.out.println( "Returned Data = " + data );
			}
		} catch (NumberFormatException e) {
			throw new IOException("Corrupt packet received - (" + e + ")");
		}
		if (NetWeaveError.isNWDS_EOF(getResponse().getResult())) {
			getResponse().setEof(true);
		} else if (NetWeaveError.isNWDSError(getResponse().getResult())) {
			throw new IOException(NetWeaveError.getNWDSErrnoText(getResponse().getResult()));
		} else if (NetWeaveError.isNWDSWarning(getResponse().getResult())) {
			throw new IOException(NetWeaveError.getNWDSErrnoText(getResponse().getResult()));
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
	 * Creation date: (10/16/2002 3:56:36 PM)
	 * @param newBufferedOutputStream java.io.BufferedOutputStream
	 */
	public void setBufferedOutputStream(java.io.BufferedOutputStream newBufferedOutputStream) {
		bufferedOutputStream = newBufferedOutputStream;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (10/17/2002 7:51:29 AM)
	 * @param newBufferedReader java.io.BufferedReader
	 */
	public void setBufferedReader(java.io.BufferedReader newBufferedReader) {
		bufferedReader = newBufferedReader;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (10/16/2002 3:27:06 PM)
	 * @param newConfig com.amtrak.config.CETCConfiguration
	 */
	public void setConfig(CETCConfiguration newConfig) {
		config = newConfig;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (10/16/2002 3:52:17 PM)
	 * @param newInputStream java.io.InputStream
	 */
	public void setInputStream(java.io.InputStream newInputStream) {
		inputStream = newInputStream;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (10/25/2002 3:17:55 PM)
	 * @param newName java.lang.String
	 */
	public void setName(java.lang.String newName) {
		name = newName;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (10/16/2002 3:51:57 PM)
	 * @param newOutputStream java.io.OutputStream
	 */
	public void setOutputStream(java.io.OutputStream newOutputStream) {
		outputStream = newOutputStream;
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (10/22/2002 1:55:51 PM)
	 * @param newResponse com.amtrak.interfaces.CETCResponse
	 */
	private void setResponse(CETCResponse newResponse) {
		response = newResponse;
	}
	/**
	 * Used to send transactions with 
	 * or without data to the host.
	 * Creation date: (10/16/2002 3:33:21 PM)
	 * @param bytes byte[]
	 */
	public void write(byte[] bytes) throws IOException {

		if (bytes == null)
			return;

		if (getLogger().isDebugEnabled())
			getLogger().debug("Channel write: " + new String(bytes));
		getBufferedOutputStream().write(bytes);
		getBufferedOutputStream().flush();

		// accept and process response from host
		processResponse();
	}
	/**
	 * Insert the method's description here.
	 * Creation date: (10/16/2002 3:33:21 PM)
	 * @param s String
	 */
	public void write(String s) throws IOException {

		write(s.getBytes());
	}
}
