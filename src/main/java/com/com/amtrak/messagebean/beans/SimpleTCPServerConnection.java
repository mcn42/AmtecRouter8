/**
 *
 * 06/21/2017 BB  SPR-U565 Changes to support new Arrow EBS router
 * 09/05/2017 BB/RP SPR-U598 Modifications for unit testing receiving data from NJT
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.messagebean.beans;

import org.apache.logging.log4j.*;
import com.amtrak.messageevent.*;
import com.amtrak.messagebean.*;
import java.io.*;
import java.net.*;
/**
 * The SimpleTCPConnection accepts connections from a remote system, allowing
 * messages to be exchanged between the remote system and the router.
 *
 * @author: John Hoffmann
 */
public class SimpleTCPServerConnection extends AbstractSimpleTCPConnection {

    private final java.util.List allowedClients = new  java.util.ArrayList();
    private java.net.ServerSocket serverSocket = null;
/**
 * SimpleTCPConnection constructor comment.
 */
public SimpleTCPServerConnection() {
    super();

}
/**
 * Adds an allowed client
 * @param url java.lang.String
 */
public void addAllowedClient(String url) throws UnknownHostException {

    InetAddress addr[] = InetAddress.getAllByName(url);
    for (int i=0; i<addr.length; i++) {
        addAllowedClient(addr[i]);
    }
    
    
}
/**
 * Adds an allowed client
 * @param url java.lang.String
 */
public void addAllowedClient(InetAddress addr)  {

    getAllowedClients().add(addr);
    
    
}
/**
 * Allows all clients by emptying the allowedClient list.
 */
public void allowAllClients() {

    getAllowedClients().clear();    
}
/**
 * Should return true if the connection is allowed, otherwise,
 * log an error and return false.
 *
 * @return boolean - true, the connection is allowed.
 *                   false, the connection is not allowed.
 *
 * @param connectionSocket java.net.Socket - the connected socket.
 */
protected boolean connectionAllowed(java.net.Socket connectionSocket) {

    // see if the request is from an allowed client
    InetAddress addr = connectionSocket.getInetAddress();
    if (getAllowedClients().size()>0) {

        InetAddress allowAddr;
        for (int i=0; i<getAllowedClients().size(); i++) {
            allowAddr = (InetAddress)getAllowedClients().get(i);
            if ( addr.getHostAddress().equals(allowAddr.getHostAddress()) ) {
                return true;
            }
        }
    } else {
        // no hosts to verify, allow everything
        return true;
    }

    getLogger().error(getName() + ": Connection received from " +
              addr.getHostAddress() + " which is not on the list of allowed clients");              
    return false;
}
/**
 * Handles a lost connection.
 */
protected void connectionTerminated() {
    // shutdown the publish socket.
    if (getTerminateMainThread()) {
        if (getServerSocket()!=null) {
            try {
                getServerSocket().close();
            } 
            catch (Exception e) {}
            finally {
                setServerSocket(null);
            }
        }
    }
            
}
/**
 * Empties the list of allowClients
 */
public void emptyAllowedClients() {
    
    getAllowedClients().clear();    
}
/**
 * List of allowed clients (those that can connect).
 *
 * @return java.util.List
 */
private final java.util.List getAllowedClients() {
    return allowedClients;
}
/**
 * Gets the default name
 * @return java.lang.String
 */
protected java.lang.String getDefaultName() {
    return "TCP/IP Server publishing on port " + getPort();
}
/**
 * Insert the method's description here.
 * Creation date: (1/13/2003 3:54:00 PM)
 * @return org.apache.log4j.Logger
 */
protected Logger getLogger() {
    return LogManager.getLogger(this.getClass().getName());
}
/**
 * Gets the server (publish) socket.
 * @return java.net.ServerSocket
 */
private java.net.ServerSocket getServerSocket() {
    return serverSocket;
}
/**
 * The hasListeners method was generated to support the propertyChange field.
 */
public synchronized boolean hasListeners(java.lang.String propertyName) {
    return getPropertyChange().hasListeners(propertyName);
}
/**
 * When an object implementing interface <code>Runnable</code> is used 
 * to create a thread, starting the thread causes the object's 
 * <code>run</code> method to be called in that separately executing 
 * thread. 
 * <p>
 * The general contract of the method <code>run</code> is that it may 
 * take any action whatsoever.
 * <p>
 * This implementation attempts to publish on the specified port, and
 * then accepts incoming connects.  It runs forever, in the event of an
 * error, it will wait 10 second, retry, wait 20 seconds, retry, wait 40 seconds,
 * retry, until it is waiting 10 minutes before retry.
 *
 * @see     java.lang.Thread#run()
 */
public void mainThreadBody() {

    long waitMilles = 10000;
    int retries = 0;

    while (!getTerminateMainThread()) {
        try {
            if (getServerSocket()==null) {
                getLogger().info(getName() + ": Publishing on " + getPort());
                setServerSocket(new ServerSocket(getPort()));
                getLogger().debug(getName() + ": Getting socket done " + getPort());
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
            else {
                getLogger().debug(getName() + ": getSeverSocket() for " + getPort() +", returned null");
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
        getIncomingQueue().shutdownThread();   // 8/10/2009 RP shutdown orphan write threads
    }
    
    

}

    
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public MessageEvent processMessage(MessageEvent message) {

    if (getLogger().isDebugEnabled()) {
        if (message instanceof RequestMessageEvent) {
            RequestMessageEvent r = (RequestMessageEvent) message;
            getLogger().debug("Received request message containing: " + r.getContentName());
        }
        else if (message instanceof ReplyMessageEvent) {
            ReplyMessageEvent r = (ReplyMessageEvent) message;
            getLogger().debug("Received reply message containing: " + r.getContentName());
        }
        else {
            getLogger().debug("Received message type: " + message.getClass().getName());
        }
    }

    // delegate it to my incoming queue
    return getIncomingQueue().processMessage(message);
}
/**
 * Insert the method's description here.
 * Creation date: (10/25/2002 12:47:41 PM)
 * @return boolean
 */

public boolean publish() {
    if (getLogger().isDebugEnabled()) {
        getLogger().debug("Publishing on port: " + getPort());
    }
    return startMainThread();
    
}

/**
 * Returns true if all of the properties required for a connection have been
 * set.  For a server, there are no additional properties that are required,
 * so it always returns true.
 *
 * @return boolean
 */
protected boolean requiredPropertiesSet() {
    return true;
}
/**
 * Sets the server (publish) socket.
 * @param newServerSocket java.net.ServerSocket
 */
private void setServerSocket(java.net.ServerSocket newServerSocket) {
    serverSocket = newServerSocket;
}
/**
 * Override of the toStringMethod()
 * @return java.lang.String
 */
public String toString() {
    StringBuffer b  = new StringBuffer(getName());
    b.append(": ");
    if (getConnected()) {
        b.append("Connected to ");
        b.append(getConnectionSocket().getInetAddress().getHostAddress());
        b.append(" on port ");
        b.append(getPort());
    } else {
        ServerSocket s = getServerSocket();
        if (s != null) {
            b.append("Listening on port ");
            b.append(getPort());
            b.append(" local ");
            b.append(this.connectionSocket.getLocalPort());
        } else {
            b.append("Not started, listen port = ");
            b.append(getPort());
        }
    }
    return b.toString();
}
}
