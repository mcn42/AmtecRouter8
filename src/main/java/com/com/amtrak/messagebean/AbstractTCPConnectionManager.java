/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.messagebean;

import org.apache.logging.log4j.*;
import com.amtrak.messageevent.*;
import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;
/**
 * The SimpleTCPConnection accepts connections from a remote system, allowing
 * messages to be exchanged between the remote system and the router.
 *
 * @author: John Hoffmann
 */
public abstract class AbstractTCPConnectionManager
			extends Object
			implements com.amtrak.messagebean.MessageSource, com.amtrak.messagebean.MessageListener {
	private List connections = new ArrayList();
	
	private IOStreamFormatterFactory ioStreamFormatterFactory = null;

	private com.amtrak.messagebean.MessageListener messageListener = null;
	private java.lang.String name = null;
	boolean logOutgoing = true;
	boolean logIncoming = true;

	/**
	 *  AbstractTCPConnectionManager constructor.
	 */
	public AbstractTCPConnectionManager() {
		super();
	}

	/**
	 * Accepts an incoming connection.
	 *
	 * @param Socket java.net.ServerSocket
	 */
	protected void acceptConnection(Socket newSocket) {

		boolean accepted = false;
		boolean allowed = false;

		synchronized (this) {

			// see if the request is allowed and we don't already have a connection
			if (connectionAllowed(newSocket)) {
				// thread for reading incoming messages (from remote system)
				try {

					// Setup info for creating messages.
					IOStreamFormatter formatter = getIoStreamFormatterFactory().getInstance();
					formatter.setMessageSource(getName());
					formatter.setSource(this);

					// create a source
					TCPConnection connection =
						new TCPConnection(this, formatter, newSocket, getName());
					getConnections().add(connection);
					connectionAccepted(connection);

				} catch (Exception ioe) {
					getLogger().error(
						getName()
							+ ": Unable to accept connection on socket "
							+ newSocket.toString(),
						ioe);
				}
			} else {
				getLogger().error(getName() + ": Rejecting connection.");
				try {
					newSocket.close();
				} catch (IOException ioe) {
					getLogger().error(
						getName() + ": Exception thrown while closing the new socket",
						ioe);
				}
				return;
			}
		}

	}

	/**
	 * Abstract method to be overridden to track messages received over a connection
	 * @param connection - the connection it was received over.
	 * @param message - the message.
	 */
	protected abstract void addMessage(TCPConnection connection, MessageEvent message);

	/**
	 * Called when a new connection is accepted, to allow child classes to track connections.
	 * 
	 */
	protected abstract void connectionAccepted(TCPConnection connection);

	/**
	 * Should return true if the connection is allowed, otherwise,
	 * log an error and return false.
	 *
	 * @return boolean - true, the connection is allowed.
	 *                   false, the connection is not allowed.
	 *
	 * @param connectionSocket java.net.Socket - the connected socket.
	 */
	protected abstract boolean connectionAllowed(Socket connectionSocket);

	/**
	 * Called when a connection is removed, to allow child classes to track connections
	 * 
	 */
	protected abstract void connectionDropped(TCPConnection connection);

	/**
	 * Handles a lost connection.
	 * @param connection - the connection that was terminated.
	 */
	protected synchronized void connectionTerminated(TCPConnection connection) {

		connectionDropped(connection);
		getConnections().remove(connection);
	}

	/**
	 * Finds the connection a message should be sent on.
	 *
	 *@returns - the connection the message should be sent on, or null, if no connection available.
	 */
	protected abstract TCPConnection[] findConnection(MessageEvent message);
	/**
	 * Gets the list of active connections
	 * @return
	 */
	protected List getConnections() {
		return connections;
	}

	/**
	 * Returns the default name
	 * @return java.lang.String
	 */
	protected abstract String getDefaultName();

	/**
	 * Gets a logger for errors.
	 * @return org.apache.log4j.Logger
	 */
	protected Logger getLogger() {
		return LogManager.getLogger(this.getClass().getName());

	}

	/**
	 * Gets the message listener associated with this bean.
	 *
	 * Note:  the message listener is actually a property of the outputPipe.
	 *
	 * @return com.amtrak.messagebean.MessageListener
	 */
	public com.amtrak.messagebean.MessageListener getMessageListener() {
		return messageListener;
	}
	/**
	 * Returns the name property, creating one if one does not
	 * exist.
	 *
	 * @return java.lang.String
	 */
	public java.lang.String getName() {
		if (name == null) {
			name = getDefaultName();
		}
		return name;
	}

	/**
	 * Handles receiving a message over one of the connections.
	 * @param connection - the connection 
	 * @param message - the message
	 */
	public void messageReceived(TCPConnection connection, MessageEvent message) {
		addMessage(connection, message);
		if (getMessageListener() != null) {
			getMessageListener().processMessage(message);
		}
	}

	/**
	 * Processes a message event.
	 *
	 * This function is called by MessageSource classes whenever a message is generated.
	 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
	 */
	public MessageEvent processMessage(MessageEvent message) {

		TCPConnection c[] = findConnection(message);
		if (c != null) {
			for (int i = 0; i < c.length; i++) {
				c[i].sendMessage(message);
			}
		}

		return message;

	}


	/**
	 * Sets the messageListener property.
	 * <p>
	 * The messageListener receives messageEvents from
	 * the foreign system.  These events are formatted by the IOStreamFormatter.
	 * 
	 * @param newMessageListener com.amtrak.messagebean.MessageListener
	 */
	public void setMessageListener(com.amtrak.messagebean.MessageListener newMessageListener) {
		messageListener = newMessageListener;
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
	 * Terminates all of the threads, essentially returning the bean to a quiescent state.
	 */
	public synchronized void terminate() {

		// terminate all of the connections
		TCPConnection c[] = new TCPConnection[getConnections().size()];
		for (int i = 0; i < c.length; i++) {
			c[i] = (TCPConnection) getConnections().get(i);
		}

		for (int j = 0; j < c.length; j++) {
			c[j].terminate();
		}

	}
	/**
	 * Override of the toStringMethod()
	 * @return java.lang.String
	 */
	public abstract String toString();

	/**
	 * @return
	 */
	public IOStreamFormatterFactory getIoStreamFormatterFactory() {
		return ioStreamFormatterFactory;
	}

	/**
	 * @param factory
	 */
	public void setIoStreamFormatterFactory(IOStreamFormatterFactory factory) {
		ioStreamFormatterFactory = factory;
	}

    /**
     * @return Returns the logIncoming.
     */
    public boolean isLogIncoming() {
        return logIncoming;
    }
    /**
     * @param logIncoming The logIncoming to set.
     */
    public void setLogIncoming(boolean logIncoming) {
        this.logIncoming = logIncoming;
    }
    /**
     * @return Returns the logOutgoing.
     */
    public boolean isLogOutgoing() {
        return logOutgoing;
    }
    /**
     * @param logOutgoing The logOutgoing to set.
     */
    public void setLogOutgoing(boolean logOutgoing) {
        this.logOutgoing = logOutgoing;
    }
}
