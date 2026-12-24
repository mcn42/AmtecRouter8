package com.amtrak.util;

/**
 * Insert the type's description here.
 * Creation date: (4/3/2003 1:30:57 PM)
 * @author: 
 */
public interface FileEventListener extends java.util.EventListener {
/**
 * Called when a file is changed.
 *
 * @param event com.amtrak.util.FileChangeEvent
 */
void fileChanged(FileEvent event);
}
