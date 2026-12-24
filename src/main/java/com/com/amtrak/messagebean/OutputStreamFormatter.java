package com.amtrak.messagebean;

import com.amtrak.messageevent.*;
import java.io.*;
/**
 * OutputStreamFormatter formats a MessageEvent and writes
 * it to an output stream.
 *
 * The formatting is  done in the processMessage() method of
 * messageListener - the IOStream is set as a property.
 *
 * @author: John Hoffmann
 */
public interface OutputStreamFormatter  {
/**
 * Sets the OutputStream property (where the messages are written to)
 * of the class.
 *
 * @param os java.io.OutputStream
 */
void setOutputStream(OutputStream os);
/**
 * Writes a message on the OutputStream specified by the 
 * @param os java.io.OutputStream
 * @exception java.io.IOException The exception description.
 */
void writeStream(MessageEvent message) throws java.io.IOException;
}
