/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.messagebean;

import org.apache.logging.log4j.*;
import com.amtrak.messageevent.*;
import java.io.*;
import java.net.*;
/**
 * Represents a duplexed TCP connection
 * 
 * Creates a read thread for reading messages from the connection.  Writes are done in
 * the calling's thread.  Properties include:
 * 
 * IOStreamFormatter - the formatter responsible for marshalling and unmarshalling messages.
 * Connected (readonly, notified) - connection is up / down
 * ConnectionManager - manager responsible creating, monitoring, and controlling connections.
 *
 * 6/29/2009 RP - don't log stack trace for socket exceptions
 *
 * @author: John Hoffmann
 */
public class TCPConnection extends Object
                                 implements com.amtrak.messagebean.MessageListener, 
                                            Runnable {

	Thread currentReadThread = null;

	public java.net.Socket connectionSocket = null;
	protected transient java.beans.PropertyChangeSupport propertyChange;
	private boolean fieldConnected = false;
	private com.amtrak.messagebean.IOStreamFormatter iOStreamFormatter = null;
	private java.lang.String name = null;
	private AbstractTCPConnectionManager connectionManager = null;

		
	private transient boolean terminateReadThread = false;
/**
 * SimpleTCPConnection constructor comment.
 */
public TCPConnection(AbstractTCPConnectionManager mgr, IOStreamFormatter formatter, Socket socket, String mgrName) {
	super();
	connectionManager = mgr;
	connectionSocket = socket;
	name = mgrName;
	iOStreamFormatter = formatter;
	
	// create the thread
	Thread t = new Thread(this);
	t.setName(getName() + "-" + socket.getInetAddress() + ":" + socket.getPort());
				
	currentReadThread = t;
	getCurrentReadThread().start();
	
	getLogger().info(getName() + ": Connection on " + socket.toString() + " accepted");
	setConnected(true);
	
}

/**
 * The addPropertyChangeListener method was generated to support the propertyChange field.
 */
public synchronized void addPropertyChangeListener(java.beans.PropertyChangeListener listener) {
	getPropertyChange().addPropertyChangeListener(listener);
}
/**
 * The addPropertyChangeListener method was generated to support the propertyChange field.
 */
public synchronized void addPropertyChangeListener(java.lang.String propertyName, java.beans.PropertyChangeListener listener) {
	getPropertyChange().addPropertyChangeListener(propertyName, listener);
}
/**
 * The firePropertyChange method was generated to support the propertyChange field.
 */
public void firePropertyChange(java.beans.PropertyChangeEvent evt) {
	getPropertyChange().firePropertyChange(evt);
}
/**
 * The firePropertyChange method was generated to support the propertyChange field.
 */
public void firePropertyChange(java.lang.String propertyName, int oldValue, int newValue) {
	getPropertyChange().firePropertyChange(propertyName, oldValue, newValue);
}
/**
 * The firePropertyChange method was generated to support the propertyChange field.
 */
public void firePropertyChange(java.lang.String propertyName, java.lang.Object oldValue, java.lang.Object newValue) {
	getPropertyChange().firePropertyChange(propertyName, oldValue, newValue);
}
/**
 * The firePropertyChange method was generated to support the propertyChange field.
 */
public void firePropertyChange(java.lang.String propertyName, boolean oldValue, boolean newValue) {
	getPropertyChange().firePropertyChange(propertyName, oldValue, newValue);
}
/**
 * Gets the connected property (boolean) value.
 * @return The connected property value.
 * @see #setConnected
 */
public boolean isConnected() {
	return fieldConnected;
}
/**
 * Gets the connection socket.
 *
 * @return java.net.Socket
 */
public java.net.Socket getConnectionSocket() {
	return connectionSocket;
}
/**
 * Gets the current read thread - the thread that is handling
 * reading from the input stream.
 */
protected Thread getCurrentReadThread() {
	return currentReadThread;
	}


/**
 * Gets the class responsible for formatting the messages.
 *
 * @return com.amtrak.messagebean.IOStreamFormatter
 */
public com.amtrak.messagebean.IOStreamFormatter getIOStreamFormatter() {
	return iOStreamFormatter;
}
/**
 * Insert the method's description here.
 * Creation date: (1/13/2003 3:56:02 PM)
 * @return org.apache.log4j.Logger
 */
protected Logger getLogger() {
	return LogManager.getLogger(this.getClass().getName());

}


/**
 * Returns the name property, creating one if one does not
 * exist.
 *
 * @return java.lang.String
 */
public java.lang.String getName() {
	return name;
}

/**
 * Accessor for the propertyChange field.
 */
protected java.beans.PropertyChangeSupport getPropertyChange() {
	if (propertyChange == null) {
		propertyChange = new java.beans.PropertyChangeSupport(this);
	};
	return propertyChange;
}

/**
 * Gets the flag indicating that the read thread should be terminated.
 * @return boolean
 */
protected boolean getTerminateReadThread() {
	return terminateReadThread;
}
/**
 * The hasListeners method was generated to support the propertyChange field.
 */
public synchronized boolean hasListeners(java.lang.String propertyName) {
	return getPropertyChange().hasListeners(propertyName);
}

/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * In this case, it is called by the IOStreamFormatter and forwards the message onto the
 * connection manager for processing.
 * 
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public MessageEvent processMessage(MessageEvent message) {

	getConnectionManager().messageReceived(this, message);
	return message;
	
}
/**
 * Implementation of the "run" method for the read thread (moved from
 * the inner class to allow better debugging.
 */
public void run() {

	// terminate immediately if we don't have what we need
	if (getIOStreamFormatter()==null) {
		getLogger().error(getName() + ": Read thread terminating - no stream formatter");
		return;
	}
	if (getConnectionSocket()==null) {
		getLogger().error(getName() + ": Read thread terminating - no connection socket");
		return;
	}


	// set the formatter parameters
	try {
		InputStream is = getConnectionSocket().getInputStream();
		getIOStreamFormatter().setInputStream(is);
		OutputStream os = getConnectionSocket().getOutputStream();
		if (os != null) {
			getIOStreamFormatter().setOutputStream(os);
		}
	} catch (IOException ioe) {
		// log an error and keep trying to connect.
		getLogger().error(getName() + ": Read thread terminating - no input stream available on socket " +
			      getConnectionSocket().toString(), ioe);
		terminateConnection();
		return;
	}
	getIOStreamFormatter().setMessageListener(this);


	// loop forever (or at least until terminateRead becomes true
	while (!getTerminateReadThread()) {
		try {
			if (!getIOStreamFormatter().readStream()) {
				// no more data - terminate everything
				getLogger().info(getName()+": Read connection dropped, terminating connection");
				terminateConnection();
			}
		} catch (SocketException se) {
			getLogger().error(
					getName() + ": Socket error reading from connection " + getConnectionSocket().toString());
			terminateConnection();
		} catch (IOException ioe) {
			// 6/29/2009 RP strange but true - some socket exceptions come in as IOExceptions
			if (ioe.getMessage().compareToIgnoreCase("Socket exception") == 0) {
				getLogger().error(
						getName() + ": Socket error reading from connection " + getConnectionSocket().toString());
			} else {
				getLogger().error(
						getName() + ": Error reading from connection " + getConnectionSocket().toString(),
						ioe);
			}
			terminateConnection();
		}
	}

	setTerminateReadThread(false);	
}
/**
 * The removePropertyChangeListener method was generated to support the propertyChange field.
 */
public synchronized void removePropertyChangeListener(java.beans.PropertyChangeListener listener) {
	getPropertyChange().removePropertyChangeListener(listener);
}
/**
 * The removePropertyChangeListener method was generated to support the propertyChange field.
 */
public synchronized void removePropertyChangeListener(java.lang.String propertyName, java.beans.PropertyChangeListener listener) {
	getPropertyChange().removePropertyChangeListener(propertyName, listener);
}

	
/**
 * Sets the connected property (boolean) value.
 * <p>
 * The connected property indicates that there is an active connection.
 * Classes can register for property change events to detect changes in
 * the state of the connection.
 *
 * @param connected The new value for the property.
 * @see #getConnected
 */
public void setConnected(boolean connected) {
	boolean oldValue = fieldConnected;
	fieldConnected = connected;
	firePropertyChange(AbstractSimpleTCPConnection.CONNECTED_PROPERTY, new Boolean(oldValue), new Boolean(connected));
}



/**
 * Sets the name property.
 *
 * @param newName java.lang.String
 */
public void setName(java.lang.String newName) {
	name = newName;
}


/**
 * Insert the method's description here.
 * Creation date: (10/31/2002 9:29:46 AM)
 * @param newTerminateReadThread boolean
 */
protected void setTerminateReadThread(boolean newTerminateReadThread) {
	terminateReadThread = newTerminateReadThread;
}

/**
 * Terminates all of the threads, essentially returning the bean to a quiescent state.
 */
public void terminate() {

	terminateConnection();	
}
/**
 * Terminates a connection to the remote system.
 *
 * terminateMainThread - if true, the main thread will be terminated
 *   (for publish connections, the publish socket will be closed.  For client
 *    connections, the routine will stop trying to connect to the server).
 */
protected final void terminateConnection() {


	// keep all this together
	synchronized (this) {
		// next, tell the read thread to terminate.
		if (getCurrentReadThread() != null) {
			setTerminateReadThread(true);
		}
		currentReadThread = null;


		// now, close the socket
		if (connectionSocket != null) {
			try {
				connectionSocket.close();
			} catch (IOException ioe) {
				getLogger().error("Unable to close socket " + connectionSocket.toString(), ioe);
			}
			connectionSocket=null;
		}

		getConnectionManager().connectionTerminated(this);
	}


	// now, tell everyone else that the connection has been terminated
	setConnected(false);
	

	
		
}

/**
 * Sends a message over the wire
 */
public void sendMessage(MessageEvent message) {
	
	try {
		getIOStreamFormatter().writeStream(message);
	} catch (IOException ioe) {
		getLogger().error(getName() + ": error sending over connection " +
				  getConnectionSocket().toString());
		terminateConnection();
	}
}

/**
 * Override of the toStringMethod()
 * @return java.lang.String
 */
public String toString() {
	return getName() + "-" + getConnectionSocket().toString();
}
	/**
	 * @return
	 */
	public AbstractTCPConnectionManager getConnectionManager() {
		return connectionManager;
	}

	/**
	 * @param manager
	 */
	public void setConnectionManager(AbstractTCPConnectionManager manager) {
		connectionManager = manager;
	}

}
