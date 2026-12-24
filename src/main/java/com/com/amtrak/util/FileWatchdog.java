/**
 *
 * 06/21/2017 BB  SPR-U565 Changes to support new Arrow EBS router
 */
package com.amtrak.util;

import java.io.*;
/**
 * Watches for changes on a file.
 *
 * To use:
 *    extend FileWatchdog, implementing the onChange(), onNew(), onDeleted() methods
 *    to handle when the specified file is changed, created, or deleted
 * @author: 
 */
public class FileWatchdog extends FileEventSupport implements TimeoutHandler {
    private java.io.File file = null;
    public boolean exists = false;
    private long lastModTime = 0;
    private Timer timer = null;
    private int interval = 0;
/**
 * FileWatch constructor comment.
 */
public FileWatchdog(File f, int secondsBetweenChecks) {
    super();
    file = f;
    init(secondsBetweenChecks);
}
/**
 * FileWatch constructor comment.
 */
public FileWatchdog(String fname, int secondsBetweenChecks) {
    super();
    file = new File(fname);
    init(secondsBetweenChecks);
}
/**
 * Cancels the watch on the file.
 */
public void cancel() {
    
    if (timer != null) {
        timer.cancel();
    }
    timer = null;    
}
/**
 * Insert the method's description here.
 * Creation date: (1/7/2003 4:37:44 PM)
 */
private void init(int secondsBetweenChecks) {
    setStatus();
    interval = secondsBetweenChecks;
    
//    timer = new Timer(this, secondsBetweenChecks);
    // Use the time that auto-restarts after a timeout.
    timer = new Timer(this, secondsBetweenChecks, java.util.Calendar.SECOND, true);
    timer.schedule();

}
/**
 * Handles a timeout completion by comparing the last file info to
 * the current.
 */
public void processTimeout() {
    
    boolean newError = false;
    boolean newExists = false;
    long newModTime = 0;
    

    newExists = file.exists();
    if (newExists) {
        newModTime = file.lastModified();
    }

    // return if nothing changed
    if ( (newExists == exists) &&
         (newModTime == lastModTime) ) {
        return;
    }

    if (newExists != exists) {
        if (newExists) {
            fireFileEvent(file, FileEvent.FILE_CREATED);
        } else {
            fireFileEvent(file, FileEvent.FILE_REMOVED);
        }
    } else {
        fireFileEvent(file, FileEvent.FILE_MODIFIED);
    }

    exists = newExists;
    lastModTime = newModTime;
         
    
}
/**
 * Insert the method's description here.
 * Creation date: (1/7/2003 4:32:56 PM)
 */
private void setStatus() {
    
    exists = file.exists();
    if (exists) {
        lastModTime = file.lastModified();
    }
}
/**
 * Returns a String that represents the value of this object.
 * @return a string representation of the receiver
 */
public String toString() {
    // Insert code to print the receiver here.
    // This implementation forwards the message to super. You may replace or supplement this.
    return this.getClass().getName() + " file: " + file.getName() + 
                "; checking " + interval + " seconds";

}
}
