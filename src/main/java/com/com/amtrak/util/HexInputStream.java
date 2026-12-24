package com.amtrak.util;

import java.io.*;
/**
 * Insert the type's description here.
 * Creation date: (12/13/2001 4:40:11 PM)
 * @author: 
 */
public class HexInputStream extends InputStream {
	private java.io.InputStream inputStream = null;
/**
 * Creates an input stream that converts from hexidecimal ascii to bytes.
 * @param is java.io.InputStream - the input stream to be converted.
 */
public HexInputStream(InputStream is) {
	setInputStream(is);	
}
/**
 * Override of InputStream.available()
 * @return int - the number of bytes availble without blocking
 * @exception java.io.IOException The exception description.
 */
public int available() throws java.io.IOException {
	int avail = getInputStream().available();
	return avail/2;
}
/**
 * Override of the close method.
 * @exception java.io.IOException The exception description.
 */
public void close() throws java.io.IOException {
	getInputStream().close();
}
/**
 * Converts a byte (passed as an int) from a hex character to its binary value.
 * @return int - the value (0-15)
 * @param theByte int - the byte to be converted.
 * @exception java.io.IOException - thrown if a non-hex character encountered.
 */
private int convert(int theByte) throws java.io.IOException {
	if (theByte>='0' && theByte<='9') {
		return theByte-'0';
	} else if (theByte>='A' && theByte<='F') {
		return theByte-'A'+10;
	} else if (theByte>='a' && theByte<='f') {
		return theByte-'a'+10;
	} else {
		throw new IOException("Invalid hex character in string " + Integer.toString(theByte));
	}
}
/**
 * Gets the raw input stream.
 * @return java.io.InputStream
 */
private java.io.InputStream getInputStream() {
	return inputStream;
}
/**
 * Override of the InputStream.mark() method.
 * @param readlimit int
 */
public synchronized void mark(int readlimit) {
	getInputStream().mark(readlimit*2);	
}
/**
 * Override of IOStream.markSupported() method.
 * @return boolean
 */
public boolean markSupported() {
	return getInputStream().markSupported();
}
	/**
	 * Reads the next byte of data from the input stream. The value byte is
	 * returned as an <code>int</code> in the range <code>0</code> to
	 * <code>255</code>. If no byte is available because the end of the stream
	 * has been reached, the value <code>-1</code> is returned. This method
	 * blocks until input data is available, the end of the stream is detected,
	 * or an exception is thrown.
	 *
	 * <p> A subclass must provide an implementation of this method.
	 *
	 * @return     the next byte of data, or <code>-1</code> if the end of the
	 *             stream is reached.
	 * @exception  IOException  if an I/O error occurs.
	 */
public int read() throws IOException {
	int b1 = getInputStream().read();
	int b2 = getInputStream().read();
	int returnValue;
	if (b1<0) {
		return -1;
	} else if (b2<0) {
		throw new IOException("EOF reached on an odd number of bytes, last byte was not converted");
	} else {
		return (convert(b1) << 4) + convert(b2);
	}
}
/**
 * Override of the InputStream.reset() method
 * @exception java.io.IOException.
 */
public synchronized void reset() throws java.io.IOException {
	getInputStream().reset();
}
/**
 * Sets the raw input stream.
 * @param newInputStream java.io.InputStream
 */
private void setInputStream(java.io.InputStream newInputStream) {
	inputStream = newInputStream;
}
/**
 * Override of the InputStream.skip() method.
 * @return long - the number of bytes actually skipped
 * @param n long - the number of bytes to skip
 * @exception java.io.IOException The exception description.
 */
public long skip(long n) throws java.io.IOException {
	long numSkipped = getInputStream().skip(n*2);

	return numSkipped/2;
}
}
