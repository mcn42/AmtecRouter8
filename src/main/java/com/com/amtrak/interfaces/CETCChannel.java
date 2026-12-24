package com.amtrak.interfaces;

import java.io.*;
/**
 * Provides the interface to a CETC process.
 * Creation date: (10/25/2002 3:08:26 PM)
 * @author: 
 */
public abstract class CETCChannel extends AbstractCETCFile implements Runnable {

	public static final int TX_TYPE_CHANNEL_OPEN = 200;
	public static final int TX_TYPE_CHANNEL_CLOSE = 201;
	public static final int TX_TYPE_CHANNEL_READ = 202;
	public static final int TX_TYPE_CHANNEL_WRITE = 203;

	
	public static final int ALIVE_MSG = 1;
	public static final int ALARM_MSG = 2;
	public static final int EAM_MSG = 3;
	public static final int CLEANUP_MSG = 4;
	public static final int NON_SPECIFIC_MSG = 5;

/**
 * CETCStream constructor comment.
 */
public CETCChannel() {
	super();
}
/**
 * CETCStream constructor comment.
 * @param filename java.lang.String
 * @param channel com.amtrak.interfaces.CETCChannel
 */
public CETCChannel(String name, com.amtrak.config.CETCConfiguration config) {
	super(name, config);
}
/**
 * Return a formatted close message.
 * Creation date: (10/25/2002 3:08:26 PM)
 * @return byte[]
 */
protected byte[] getCloseTransaction() {
	return (prepareRequestBytes(TX_TYPE_CHANNEL_CLOSE, DEFAULT_TX_SUBTYPE, getName(), NULL_BYTE_ARRAY));
}
/**
 * Return a formatted open message.
 * Creation date: (10/25/2002 3:08:26 PM)
 * @return byte[]
 */
protected byte[] getOpenTransaction() {
	return (prepareRequestBytes(TX_TYPE_CHANNEL_OPEN, DEFAULT_TX_SUBTYPE, getName(), NULL_BYTE_ARRAY));
}
/**
 * Attempt opens until successful.
 *
 * When the open is successful, the AbstractCETCFile super class 
 * will send a notification to whoever is listening (LinkEventListener)
 *
 * Creation date: (11/14/2002 11:02:49 AM)
 */
public void run() {
	while (!isOpen()) {
		try {
			open();
		}
		catch (IOException e) {
			getLogger().error("Open error: " + e.getMessage());
		}
		try {
			Thread.sleep( 30000L );
		}
		catch (Exception e) {
			getLogger().error(e.getMessage());
		}
	}
}
}
