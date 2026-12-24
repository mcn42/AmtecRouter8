package com.amtrak.util;

/**
 * Support class for firing file change events to listeners.
 * @author: 
 */
public class FileEventSupport {
	private final java.util.List listeners = new java.util.ArrayList();
/**
 * FileChangeEventSupport constructor comment.
 */
public FileEventSupport() {
	super();
}
/**
 * Adds a listener
 * @param l com.amtrak.util.FileEventListener
 */
public synchronized void addFileEventListener(FileEventListener l) {

	getListeners().add(l);	
}
/**
 * Fires the event
 * @param event com.amtrak.util.FileEvent
 */
public void fireFileEvent(FileEvent event) {
	
	FileEventListener[] array = getListenerArray();
	for (int i=0; i<array.length; i++) {
		array[i].fileChanged(event);
	}	
}
/**
 * Fires a change event on the file.
 * @param f java.io.File
 * @param changeType int
 */
public void fireFileEvent(java.io.File f, int changeType) {
	
	FileEvent e = new FileEvent(f, changeType);
	fireFileEvent(e);	
}
/**
 * Gets the listeners as an array.
 * @return java.lang.Object[]
 */
private synchronized FileEventListener[] getListenerArray() {
	FileEventListener[] array = new FileEventListener[getListeners().size()];
	for (int i=0; i<getListeners().size(); i++) {
		array[i] = (FileEventListener)getListeners().get(i);
	}
	return array;
}
/**
 * Insert the method's description here.
 * Creation date: (4/3/2003 1:44:07 PM)
 * @return java.util.List
 */
private final java.util.List getListeners() {
	return listeners;
}
/**
 * Removes a file event listener.
 * @param l com.amtrak.util.FileEventListener - the listener to be removed.
 */
public synchronized void removeFileEventListener(FileEventListener l) {

	getListeners().remove(l);	
}
}
