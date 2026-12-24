/**
 *
 * 06/21/2017 BB  SPR-U565 Changes to support new Arrow EBS router
 * 11/26/2019 BB  UN-1489 Improve some error handling
 * 01/11/2022 BB  UN-2495 update to log4j2
 * 4/19/2023 PasA UN-3103 Use newer WebServiceException (com.sun error)
 */
package com.amtrak.messagebean.beans;

import com.amtrak.messageevent.*;
import com.amtrak.util.NoMarshallableAvailable;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Arrival;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Departure;
import com.amtrak.messagebean.*;

import java.util.*;
import org.apache.logging.log4j.*;
/**
 * Insert the type's description here.
 * Creation date: (11/29/2001 3:27:08 PM)
 * @author: 
 */
public class MessageQueue extends AbstractMessagePipe implements Controllable, Runnable {

    // Queue consumer thread, that removes items from the queue
    protected transient java.beans.PropertyChangeSupport propertyChange;
    public final static transient java.lang.String OPERATION_SET_STATE = MessageQueue.class.getName()+".SetState";
    protected transient java.lang.Thread consumerThread = null;
    private transient java.util.List <MessageEvent> list;
    private java.lang.String fieldQueueName = new String();
    private int fieldQueuePriority = Thread.NORM_PRIORITY;
    private int state = SUSPEND;
    public final static transient int SUSPEND = 0;
    public final static transient int PROCESS = 1;
    public final static transient int CONSUME = 2;
    public boolean shutdown = false;
    protected boolean waiting = false;
/**
 * MessageQueue constructor comment.
 */
public MessageQueue() {
    super();
    list = Collections.synchronizedList(new LinkedList());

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
 * Insert the method's description here.
 * Creation date: (11/29/2001 4:30:15 PM)
 * @return java.lang.Thread
 */
protected java.lang.Thread getConsumerThread() {
    if (consumerThread == null) {
        consumerThread = new Thread(this);
        consumerThread.setPriority(getQueuePriority());
        consumerThread.setName(getQueueName());
    }
    return consumerThread;
}
/**
 * Insert the method's description here.
 * Creation date: (11/29/2001 4:30:48 PM)
 * @return java.util.List
 */
protected java.util.List <MessageEvent> getList() {
    return list;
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
 * Gets a message to process - will only return if:
 *   1)  There is a message.
 *   2)  We are processing messages.
 * @return com.amtrak.messageevent.MessageEvent
 */
protected synchronized MessageEvent getMessageToSend() {

    // we'll loop forever, until we get something.
    while (true) {
        if ((getList().size()!=0) && (getState() == PROCESS) ) {
            return (MessageEvent) getList().remove(0);
        } else {
            // either not processing or nothing on the list - wait forever.
            try {
                waiting = true;
                getLogger().debug("getMessageToSend: Waiting, Queue = "+ getQueueName()  + " state = " + getState());
                wait();
            } catch (InterruptedException ie) {  // UN-1489, log execption
            	getLogger().error("getMessageToSend: exception on wait(). setting waiting to false", ie);
            	waiting = false;
            };
        }
    }
    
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
 * Gets the number of messages queued (now).
 * @return int - the number of messages queued.
 */
public synchronized int getQueueCount() {
    return getList().size();
}
/**
 * Gets the queueName property (java.lang.String) value.
 * @return The queueName property value.
 * @see #setQueueName
 */
public java.lang.String getQueueName() {
    return fieldQueueName;
}
/**
 * Gets the queuePriority property (int) value.
 * @return The queuePriority property value.
 * @see #setQueuePriority
 */
public int getQueuePriority() {
    return fieldQueuePriority;
}
/**
 * Insert the method's description here.
 * Creation date: (1/14/2002 10:33:08 PM)
 * @return com.tcp_llc.messages.queuecontrol.Action
 */
public int getState() {
    return state;
}
/**
 * The hasListeners method was generated to support the propertyChange field.
 */
public synchronized boolean hasListeners(java.lang.String propertyName) {
    return getPropertyChange().hasListeners(propertyName);
}
/**
 * Processes a control message.
 * @return boolean
 * @param event com.amtrak.messageevent.ControlMessageEvent
 */
public boolean processControlMessage(ControlMessageEvent event) {
            
    return false;
}
/**
 * Processes a message event.
 *
 * In this case, adds the event to the list to be processed.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public MessageEvent processMessage(MessageEvent message) {

    // if we are processing messages, make sure the consumer thread is
    //  alive
    getLogger().debug("processMessage: state = " + getState() + 
            " thread = " + getConsumerThread().getName() + 
            " is alive = " + getConsumerThread().isAlive() +
            " queue = " + this.fieldQueueName);
     if ((getState()==PROCESS) && !getConsumerThread().isAlive()) {
         getLogger().debug("processMessage: Calling startThread");
        startThread();
    }
    
    putMessage(message);
    
    return message;
}
/**
 * Puts a message, thread safe, and notifies anyone waiting for a message.
 *
 * @param message com.amtrak.messageevent.MessageEvent
 */
public synchronized void putMessage(MessageEvent message) {

    // first, add the message to the queue (don't bother if we are eating messages)
    getLogger().debug("putMessage: entered for " + getQueueName() + ": state = " + getState());
    if (getState() != CONSUME) {
    	// if this is a retry message, we insert it at the beginning of the list
    	if (getList().size() > 0) {
    		MessageEvent firstMsg = getList().get(0);
    		if (firstMsg.getMessageId().compareTo(message.getMessageId()) != 0) {
    	   	   	if (firstMsg.getMessageId().after(message.getMessageId())) {
        	   		getList().add(0, message);
              	} else {
            		getList().add(message);
            	}
            }
       	} else {
    		getList().add(message);
    	}
    } else {
        return;
    }
    
    // next, check to see if we are processing messages.  If so, notify the 
    //   consumer thread.
    getLogger().debug("putMessage: List size = " + getList().size() + " waiting = " + waiting);
    if ((getState()==PROCESS) && (getList().size()==1)) {
        waiting=false;
        notifyAll();
        return;
    }
    
    // finally, check to see if the list size is large and we are waiting for notification.
    //   this indicates something bizarre happened.
    if ( (getState()==PROCESS)  && (getList().size()>0)) {
        if( waiting )
            getLogger().info(getQueueName() + ": Odd state - it is waiting while it has " + getList().size() + " messages to process. (notifyAll called)");
        else
            getLogger().info(getQueueName() + ": Odd state - " + getList().size() + " messages in queue. Not Waiting (notifyAll called)");
        waiting=false;
        notifyAll();
        return;
    }
    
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
 * When an object implementing interface <code>Runnable</code> is used 
 * to create a thread, starting the thread causes the object's 
 * <code>run</code> method to be called in that separately executing 
 * thread. 
 * <p>
 * The general contract of the method <code>run</code> is that it may 
 * take any action whatsoever.
 * <p>
 * In this case, the method loops forever, getting messages to process
 * and sending them on to the listener.  getMessageToSend() will wait until
 * there is something in the queue to send.
 *
 * @see     java.lang.Thread#run()
 */
public void run() {

    getLogger().debug("run: entered" + this.fieldQueueName);
    while (!shutdown) {
        MessageEvent message = null;
        try {
            message = getMessageToSend();
            if (message != null) {
                MessageListener myMessageListener = getMessageListener();
                getLogger().debug("run: calling process Message for queue: " + getQueueName() 
                + "\n        listener = " + myMessageListener.toString());
                
                if (myMessageListener!=null) {
                    myMessageListener.processMessage(message);
                }
                getLogger().debug("run: After Process Message for queue: " + getQueueName());
            }
        } 
        
        catch (javax.xml.ws.WebServiceException econn) {
            getLogger().error("Connection error, unable to send message in Queue " +
                                getQueueName() + " " + econn.getCause().getMessage());
            if (message != null) {
                getLogger().debug("UNSENT MESSAGE WAS: \n" + message.toString());
            }
        }
        
       catch (Exception e) {
            getLogger().error("Uncaught exception thrown processing message in Queue " +
                                getQueueName(), e);
            if (message != null) {
                getLogger().debug("Message not sent was: \n" + message.toString());
            }
        }
    }
    getLogger().debug("run: exiting for queue = " + this.fieldQueueName);
    // if we are out of the loop, we've shutdown.  Clear the consumerThread.
    consumerThread = null;
    shutdown = false;        // this thread is shutdown
}
/**
 * Override of the AbstractMessagePipe.setMessageListener to change the state
 * from queue to process when a message listener is added.
 *
 * @param l com.amtrak.messagebean.MessageListener - the listener to add.
 */
public void setMessageListener(MessageListener l) {
        
//    MessageListener oldListener = getMessageListener();
    super.setMessageListener(l);

    // if we were queuing messages and the old Listener was null, change the
    //   state and process the queued messages.
    //if ((oldListener    == null) && (getState()==Action.SUSPEND)) {
        //setState(Action.PROCESS);
    //}
    
}
/**
 * Sets the queueName property (java.lang.String) value.
 * @param queueName The new value for the property.
 * @see #getQueueName
 */
public void setQueueName(java.lang.String queueName) {
    
    String oldValue = fieldQueueName;
    fieldQueueName = queueName;
    getConsumerThread().setName(queueName);
    getLogger().debug("setQueueName: calling shutdownThread for queue " + queueName);
    shutdownThread();
    firePropertyChange("queueName", oldValue, queueName);
}
/**
 * Sets the queuePriority property (int) value.
 * @param queuePriority The new value for the property.
 * @see #getQueuePriority
 */
public void setQueuePriority(int queuePriority) {
    if ( (queuePriority<Thread.MIN_PRIORITY) ||
         (queuePriority>Thread.MAX_PRIORITY) ) {
        getLogger().error(this.getClass().getName() + ".setQueuePriority(): Invalid priority " + queuePriority);
        return;
    }
    fieldQueuePriority = queuePriority;
    getConsumerThread().setPriority(queuePriority);
}
/**
 * Sets the queue state and starts the consumer thread, if needed.
 *
 * @param newState com.tcp_llc.messages.queuecontrol.Action
 */
public synchronized void setState(int newState) {

    switch (newState) {
        case SUSPEND:
        case CONSUME:
            state = newState;
            break;
        case PROCESS:
            state = newState;
            startThread();
            waiting=false;
            notifyAll();
            break;

        default:
            getLogger().error("Invalid request to set the queue state");
            break;
    }
}
/**
 * Sets the state:
 *    PROCESS
 *    CONSUME
 *    SUSPEND
 * @param newState java.lang.String
 */
public void setState(String newState) {

    if (newState.equalsIgnoreCase("PROCESS")) {
        setState(PROCESS);
    } else if (newState.equalsIgnoreCase("SUSPEND")) {
        setState(SUSPEND);
    } else if (newState.equalsIgnoreCase("CONSUME")) {
        setState(CONSUME);
    } else {
        getLogger().error("Invalid queue state requested: " + newState);
    }    
}
/**
 * Shuts down the current consumer thread.
 */
public synchronized void shutdownThread() {

    if (shutdown || !getConsumerThread().isAlive()) {
        return;
    }

    shutdown = true;
    waiting=false;
    notifyAll();
}
/**
 * Starts the thread
 */
public synchronized void startThread() {
    
    getLogger().debug("At Entry of function MessageQueuestartThread: queue = " + this.fieldQueueName + "Thread().getStackTrace = " + getConsumerThread().getStackTrace() + "Thread().getState() = " + getConsumerThread().getState() + "Thread().isAlive()= " + getConsumerThread().isAlive() + "Thread().isDaemon()= " + getConsumerThread().isDaemon() + "Thread().isInterrupted() = " + getConsumerThread().isInterrupted());

    // don't have to do anything if
    //   - it's running
    //   - we're consuming
    //   - we're shutdown
    //   - it's design time.
    if ( getConsumerThread().isAlive() ||
         (getState()!=PROCESS)    ||
         shutdown ||
         java.beans.Beans.isDesignTime()) {
        getLogger().debug("startThread: existing thread, queue = " + this.fieldQueueName);
        return;
    }
   
    //
    // SPR UN-1452 Gateway Router: ESB router stops sending OSTimes to Arrow
    // As per this SPR details, there was an exception IllegalThreadStateException and
    // the backtrace was pointing to this function. This exception occurs to indicate, that
    // a thread is not in an appropriate state for the requested operation "start". The 
    // thread should not be started more than once and the thread should
    // be in NEW state, before starting. Out of which the check for "thread should not be
    // started more than once" is already covered above as part of code isAlive(). Added 
    // the missing check of "thread should be in new state".
    // 
    if (getConsumerThread().getState() == Thread.State.NEW) {

    	getLogger().debug("startThread: UN-1452 , starting thread,if thread's current state is Thread.State.NEW, queue = " + this.fieldQueueName + "Thread().getStackTrace = " + getConsumerThread().getStackTrace() + "Thread().getState() = " + getConsumerThread().getState() + "Thread().isAlive()= " + getConsumerThread().isAlive() + "Thread().isDaemon()= " + getConsumerThread().isDaemon() + "Thread().isInterrupted() = " + getConsumerThread().isInterrupted());

    	getConsumerThread().start();
    }
}
}
