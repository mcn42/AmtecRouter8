/*
 * Created on Jul 15, 2003
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package com.amtrak.messagebean;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Iterator;

/**
 * Adds functionality for servers that publish on a port.
 * @author jhoffmann
 *
 * 
 */
public abstract class AbstractTCPServerManager extends AbstractTCPConnectionManager implements Runnable {
	
	private int port = -1;
	private Thread mainThread = null;
	boolean terminateMainThread = false;
	ServerSocket serverSocket = null;
	

	/**
	 * Constructor
	 */
	public AbstractTCPServerManager() {
		super();
	}
	
	/**
	 * Gets the main thread.
	 * @return java.lang.Thread
	 */
	private java.lang.Thread getMainThread() {
		return mainThread;
	}
	

	/**
	 * Returns the terminate flag for the main thread.
	 * @return boolean
	 */
	protected final synchronized boolean getTerminateMainThread() {
		return terminateMainThread;
	}
	
	/**
	 * Returns true if the connection is alive (ie connected or
	 *  trying to connect)
	 * @return boolean
	 */
	public boolean isAlive() {

		if (getMainThread()==null) {
			return false;
		}
		return getMainThread().isAlive();
	}
	
	/**
	 * Sets the main thread.
	 * 
	 * @param newMainThread java.lang.Thread
	 */
	private void setMainThread(java.lang.Thread newMainThread) {
		mainThread = newMainThread;
	}
	

	/**
	 * Sets the flag to terminate the main thread
	 * @param newTerminateMainThread boolean
	 */
	protected final synchronized void setTerminateMainThread(boolean newTerminateMainThread) {
		terminateMainThread = newTerminateMainThread;
	}

	/**
	 * Starts the thread to listen on the port.
	 */
	protected synchronized boolean startMainThread() {

		if (java.beans.Beans.isDesignTime()) {
			return false;
		}

		if (getIoStreamFormatterFactory()==null) {
			return false;
		}

		if (getPort()<1024) {
			return false;
		}

		// do we already have an active main thread?
		if (isAlive()) {
			return true;
		}

		setTerminateMainThread(false);
		Thread t = new Thread(this, getName());
		t.start();
		setMainThread(t);
		return true;
		
	}


	/** 
	 * run() implementation.  Loops until getTerminateMainThread() returns true, publishing
	 * and accepting connections on the specified port.
	 * @see java.lang.Runnable#run()
	 */
	public void run() {
		long waitMilles = 10000;
		int retries = 0;

		while (!getTerminateMainThread()) {
			try {
				if (getServerSocket()==null) {
					getLogger().info(getName() + ": Publishing on " + getPort());
					setServerSocket(new ServerSocket(getPort()));
					waitMilles = 10000;
					retries = 0;
				}
			} catch (IOException e) {
				// if we are not shutting down, log an error and continue.
				if (!getTerminateMainThread()) {
					getLogger().error(getName() +":  Publish failed on " + getPort(), e);

					try {
						Thread.sleep(waitMilles);
					} catch (Exception sleepException) {};
					waitMilles *= 2;
					if (waitMilles > 600*1000) {
						waitMilles = 60000;
					}
				}
				setServerSocket(null);
			}
			

			try {
				if (getServerSocket()!=null) {
					getLogger().info(getName() + ": Published on " + getPort() +", waiting for connection requests");
					Socket connection = getServerSocket().accept();
					acceptConnection(connection);
					retries = 0;

				}
			} catch (IOException e) {
				// if we are not terminating, log an error and retry.
				if (!getTerminateMainThread()) {
					getLogger().error(getName() + ": Unable to accept connection on " + getPort(), e);
					retries++;
					if (retries>10) {
						try {
							getServerSocket().close();
						} catch (IOException closeException) {
							getLogger().error(getName() + ": Unable to unpublish on " + getPort(), closeException);
						} finally {
							setServerSocket(null);
						}
					}
				}
			}
			

		}

		// coming out of the main thread
		if (getServerSocket()!=null) {
			try {
				getServerSocket().close();
				setServerSocket(null);
			} catch (IOException ioe) {}
		}
		
	

	}

	/* (non-Javadoc)
	 * @see com.amtrak.messagebean.AbstractTCPConnectionManager#setIOStreamFormatter(com.amtrak.messagebean.IOStreamFormatter)
	 */
	public void setIOStreamFormatterFactory(IOStreamFormatterFactory factory) {
		super.setIoStreamFormatterFactory(factory);
		// startMainThread();
	}

	/**
	 * @return
	 */
	public int getPort() {
		return port;
	}

	/**
	 * @param i
	 */
	public void setPort(int i) {
		port = i;
		// startMainThread();
	}

	/**
	 * @return
	 */
	public ServerSocket getServerSocket() {
		return serverSocket;
	}

	/**
	 * @param socket
	 */
	public void setServerSocket(ServerSocket socket) {
		serverSocket = socket;
	}

    public String toString() {
    	StringBuffer b  = new StringBuffer(getName());
    	b.append(": ");
    	ServerSocket s = getServerSocket();
    	if (s != null) {
    		b.append("Listening on port");
    		b.append(getPort());
    	} else {
    		b.append("Not started, listen port = ");
    		b.append(getPort());
    	}
    	
    	if (getConnections().size()>0) {
    		b.append("; connected to:\n");
    		for (Iterator i = getConnections().iterator(); i.hasNext();) {
    			TCPConnection element = (TCPConnection) i.next();
    			b.append("  ");
    			b.append(element.toString());
    			b.append("\n");
    			
    		}
    	}
    	return b.toString();
    }

    /**
     * Start the initial publish
     */
    public void publish() {
    	startMainThread();
    }

}
