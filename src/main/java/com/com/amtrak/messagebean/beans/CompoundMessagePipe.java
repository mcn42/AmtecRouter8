package com.amtrak.messagebean.beans;

import com.amtrak.messagebean.*;
/**
 * Insert the type's description here.
 * Creation date: (12/3/2001 3:53:28 PM)
 * @author: 
 */
public class CompoundMessagePipe extends AbstractMessagePipe implements Controllable {

	private MessagePipe controllableHead = null;
	private MessagePipe controllableTail = null;


	private com.amtrak.messagebean.MessagePipe pipeHead = null;
	private com.amtrak.messagebean.MessagePipe pipeTail = null;
	private MessageListener pipeListener = null;

/**
 * CompoundMessagePipe constructor comment.
 */
public CompoundMessagePipe() {
	super();
}
/**
 * Adds a controllable object to the control message chain.
 *
 * @param o java.lang.Object
 */
private void addControllable(Object o) {

	// if we're not controllable, we are done
	if (!(o instanceof Controllable)) {
		return;
	}

	MessagePipe newController = new Controller((Controllable)o);

	// add to the chain of message pipe controllers
	Controllable controllable = (Controllable) o;
	if (getControllableHead()==null) {
		// first one, initialize the chain
		setControllableHead(newController);
		setControllableTail(getControllableHead());
	} else {
		// not the first one, add to the tail of the change
		getControllableTail().setMessageListener(newController);
		setControllableTail(newController);
	}
	
	
}
/**
 * Adds a listener to the list of listeners to be invoked.
 * @param listener com.amtrak.messagebean.MessageListener
 */
public void addMessageListener(MessageListener listener) {

	// if we are a pipe, we get added to the pipe as a pipe
	if (listener instanceof MessagePipe) {
		addMessageListener((MessagePipe)listener);
		return;
	}

	setPipeListener(listener);

	// terminate the tail with us.	
	if (getPipeTail() != null) {
		getPipeTail().setMessageListener(listener);
	}

	// add us (maybe) to the controllable items
	addControllable(listener);

}
/**
 * Adds a listener to the list of listeners to be invoked.
 * @param listener com.amtrak.messagebean.MessageListener
 */
public void addMessageListener(MessagePipe pipe) {

	// are we the first?
	if (getPipeHead()==null) {
		setPipeHead(pipe);
		setPipeTail(pipe);
	} else {
		getPipeTail().setMessageListener(pipe);
		setPipeTail(pipe);
	}

	// update the end of the pipe with the listener
	if (getPipeListener()!=null) {
		getPipeTail().setMessageListener(getPipeListener());
	}

	
	// add us (maybe) to the controllable items
	addControllable(pipe);

}
/**
 * As controllable objects are added to the chain, their controller message pipes
 * are added to a chain, which has a head (controllableHead) and a tail (controllableTail).
 *
 * This methods returns the head.
 *
 * @return com.amtrak.messagebean.Controllable
 */
private MessagePipe getControllableHead() {
	return controllableHead;
}
/**
 * As controllable objects are added to the chain, their controller message pipes
 * are added to a chain, which has a head (controllableHead) and a tail (controllableTail).
 *
 * This methods returns the tail.
 *
 * @return com.amtrak.messagebean.Controllable
 */
private MessagePipe getControllableTail() {
	return controllableTail;
}
/**
 * Insert the method's description here.
 * Creation date: (1/9/2002 5:19:39 PM)
 * @return com.amtrak.messagebean.MessagePipe
 */
private com.amtrak.messagebean.MessagePipe getPipeHead() {
	return pipeHead;
}
/**
 * Insert the method's description here.
 * Creation date: (1/9/2002 5:25:37 PM)
 * @return int
 */
private MessageListener getPipeListener() {
	return pipeListener;
}
/**
 * Insert the method's description here.
 * Creation date: (1/9/2002 5:23:13 PM)
 * @return com.amtrak.messagebean.MessagePipe
 */
private com.amtrak.messagebean.MessagePipe getPipeTail() {
	return pipeTail;
}
/**
 * Insert the method's description here.
 * Creation date: (1/18/2002 1:59:27 PM)
 * @return boolean
 * @param event com.amtrak.messageevent.ControlMessageEvent
 */
public boolean processControlMessage(com.amtrak.messageevent.ControlMessageEvent event) {
	if (!event.isConsumed()) {
		if (getControllableHead()!=null) {
			getControllableHead().processMessage(event);
		}
	}
	return event.isConsumed();
}
/**
 * Processes a message event.
 *
 * This function is called by MessageSource classes whenever a message is generated.
 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
 */
public com.amtrak.messageevent.MessageEvent processMessage(com.amtrak.messageevent.MessageEvent message) {
	
	if (getPipeHead()!=null) {
		message = getPipeHead().processMessage(message);
	} else if (getPipeListener() != null) {
		message = getPipeListener().processMessage(message);
	}

	return fireMessageEvent(message);
}
/**
 * As controllable objects are added to the chain, their controller message pipes
 * are added to a chain, which has a head (controllableHead) and a tail (controllableTail).
 *
 * This methods sets the head.
 */
private void setControllableHead(MessagePipe newControllableHead) {
	controllableHead = newControllableHead;
}
/**
 * As controllable objects are added to the chain, their controller message pipes
 * are added to a chain, which has a head (controllableHead) and a tail (controllableTail).
 *
 * This methods sets the tail.
 */
private void setControllableTail(MessagePipe newControllableTail) {
	controllableTail = newControllableTail;
}
/**
 * Insert the method's description here.
 * Creation date: (1/9/2002 5:19:39 PM)
 * @param newPipeHead com.amtrak.messagebean.MessagePipe
 */
private void setPipeHead(com.amtrak.messagebean.MessagePipe newPipeHead) {
	pipeHead = newPipeHead;
}
/**
 * Insert the method's description here.
 * Creation date: (1/9/2002 5:25:37 PM)
 * @param newPipeListener int
 */
private void setPipeListener(MessageListener newPipeListener) {
	pipeListener = newPipeListener;
}
/**
 * Insert the method's description here.
 * Creation date: (1/9/2002 5:23:13 PM)
 * @param newPipeTail com.amtrak.messagebean.MessagePipe
 */
private void setPipeTail(com.amtrak.messagebean.MessagePipe newPipeTail) {
	pipeTail = newPipeTail;
}
}
