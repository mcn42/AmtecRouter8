package com.amtrak.interfaces;

/**
 * Used to register for changes on a given CETCFile.
 * Creation date: (10/21/2002 2:32:04 PM)
 * @author: 
 */
public class CETCFileRegister extends AbstractCETCFile {

	public static transient final int TX_TYPE_FILE_REGISTER = 306;

	// File register options
	public static transient final int NWDS_TRIGGER_UPDATE = 0x001;
	public static transient final int NWDS_TRIGGER_WRITE = 0x002;
	public static transient final int NWDS_TRIGGER_DELETE = 0x004;
	public static transient final int NWDS_TRIGGER_COMMIT = 0x008;
	public static transient final int NWDS_TRIGGER_ABORT = 0x010;
	public static transient final int NWDS_TRIGGER_UW = (NWDS_TRIGGER_UPDATE | NWDS_TRIGGER_WRITE);
	public static transient final int NWDS_TRIGGER_UD = (NWDS_TRIGGER_UPDATE | NWDS_TRIGGER_DELETE);
	public static transient final int NWDS_TRIGGER_WD = (NWDS_TRIGGER_WRITE | NWDS_TRIGGER_DELETE);
	public static transient final int NWDS_TRIGGER_UWD = (NWDS_TRIGGER_UPDATE | NWDS_TRIGGER_WRITE | NWDS_TRIGGER_DELETE);
	public static transient final int NWDS_TRIGGER_TRANS = (NWDS_TRIGGER_COMMIT | NWDS_TRIGGER_ABORT);

	private boolean registered = false;

/**
 * Insert the method's description here.
 * Creation date: (10/21/2002 4:52:30 PM)
 */
public CETCFileRegister() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (10/21/2002 4:52:30 PM)
 * @param filename java.lang.String Name of file as it is known on the host.
 * @param channel com.amtrak.interfaces.CETCChannel An open CETC Channel.
 */
public CETCFileRegister(String filename, com.amtrak.config.CETCConfiguration config) {
	super(filename, config);
}
/**
 * Perform type specific close logic after close transaction is sent.
 * Creation date: (10/22/2002 10:31:58 AM)
 */
public void close() {
	super.close();
	setRegistered(false);
}
/**
 * Return a formatted close message.
 * Creation date: (10/21/2002 2:32:04 PM)
 * @return byte[]
 */
protected byte[] getCloseTransaction() {
	return (prepareRequestBytes(CETCFile.TX_TYPE_FILE_CLOSE, DEFAULT_TX_SUBTYPE, getName(), NULL_BYTE_ARRAY));
}
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 4:53:29 PM)
 * @param seek int
 * @exception java.io.IOException The exception description.
 */
public CETCResponse getNextRegister() throws java.io.IOException {
	//byte[] tx = getRegisterTransaction(NWDS_TRIGGER_WRITE);
	//getConnection().write(tx);
	getConnection().processResponse();
	return getConnection().getResponse();
}
/**
 * Return a formatted open message.
 * Creation date: (10/21/2002 2:32:04 PM)
 * @return byte[]
 */
protected byte[] getOpenTransaction() {
	return (prepareRequestBytes(CETCFile.TX_TYPE_FILE_OPEN, DEFAULT_TX_SUBTYPE, getName(), NULL_BYTE_ARRAY));
}
/**
 * Return a formatted read message.
 * Creation date: (10/21/2002 2:32:23 PM)
 * @return byte[]
 */
protected byte[] getRegisterTransaction(int registerOption) {
	return (prepareRequestBytes(TX_TYPE_FILE_REGISTER, registerOption, getName(), NULL_BYTE_ARRAY));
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
 * Creation date: (10/31/2002 5:01:21 PM)
 * @param request java.lang.String
 */
public com.amtrak.messageevent.RequestMessageEvent prepareRequestMessage(java.lang.String request) {
	// A file register doesn't handle requests
	getLogger().warn("Ignoring unexpected request");
	return null;
}
/**
 * Insert the method's description here.
 * Creation date: (10/22/2002 4:53:29 PM)
 * @param seek int
 * @exception java.io.IOException The exception description.
 */
public CETCResponse register(int registerOption) throws java.io.IOException {
	byte[] tx = getRegisterTransaction(registerOption);
	getConnection().write(tx);
	return getConnection().getResponse();
}
/**
 * Insert the method's description here.
 * Creation date: (10/23/2002 9:44:53 AM)
 * @param newRegistered boolean
 */
protected void setRegistered(boolean newRegistered) {
	registered = newRegistered;
}
}
