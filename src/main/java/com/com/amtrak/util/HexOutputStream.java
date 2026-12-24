package com.amtrak.util;

import java.io.*;
/**
 * Hex output stream.
 *
 * Converts data from an output stream into ascii hexidecimal characters.
 *
 * @author: John Hoffmann
 */
public class HexOutputStream extends OutputStream {
	private java.io.OutputStream outputStream;
/**
 * HexOutputStream constructor comment.
 */
public HexOutputStream(OutputStream os) {
	super();
	setOutputStream(os);
}
/**
 * Override of the OutputStream.close() method.
 * @exception java.io.IOException 
 */
public void close() throws java.io.IOException {
	getOutputStream().close();
}
/**
 * Override of the OutputStream.flush() method.
 *
 * @exception java.io.IOException The exception description.
 */
public void flush() throws java.io.IOException {
	getOutputStream().flush();
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2001 5:10:11 PM)
 * @return java.io.OutputStream
 */
private java.io.OutputStream getOutputStream() {
	return outputStream;
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2001 5:10:11 PM)
 * @param newOutpuStream java.io.OutputStream
 */
private void setOutputStream(java.io.OutputStream newOutpuStream) {
	outputStream = newOutpuStream;
}
	/**
	 * Writes the specified byte to this output stream. The general 
	 * contract for <code>write</code> is that one byte is written 
	 * to the output stream. The byte to be written is the eight 
	 * low-order bits of the argument <code>b</code>. The 24 
	 * high-order bits of <code>b</code> are ignored.
	 * <p>
	 * Subclasses of <code>OutputStream</code> must provide an 
	 * implementation for this method. 
	 *
	 * @param      b   the <code>byte</code>.
	 * @exception  IOException  if an I/O error occurs. In particular, 
	 *             an <code>IOException</code> may be thrown if the 
	 *             output stream has been closed.
	 */
public void write(int b) throws java.io.IOException {
	int hexDigits[] = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};

	b &= 0xff;
	getOutputStream().write(hexDigits[b>>4]);
	getOutputStream().write(hexDigits[b&0x0f]);	
	
}
}
