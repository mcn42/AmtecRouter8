/**
 *
 * 06/21/2017 BB  SPR-U565 Changes to support new Arrow EBS router
 * 06/27/2017 BB  SPR-U571 Allow CCTIProuter to retry connection to ESBRouter
 * 09/05/2017 BB/RP SPR-U598 Modifications for unit testing receiving data from NJT
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.messagebean;

import org.apache.logging.log4j.*;
import com.amtrak.messageevent.*;
import com.amtrak.messagebean.beans.*;
import java.io.*;
import java.net.*;
import java.util.Calendar;
/**
 * The SimpleTCPConnection accepts connections from a remote system, allowing
 * messages to be exchanged between the remote system and the router.
 * 
 * 6/29/2009 RP - don't log stack trace for socket exceptions
 *
 * @author: John Hoffmann
 */
public abstract class AbstractSimpleTCPConnection
    extends Object
    implements com.amtrak.messagebean.MessageSource, com.amtrak.messagebean.MessageListener, Runnable {

    public static final String CONNECTED_PROPERTY = "Connected";
    
    // Class for sending messages over the link
    private class WriteListener implements MessageListener {
        String connectionName;
        OutputStreamFormatter osf;
        public WriteListener(String connectionName, OutputStreamFormatter theOSF) {
            this.connectionName = connectionName;
            osf = theOSF;
        }
        public MessageEvent processMessage(MessageEvent message) {
            try {
                osf.writeStream(message);
            } catch (IOException ioe) {
                getLogger().error(
                    getName()
                        + ": error sending over connection "
                        + connectionName);
                terminateConnection(false);
            }
            return message;
        };
    }
    public java.net.Socket connectionSocket = null;

    Thread currentReadThread = null;
    private boolean fieldConnected = false;
    private final MessageQueue incomingQueue = new MessageQueue();
    private com.amtrak.messagebean.IOStreamFormatter iOStreamFormatter = null;
    private java.lang.Thread mainThread = null;
    private com.amtrak.messagebean.MessageListener messageListener = null;
    private java.lang.String name = null;
    public final SimplePipe outputPipe = new SimplePipe();
        
    private int port = -1;
    protected transient java.beans.PropertyChangeSupport propertyChange;
    private boolean queueWhileDown = false;

    private boolean terminateMainThread = false;
    private transient boolean terminateReadThread = false;
    /**
     * SimpleTCPConnection constructor comment.
     */
    public AbstractSimpleTCPConnection() {
        super();
        suspendIncomingQueue();
        getIncomingQueue().setQueueName(getName()+".WriteThread");
    }
    /**
     * Accepts an incoming connection - assuming that there is
     * not already one there.
     *
     * @param Socket java.net.ServerSocket
     */
    protected void acceptConnection(Socket newSocket) {

        boolean accepted = false;
        boolean allowed = false;

        synchronized (this) {

//            getLogger().info("%%%%%% " + getName() + " in acceptConnection()");
            // see if the request is allowed and we don't already have a connection
            if (connectionAllowed(newSocket)) {
                
                // if we have an existing connection, close it.
                if (getConnectionSocket() != null) {
//                    getLogger().info("%%%%%% " + getName() + " in acceptConnection() closing exsiting connection");
                    terminateConnection(false);                
                }
                
                // thread for reading incoming messages (from remote system)
                try {

                    // set the socket
                    setConnectionSocket(newSocket);

                    // Setup info for creating messages.
                    getIOStreamFormatter().setMessageSource(getName());
                    getIOStreamFormatter().setSource(newSocket);

                    Runnable r = new Runnable() {
                        public void run() {
                            readThreadBody();
                        };
                    };
                    Thread t = new Thread(r);
                    t.setName(this.getName()+".ReadThread");

                    setCurrentReadThread(t);
//                    getLogger().info("%%%%%% " + getName() + " in acceptConnection() starting read thread");
                    setTerminateReadThread(false);  // 8/10/2009 RP
                    getCurrentReadThread().start();

                    // enable outgoing messages (to remote system)
                    MessageListener l =
                        new WriteListener(newSocket.toString(), getIOStreamFormatter());
                    getIncomingQueue().setMessageListener(l);
                    getIncomingQueue().setState(MessageQueue.PROCESS);

                    // accept completed without exception.
                    accepted = true;

                } catch (Exception ioe) {
                    getLogger().error(
                        getName()
                            + ": Unable to accept connection on socket "
                            + newSocket.toString(),
                        ioe);
                }
            } else {
                getLogger().error(
                    getName()
                        + ": Rejecting connection - connection request received while connected; existing "
                        + getConnectionSocket().toString()
                        + "; requested "
                        + newSocket.toString());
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

        if (!accepted) {
            // shutdown the socket and any read thread created.
            try {
                getLogger().info(
                    getName() + ": Rejecting connection request on " + newSocket.toString());
                if (getCurrentReadThread() != null) {
                    setTerminateReadThread(true);
                }
                newSocket.close();
                setConnectionSocket(null);
            } catch (IOException ioe) {
                getLogger().error(
                    getName() + ": Error closing socket " + newSocket.toString(),
                    ioe);
            }
        } else {
            getLogger().info(getName() + ": Connection on " + newSocket.toString() + " accepted");
            setConnected(true);
        }

    }
    /**
     * The addPropertyChangeListener method was generated to support the propertyChange field.
     */
    public synchronized void addPropertyChangeListener(
        java.beans.PropertyChangeListener listener) {
        getPropertyChange().addPropertyChangeListener(listener);
    }
    /**
     * The addPropertyChangeListener method was generated to support the propertyChange field.
     */
    public synchronized void addPropertyChangeListener(
        java.lang.String propertyName,
        java.beans.PropertyChangeListener listener) {
        getPropertyChange().addPropertyChangeListener(propertyName, listener);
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
    protected abstract boolean connectionAllowed(Socket connectionSocket);
    /**
     * Handles a lost connection.
     */
    protected abstract void connectionTerminated();
    /**
     * The firePropertyChange method was generated to support the propertyChange field.
     */
    public void firePropertyChange(java.beans.PropertyChangeEvent evt) {
        getPropertyChange().firePropertyChange(evt);
    }
    /**
     * The firePropertyChange method was generated to support the propertyChange field.
     */
    public void firePropertyChange(
        java.lang.String propertyName,
        boolean oldValue,
        boolean newValue) {
        getPropertyChange().firePropertyChange(propertyName, oldValue, newValue);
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
    public void firePropertyChange(
        java.lang.String propertyName,
        java.lang.Object oldValue,
        java.lang.Object newValue) {
        getPropertyChange().firePropertyChange(propertyName, oldValue, newValue);
    }
    /**
     * Gets the connected property (boolean) value.
     * @return The connected property value.
     * @see #setConnected
     */
    public boolean getConnected() {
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
    protected synchronized Thread getCurrentReadThread() {
        return currentReadThread;
    }
    /**
     * Returns the default name.
     * @return java.lang.String
     */
    protected abstract String getDefaultName();
    /**
     * Gets the incoming queue.
     *
     * The incoming queue is used to queue message events sent
     * via this class's processMessage() method.  Messages are queued
     * and then sent synchronisely one at a time to the remote system.
     * 
     * @return com.amtrak.messagebean.beans.MessageQueue
     */
    protected final MessageQueue getIncomingQueue() {
        return incomingQueue;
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
     * Gets the main thread.
     * @return java.lang.Thread
     */
    private java.lang.Thread getMainThread() {
        return mainThread;
    }
    /**
     * Gets the message listener associated with this bean.
     *
     * Note:  the message listener is actually a property of the outputPipe.
     *
     * @return com.amtrak.messagebean.MessageListener
     */
    public com.amtrak.messagebean.MessageListener getMessageListener() {
        return getOutputPipe().getMessageListener();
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
     * Gets the output pipe.
     *
     * The output pipe sends messages to other message beans.  It
     * is always available, and is actually the messageListener that
     * the IOStreamFormatter sends messages to.
     *
     * @return com.amtrak.messagebean.beans.SimplePipe
     */
    private final SimplePipe getOutputPipe() {
        return outputPipe;
    }
    /**
     * Gets the tcp-ip port to publish on or connect to.
     *
     * @return int - the tcp-ip port.
     */
    public int getPort() {
        return port;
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
     * Gets the "QueueWhileDown" property.  If this is true,
     * messages to the foreign system will be queued while the
     * socket is disconnected.  If it is false, they will be dropped
     * on the floor.
     *
     * @return boolean - the QueueWhileDown propety.
     */
    public boolean getQueueWhileDown() {
        return queueWhileDown;
    }
    /**
     * Returns the terminate flag for the main thread.
     * @return boolean
     */
    protected final synchronized boolean getTerminateMainThread() {
        return terminateMainThread;
    }
    /**
     * Insert the method's description here.
     * Creation date: (10/31/2002 9:29:46 AM)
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
     * Returns true if the connection is alive (ie connected or
     *  trying to connect)
     * @return boolean
     */
    public boolean isAlive() {

        if (getMainThread() == null) {
            return false;
        }
        return getMainThread().isAlive();
    }
    /**
     * The main thread for the bean - typically responsible for establishing the connection(s).
     *
     * There are a couple of useful methods which should be called.  When a socket connecting with the
     * remote system is obtained, you should call acceptConnection() to complete the connection.  The
     * terminateMainThread property indicates that main thread should return.
     *
     */
    public abstract void mainThreadBody();
    /**
     * Processes a message event.
     *
     * This function is called by MessageSource classes whenever a message is generated.
     * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
     */
    public MessageEvent processMessage(MessageEvent message) {

        // delegate it to my incoming queue
        return getIncomingQueue().processMessage(message);
    }
    /**
     * Implementation of the "run" method for the read thread (moved to
     * the inner class to allow better debugging.
     */
    private void readThreadBody() {

        boolean forceTerminateReadThread = false;  // 8/3/2009 RP
        
        // terminate immediately if we don't have what we need
        if (getIOStreamFormatter() == null) {
            getLogger().error(getName() + ": Read thread terminating - no stream formatter");
            return;
        }
        if (getConnectionSocket() == null) {
            getLogger().error(getName() + ": Read thread terminating - no connection socket");
            return;
        }
        //    if (getMessageListener()==null) {
        //        getLogger().error(getName() + ": Read thread terminating - no message listener");
        //        return;
        //    }

        // set the formatter parameters
        // TODO sometimes getConnectionSocket returns null in various places below
        //      check for synchronized options
        try {
            InputStream is = getConnectionSocket().getInputStream();
            getIOStreamFormatter().setInputStream(is);
            OutputStream os = getConnectionSocket().getOutputStream();
            if (os != null) {
                getIOStreamFormatter().setOutputStream(os);
            }
        } catch (IOException ioe) {
            // log an error and keep trying to connect.
            String socket = new String();
            if (getConnectionSocket() == null) {
                socket = "<null>";
            } else {
                socket = getConnectionSocket().toString();
            }
            getLogger().error(
                getName()
                    + ": Read thread terminating - no input stream available on socket "
                    + socket, ioe);
            terminateConnection(false);
            return;
        }
        // getIOStreamFormatter().setMessageListener(getMessageListener());

        // loop forever (or at least until terminateRead becomes true
        while (!getTerminateReadThread()) {
            try {
                if (!getIOStreamFormatter().readStream()) {
                    // no more data - terminate everything
                    // TODO remove commented code
//                    Calendar now = Calendar.getInstance();
//                    getLogger().info ("***** Read connection dropped, terminating connection " + name + " " + now);
                    getLogger().info(
                        getName() + ": Read connection dropped. will retry");
//                        getName() + ": Read connection dropped, terminating connection");
                    forceTerminateReadThread = true; // 8/3/2009 RP
                    terminateConnection(false); // BB 6/27/2017 SPR-U571 Don't terminate. Allows
                                                // CCTIP to retry connection to ESB router.
                    //terminateConnection(true);
                }
            } catch (SocketException se) {
                String s = "";
                if (getConnectionSocket() != null) {
                    s = getConnectionSocket().toString();
                }
                getLogger().error(
                        getName() + ": Socket error reading from connection " + s);
                terminateConnection(false);
            } catch (IOException ioe) {
                String s = "";
                if (getConnectionSocket() != null) {
                    s = getConnectionSocket().toString();
                }
                // 6/29/2009 RP strange but true - some socket exceptions come in as IOExceptions
                if (ioe.getMessage().compareToIgnoreCase("Socket exception") != 0) {
                    getLogger().error(
                            getName() + ": Socket error reading from connection " + s);
                    setTerminateReadThread(true);  // added 7/27/2009
                } else {
                    getLogger().error(
                            getName() + ": Error reading from connection " + s,
                            ioe);
                }
                terminateConnection(false);
            } catch (Exception e) {
                getLogger().error(
                    getName() + ": Unexpected exception thrown processing the message", e);
                terminateConnection(false);
            }
        }

        // setTerminateReadThread(false); 
        setTerminateReadThread(forceTerminateReadThread); // 8/3/2009 RP
        forceTerminateReadThread = false; // 8/3/2009 RP
    }
    /**
     * The removePropertyChangeListener method was generated to support the propertyChange field.
     */
    public synchronized void removePropertyChangeListener(
        java.beans.PropertyChangeListener listener) {
        getPropertyChange().removePropertyChangeListener(listener);
    }
    /**
     * The removePropertyChangeListener method was generated to support the propertyChange field.
     */
    public synchronized void removePropertyChangeListener(
        java.lang.String propertyName,
        java.beans.PropertyChangeListener listener) {
        getPropertyChange().removePropertyChangeListener(propertyName, listener);
    }
    /**
     * Insert the method's description here.
     * Creation date: (10/22/2002 3:58:38 PM)
     * @return boolean
     */
    protected abstract boolean requiredPropertiesSet();
    /**
     * The main thread for the bean.  Delegates it's work to the mainThreadBody abstract method.
     */
    public void run() {

        mainThreadBody();

        setTerminateMainThread(false);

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
     * Sets the connection socket. 
     * @param newConnectionSocket java.net.Socket
     */
    private synchronized void setConnectionSocket(java.net.Socket newConnectionSocket) {
        connectionSocket = newConnectionSocket;
    }
    /**
     * Sets the current read thread
     *
     * @see getCurrentReadThread
     */
    private synchronized void setCurrentReadThread(Thread newReadThread) {
        currentReadThread = newReadThread;
    }
    /**
     * Sets the IOFormatter - the class responsible for formatting the
     * messages to and from the foreign system.
     *
     * @param newIOStreamFormatter com.amtrak.messagebean.IOStreamFormatter
     */
    public void setIOStreamFormatter(
        com.amtrak.messagebean.IOStreamFormatter newIOStreamFormatter) {
        iOStreamFormatter = newIOStreamFormatter;
        if (iOStreamFormatter != null) {
            iOStreamFormatter.setMessageListener(getOutputPipe());
        }
    }
    /**
     * Insert the method's description here.
     * Creation date: (10/25/2002 12:41:40 PM)
     * @param newMainThread java.lang.Thread
     */
    private void setMainThread(java.lang.Thread newMainThread) {
        mainThread = newMainThread;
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
        getOutputPipe().setMessageListener(newMessageListener);
        getLogger().debug("AbstractSimpleTCPConnection:setMessageListener: new message listerner " + newMessageListener.toString() );
    }
    /**
     * Sets the name property.
     *
     * @param newName java.lang.String
     */
    public void setName(java.lang.String newName) {
        name = newName;
        getIncomingQueue().setQueueName(getName()+".WriteThread");
        if (getCurrentReadThread()!=null) {
            getCurrentReadThread().setName(getName()+".ReadThread");
        }
    }
    /**
     * Sets the port to publish on.
     *
     * @param newPort int
     */
    public void setPort(int newPort) {
        port = newPort;
    }
    /**
     * Sets the queueWhileDown property.
     * <p>
     * If true, messages to be sent will be queued when the link is
     * down.  If false, messages will be thrown away.
     *
     * @param newQueueWhileDown boolean - the property.
     */
    public void setQueueWhileDown(boolean newQueueWhileDown) {
        queueWhileDown = newQueueWhileDown;

        // this may change the state of the queue - if so,
        //   do so.
        synchronized (this) {
            if (getIncomingQueue().getMessageListener() == null) {
                suspendIncomingQueue();
            }

        }
    }
    /**
     * Sets the flag to terminate the main thread
     * @param newTerminateMainThread boolean
     */
    protected final synchronized void setTerminateMainThread(boolean newTerminateMainThread) {
        terminateMainThread = newTerminateMainThread;
    }
    /**
     * Insert the method's description here.
     * Creation date: (10/31/2002 9:29:46 AM)
     * @param newTerminateReadThread boolean
     */
    protected void setTerminateReadThread(boolean newTerminateReadThread) {
        // TODO remove
//        if (getName().compareTo("NJT Inbound (GRAW)") == 0) {
//                getLogger().info("***** " + getName() + " setting terminate read thread value = " + newTerminateReadThread);
//                if (!newTerminateReadThread) {
//                    getLogger().info("******");
//                }
//        }
        terminateReadThread = newTerminateReadThread;
    }
    /**
     * Starts the thread to listen on the port.
     */
    protected synchronized boolean startMainThread() {

        if (java.beans.Beans.isDesignTime()) {
            return false;
        }

        if ((getPort() >= 0) && getPort() < 1000) {
            getLogger().fatal("Invalid publish port number: " + getPort());
            return false;

        } else if (getPort() < 0) {
            return false;
        }

        if (getIOStreamFormatter() == null) {
            return false;
        }

        if (!requiredPropertiesSet()) {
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
     * Suspends the incoming queue
     */
    private void suspendIncomingQueue() {

        if (getQueueWhileDown()) {
            getIncomingQueue().setState(MessageQueue.SUSPEND);
        } else {
            getIncomingQueue().setState(MessageQueue.CONSUME);
        }

        getIncomingQueue().setMessageListener(null);

    }
    /**
     * Terminates all of the threads, essentially returning the bean to a quiescent state.
     */
    public void terminate() {

        // TODO remove commented code
//        Calendar now = Calendar.getInstance();
        getLogger().info ("***** terminate called " + name );
        terminateConnection(true);
    }
    /**
     * Terminates a connection to the remote system.
     *
     * terminateMainThread - if true, the main thread will be terminated
     *   (for publish connections, the publish socket will be closed.  For client
     *    connections, the routine will stop trying to connect to the server).
     */
    protected final void terminateConnection(boolean terminateMainThread) {

        // keep all this together
        synchronized (this) {
            // first, tell the main thread to terminate if that is the
            //   caller's wish
            setTerminateMainThread(terminateMainThread);

            // next, tell the read thread to terminate.
//            if (getCurrentReadThread() != null) {
//                setTerminateReadThread(true);
//            }
            setTerminateReadThread(true);  // 8/10/2009 RP
            currentReadThread = null;

            // next, stop accepting messages on the outgoing connection.
            suspendIncomingQueue();
            // 8/3/2009 RP
            if (terminateMainThread) {
                getIncomingQueue().shutdownThread();
            }

            // now, close the socket
            if (connectionSocket != null) {
                try {
                    connectionSocket.close();
                } catch (IOException ioe) {
                    getLogger().error("Unable to close socket " + connectionSocket.toString(), ioe);
                }
                connectionSocket = null;
            }

            connectionTerminated();
        }

        // now, tell everyone else that the connection has been terminated
        setConnected(false);

    }
    /**
     * Override of the toStringMethod()
     * @return java.lang.String
     */
    public abstract String toString();
}
